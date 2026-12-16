package pl.akmf.ksef.sdk;

import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.akmf.ksef.sdk.api.builders.invoices.InvoiceQueryFiltersBuilder;
import pl.akmf.ksef.sdk.api.builders.permission.person.GrantPersonPermissionsRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.permission.subunit.SubunitPermissionsGrantRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.permission.subunit.SubunitPermissionsQueryRequestBuilder;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceMetadata;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQueryDateRange;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQueryDateType;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQueryFilters;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQuerySubjectType;
import pl.akmf.ksef.sdk.client.model.invoice.QueryInvoiceMetadataResponse;
import pl.akmf.ksef.sdk.client.model.permission.OperationResponse;
import pl.akmf.ksef.sdk.client.model.permission.person.GrantPersonPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionPersonById;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionSubjectDetails;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionSubjectDetailsType;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionType;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionsSubjectIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.search.QuerySubunitPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.SubordinateEntityRole;
import pl.akmf.ksef.sdk.client.model.permission.search.SubordinateEntityRolesQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.SubordinateEntityRolesQueryResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.SubunitPermission;
import pl.akmf.ksef.sdk.client.model.permission.search.SubunitPermissionsAuthorizedIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.search.SubunitPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.SubunitPermissionsSubunitIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.subunit.ContextIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.subunit.PermissionsSubunitPersonByIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.subunit.PermissionsSubunitSubjectDetailsType;
import pl.akmf.ksef.sdk.client.model.permission.subunit.SubjectIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.subunit.SubunitPermissionsGrantRequest;
import pl.akmf.ksef.sdk.client.model.permission.subunit.SubunitSubjectDetails;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.SchemaVersion;
import pl.akmf.ksef.sdk.client.model.session.SessionValue;
import pl.akmf.ksef.sdk.client.model.session.SystemCode;
import pl.akmf.ksef.sdk.client.model.testdata.SubjectTypeTestData;
import pl.akmf.ksef.sdk.client.model.testdata.Subunit;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataSubjectCreateRequest;
import pl.akmf.ksef.sdk.client.model.util.SortOrder;
import pl.akmf.ksef.sdk.configuration.BaseIntegrationTest;
import pl.akmf.ksef.sdk.util.IdentifierGeneratorUtils;

import pl.akmf.ksef.sdk.utls.InvoiceTestUtils;
import pl.akmf.ksef.sdk.utls.SessionTestUtils;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.grantSubunitPermissions;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.isOperationFinishedIgnoringErrors;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.revokeCommonPermission;
import static pl.akmf.ksef.sdk.utls.SessionTestUtils.isInvoicesInSessionProcessed;
import static pl.akmf.ksef.sdk.utls.SessionTestUtils.waitForStoringInvoice;

class SubUnitPermissionIntegrationTest extends BaseIntegrationTest {

    // Test end-to-end pełnego cyklu zarządzania uprawnieniami jednostki podrzędnej:
    // 1. Inicjalizacja i uwierzytelnienie jednostki głównej
    // 2. Nadanie uprawnień do zarządzania jednostką podrzędną
    // 3. Uwierzytelnienie w kontekście jednostki podrzędnej
    // 4. Nadanie uprawnień administratora podmiotu podrzędnego
    // 5. Weryfikacja nadanych uprawnień
    // 6. Odwołanie uprawnień i weryfikacja
    @Test
    void subUnitPermissionE2EIntegrationTest() throws JAXBException, IOException, ApiException {
        String unitNip = IdentifierGeneratorUtils.generateRandomNIP();
        String internalNip = IdentifierGeneratorUtils.generateInternalIdentifier(unitNip);
        String subUnitNip = IdentifierGeneratorUtils.generateRandomNIP();
        String subUnitAdmin = IdentifierGeneratorUtils.generateRandomNIP();

        //Inicjalizuje uwierzytelnienie jednostki głównej.
        String unitAccessToken = authWithCustomNip(unitNip, unitNip).accessToken();

        //Nadanie uprawnienia SubunitManage, CredentialsManage do zarządzania jednostką podrzędną
        String grantReferenceNumber = grantPermissionToAdministrateSubUnit(subUnitNip, unitAccessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofSeconds(5))
                .until(() -> isOperationFinishedIgnoringErrors(ksefClient, grantReferenceNumber, unitAccessToken));

        //Uwierzytelnia w kontekście jednostki głównej jako jednostka podrzędna przy użyciu certyfikatu osobistego.
        String subunitAccessToken = authWithCustomNip(unitNip, subUnitNip).accessToken();

        //Nadanie uprawnień administratora podmiotu podrzędnego jako jednostka podrzędna
        String operationGrantNumber = grantPermissionSubunit(subUnitAdmin, internalNip, subunitAccessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofSeconds(5))
                .until(() -> isOperationFinishedIgnoringErrors(ksefClient, operationGrantNumber, subunitAccessToken));

        //Wyszukaj uprawnienia nadane administratorowi jednostki podrzędnej
        List<SubunitPermission> subUnitPermission = searchGrantedRole(subunitAccessToken);
        Assertions.assertTrue(subUnitPermission.size() > 0);

        //Pobierz listę podmiotów podrzędnych jeżeli podmiot bieżącego kontekstu ma rolę podmiotu nadrzędnego
        List<SubordinateEntityRole> subordinateEntities = searchSubordinateEntity(unitAccessToken);
        Assertions.assertNotNull(subordinateEntities);

        //Cofnij uprawnienia nadane administratorowi jednostki podrzędnej
        String revokeOperationReferenceNumber = revokeCommonPermission(ksefClient, subUnitPermission.getFirst().getId(), subunitAccessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofSeconds(5))
                .until(() -> isOperationFinishedIgnoringErrors(ksefClient, revokeOperationReferenceNumber, subunitAccessToken));
    }

    // Nadanie uprawnień jednostce podrzędnej (przedszkolu) oraz dyrektorowi tej jednostki
    @Test
    void subUnitPermissionWorkflow() throws JAXBException, IOException, ApiException {
        String invoiceCreatorNip = IdentifierGeneratorUtils.generateRandomNIP();

        String municipalOfficeNip = IdentifierGeneratorUtils.generateRandomNIP();
        String kindergartenId = IdentifierGeneratorUtils.generateInternalIdentifier(municipalOfficeNip);
        String directorPesel = IdentifierGeneratorUtils.getRandomPesel();

        EncryptionData encryptionData = cryptographyService.getEncryptionData();

        // --- Etap 1: Wystawienie faktury przez wykonawcę dla przedszkola (jednostki podrzędnej) ---
        String invoiceCreatorAuthToken = authWithCustomNip(invoiceCreatorNip, invoiceCreatorNip).accessToken();
        String invoiceCreatorSessionReferenceNumber = openOnlineSession(encryptionData, invoiceCreatorAuthToken);
        String invoiceReferenceNumber = sendInvoiceOnlineSession(invoiceCreatorNip, municipalOfficeNip, kindergartenId, invoiceCreatorSessionReferenceNumber,
                encryptionData, "/xml/invoices/sample/invoice-template-fa-3-with-custom-subject_3.xml", invoiceCreatorAuthToken);

        await().pollDelay(Duration.ZERO)
                .atMost(50, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isInvoicesInSessionProcessed(ksefClient, invoiceCreatorSessionReferenceNumber, invoiceCreatorAuthToken));
        await().pollDelay(Duration.ZERO)
                .atMost(50, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> waitForStoringInvoice(ksefClient, invoiceCreatorSessionReferenceNumber, invoiceReferenceNumber, invoiceCreatorAuthToken));

        // --- Etap 2: Gmina nadaje uprawnienia dyrektorowi przedszkola do zarządzania uprawnieniami w kontekście przedszkola---
        String municipalOfficeAuthToken = authWithCustomNip(municipalOfficeNip, municipalOfficeNip).accessToken();
        SubunitPermissionsGrantRequest grantSubUnitRequest = new SubunitPermissionsGrantRequestBuilder()
                .withSubjectIdentifier(new SubjectIdentifier(SubjectIdentifier.IdentifierType.PESEL, directorPesel))
                .withContextIdentifier(new ContextIdentifier(ContextIdentifier.IdentifierType.INTERNALID, kindergartenId))
                .withDescription("Sub-unit permission grant")
                .withSubunitName("Przedszkole Testowe")
                .withSubjectDetails(
                        new SubunitSubjectDetails(PermissionsSubunitSubjectDetailsType.PersonByIdentifier,
                                new PermissionsSubunitPersonByIdentifier("Jan", "Kowalski"),
                                null,
                                null
                        )
                )
                .build();
        String grantReferenceNumber = grantSubunitPermissions(ksefClient, grantSubUnitRequest, municipalOfficeAuthToken);
        await().pollDelay(Duration.ZERO)
                .atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofSeconds(5))
                .until(() -> isOperationFinishedIgnoringErrors(ksefClient, grantReferenceNumber, municipalOfficeAuthToken));

        // --- Etap 3: dyrektor w kontekście przedszkola nadaje sobie prawo do odczytu faktur ---
        AuthTokensPair kindergartenAuthResult = authAsInternalId(kindergartenId, directorPesel);
        String kindergartenAuthToken = kindergartenAuthResult.accessToken();
        GrantPersonPermissionsRequest personRequest = new GrantPersonPermissionsRequestBuilder()
                .withSubjectIdentifier(new PersonPermissionsSubjectIdentifier(PersonPermissionsSubjectIdentifier.IdentifierType.PESEL, directorPesel))
                .withPermissions(List.of(PersonPermissionType.INVOICEREAD))
                .withDescription("GrantPermissionToDirector")
                .withSubjectDetails(
                        new PersonPermissionSubjectDetails(PersonPermissionSubjectDetailsType.PERSON_BY_IDENTIFIER,
                                new PersonPermissionPersonById("Jan", "Testowy"),
                                null,
                                null
                        )
                )
                .build();
        String grantInvReadReferenceNumber = grantPermissionToAdministrateSubUnit(personRequest, kindergartenAuthToken);
        await().pollDelay(Duration.ZERO)
                .atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofSeconds(5))
                .until(() -> isOperationFinishedIgnoringErrors(ksefClient, grantInvReadReferenceNumber, kindergartenAuthToken));

        // --- Etap 4: Dyrektor przedszkola wyszukuje faktury ---
        String refreshedAccessTokenResponse = refreshAccessToken(kindergartenAuthResult.refreshToken());
        List<InvoiceMetadata> invoiceMetadata = getInvoiceMetadata(InvoiceQuerySubjectType.SUBJECT3, refreshedAccessTokenResponse);
        Assertions.assertTrue(invoiceMetadata.stream()
                .anyMatch(invoice -> invoice.getThirdSubjects().stream()
                        .anyMatch(thirdSubject -> kindergartenId.equals(thirdSubject.getIdentifier().getValue()))
                ));

        //Sprawdzanie dostępu z poziomu gminy
        invoiceMetadata = getInvoiceMetadata(InvoiceQuerySubjectType.SUBJECT2, municipalOfficeAuthToken);
        Assertions.assertTrue(invoiceMetadata.stream()
                .anyMatch(invoice -> municipalOfficeNip.equals(invoice.getBuyer().getIdentifier().getValue()))
        );
    }

    // Pobranie listy uprawnień w jednostkach podrzędnych jako jednostka nadrzędna grupy VAT.
    // Scenariusz:
    // 1) Utworzenie podmiotu typu Grupa VAT z jednostką podrzędną
    // 2) Uwierzytelnienie się jako jednostka nadrzędna (Grupa VAT)
    // 3) Uwierzytelnienie się w kontekście jednostki podrzędnej (certyfikat osobisty)
    // 4) Nadanie uprawnienienia administratora jednostki podrzędnej (w kontekście jednostki podrzędnej)
    // 5) Jako jednostka nadrzędna pobranie listy uprawnień w jednostkach podrzędnych i weryfikacja wyniku
    // 6) Cofnięcie nadanych uprawnień i sprzątnięcie danych testowych
    @Test
    void subunitPermissionsAsVatGroupParentShouldReturnList() throws JAXBException, IOException, ApiException {
        String vatGroupNip = IdentifierGeneratorUtils.generateRandomNIP();
        String parentInternalId = IdentifierGeneratorUtils.generateInternalIdentifier(vatGroupNip);
        String subunitNip = IdentifierGeneratorUtils.generateRandomNIP();

        // Arrange: utworzenie grupy VAT z jednostką podrzędną
        createVatGroupWithSubunit(vatGroupNip, subunitNip, "Grupa VAT testowa");

        // Arrange: uwierzytelnienie jednostki nadrzędnej
        String parentAccessToken = authWithCustomNip(vatGroupNip, vatGroupNip).accessToken();

        // Arrange: nadanie jednostce podrzędnej uprawnień SubunitManage i CredentialsManage w kontekście jednostki nadrzędnej
        String grantReferenceNumber = grantPermissionToAdministrateSubUnit(subunitNip, parentAccessToken);
        await().pollDelay(Duration.ZERO)
                .atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofSeconds(5))
                .until(() -> isOperationFinishedIgnoringErrors(ksefClient, grantReferenceNumber, parentAccessToken));

        // Act: uwierzytelnienie jako jednostka podrzędna w kontekście jednostki nadrzędnej (certyfikat osobisty)
        String subunitAccessToken = authWithCustomNip(vatGroupNip, subunitNip).accessToken();

        // Act: nadanie uprawnienia administratora jednostki podrzędnej
        String grantedAdminSubjectNip = IdentifierGeneratorUtils.generateRandomNIP();
        String operationGrantNumber = grantPermissionSubunit(grantedAdminSubjectNip, parentInternalId, subunitAccessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofSeconds(5))
                .until(() -> isOperationFinishedIgnoringErrors(ksefClient, operationGrantNumber, subunitAccessToken));

        // Act: jako jednostka nadrzędna pobierz listę uprawnień w jednostkach podrzędnych
        SubunitPermissionsQueryRequest queryRequest = new SubunitPermissionsQueryRequestBuilder()
                .withSubunitIdentifier(new SubunitPermissionsSubunitIdentifier(SubunitPermissionsSubunitIdentifier.IdentifierType.INTERNALID, parentInternalId))
                .build();
        List<SubunitPermission> permissions = searchGrantedRole(queryRequest, parentAccessToken);
        // Assert: lista uprawnień nie jest pusta i zawiera oczekiwane uprawnienie
        Assertions.assertNotNull(permissions);
        Assertions.assertTrue(permissions.stream().anyMatch(p ->
                p.getAuthorizedIdentifier() != null
                        && p.getSubunitIdentifier() != null
                        && SubunitPermissionsAuthorizedIdentifier.IdentifierType.NIP.equals(p.getAuthorizedIdentifier().getType())
                        && grantedAdminSubjectNip.equals(p.getAuthorizedIdentifier().getValue())
                        && SubunitPermissionsSubunitIdentifier.IdentifierType.INTERNALID.equals(p.getSubunitIdentifier().getType())
                        && parentInternalId.equals(p.getSubunitIdentifier().getValue())
        ));

        // Act: cofnięcie nadanych uprawnień (jako jednostka nadrzędna)
        permissions.forEach(e -> {
            String revokeOperationReferenceNumber = revokeCommonPermission(ksefClient, e.getId(), parentAccessToken);

            await().pollDelay(Duration.ZERO)
                    .atMost(30, SECONDS)
                    .pollInterval(2, SECONDS)
                    .until(() -> isOperationFinishedIgnoringErrors(ksefClient, revokeOperationReferenceNumber, parentAccessToken));
        });
    }

    private void createVatGroupWithSubunit(String vatGroupNip, String subunitNip, String description) throws ApiException {
        TestDataSubjectCreateRequest request = new TestDataSubjectCreateRequest();
        request.setSubjectNip(vatGroupNip);
        request.setSubjectType(SubjectTypeTestData.VAT_GROUP);
        request.setSubunits(List.of(new Subunit(subunitNip, "Jednostka podrzedna - Grupa VAT")));
        request.setDescription(description);

        ksefClient.createTestSubject(request);
    }

    private List<SubordinateEntityRole> searchSubordinateEntity(String unitAccessToken) throws ApiException {
        SubordinateEntityRolesQueryRequest queryRequest = new SubordinateEntityRolesQueryRequest();
        return searchSubordinateEntity(queryRequest, unitAccessToken);
    }

    private List<SubordinateEntityRole> searchSubordinateEntity(SubordinateEntityRolesQueryRequest queryRequest, String unitAccessToken) throws ApiException {
        SubordinateEntityRolesQueryResponse response = ksefClient.searchSubordinateEntityInvoiceRoles(queryRequest, 0, 10, unitAccessToken);

        return response.getRoles();
    }

    private List<SubunitPermission> searchGrantedRole(String accessToken) throws ApiException {
        SubunitPermissionsQueryRequest request = new SubunitPermissionsQueryRequestBuilder()
                .build();

        return searchGrantedRole(request, accessToken);
    }

    private List<SubunitPermission> searchGrantedRole(SubunitPermissionsQueryRequest request, String accessToken) throws ApiException {
        QuerySubunitPermissionsResponse response = ksefClient.searchSubunitAdminPermissions(request, 0, 10, accessToken);

        return response.getPermissions();
    }

    private String grantPermissionToAdministrateSubUnit(String subjectNip, String accessToken) throws ApiException {
        GrantPersonPermissionsRequest request = new GrantPersonPermissionsRequestBuilder()
                .withSubjectIdentifier(new PersonPermissionsSubjectIdentifier(PersonPermissionsSubjectIdentifier.IdentifierType.NIP, subjectNip))
                .withPermissions(List.of(PersonPermissionType.CREDENTIALSMANAGE, PersonPermissionType.SUBUNITMANAGE))
                .withDescription("GrantPermissionToDirector")
                .withSubjectDetails(
                        new PersonPermissionSubjectDetails(PersonPermissionSubjectDetailsType.PERSON_BY_IDENTIFIER,
                                new PersonPermissionPersonById("Jan", "Testowy"),
                                null,
                                null
                        )
                )
                .build();

        return grantPermissionToAdministrateSubUnit(request, accessToken);
    }

    private String grantPermissionToAdministrateSubUnit(GrantPersonPermissionsRequest request, String accessToken) throws ApiException {
        OperationResponse response = ksefClient.grantsPermissionPerson(request, accessToken);
        Assertions.assertNotNull(response);
        return response.getReferenceNumber();
    }

    private String grantPermissionSubunit(String subjectNip, String contextIdentifierValue, String accessToken) throws ApiException {
        SubunitPermissionsGrantRequest request = new SubunitPermissionsGrantRequestBuilder()
                .withSubjectIdentifier(new SubjectIdentifier(SubjectIdentifier.IdentifierType.NIP, subjectNip))
                .withContextIdentifier(new ContextIdentifier(ContextIdentifier.IdentifierType.INTERNALID, contextIdentifierValue))
                .withDescription("E2E - nadanie uprawnień administratora w kontekście jednostki podrzędnej")
                .withSubunitName("E2E VATGroup Jednostka podrzędna")
                .withSubjectDetails(
                        new SubunitSubjectDetails(PermissionsSubunitSubjectDetailsType.PersonByIdentifier,
                                new PermissionsSubunitPersonByIdentifier("Jan", "Kowalski"),
                                null,
                                null
                        )
                )
                .build();

        return grantSubunitPermissions(ksefClient, request, accessToken);
    }

    private String openOnlineSession(EncryptionData encryptionData, String accessToken) throws ApiException {
        return SessionTestUtils.openOnlineSession(ksefClient, encryptionData, SystemCode.FA_3, SchemaVersion.VERSION_1_0E,
                SessionValue.FA, accessToken);
    }

    private String sendInvoiceOnlineSession(String nip, String recipientNip, String thirdSubject, String sessionReferenceNumber,
                                            EncryptionData encryptionData, String path, String accessToken) throws IOException, ApiException {
        String invoice = InvoiceTestUtils.loadInvoiceTemplate(path, LocalDate.of(2025, 9, 15), Map.of("#nip#", nip, "#subject2nip#", recipientNip,
                "#subject3IdentifierValue#", InvoiceTestUtils.thirdSubjectIdentifierXml(thirdSubject)));
        return InvoiceTestUtils.sendInvoiceOnlineSession(ksefClient, cryptographyService, sessionReferenceNumber, encryptionData, invoice, accessToken).referenceNumber();
    }

    private String refreshAccessToken(String refreshToken) throws ApiException {
        return ksefClient.refreshAccessToken(refreshToken).getAccessToken().getToken();
    }

    private List<InvoiceMetadata> getInvoiceMetadata(InvoiceQuerySubjectType subjectType, String accessToken) throws ApiException {
        InvoiceQueryFilters request = new InvoiceQueryFiltersBuilder()
                .withSubjectType(subjectType)
                .withDateRange(
                        new InvoiceQueryDateRange(InvoiceQueryDateType.PERMANENTSTORAGE,
                                OffsetDateTime.now().minusMonths(2),
                                OffsetDateTime.now().plusDays(1)))
                .build();

        QueryInvoiceMetadataResponse response = ksefClient.queryInvoiceMetadata(0, 10, SortOrder.ASC, request, accessToken);

        Assertions.assertNotNull(response);
        return response.getInvoices();
    }
}

