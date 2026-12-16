package pl.akmf.ksef.sdk.utls;

import org.junit.jupiter.api.Assertions;
import pl.akmf.ksef.sdk.api.builders.permission.entity.GrantEntityPermissionsRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.permission.person.PersonPermissionsQueryRequestBuilder;
import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.permission.OperationResponse;
import pl.akmf.ksef.sdk.client.model.permission.PermissionStatusInfo;
import pl.akmf.ksef.sdk.client.model.permission.entity.EntityPermission;
import pl.akmf.ksef.sdk.client.model.permission.entity.EntityPermissionType;
import pl.akmf.ksef.sdk.client.model.permission.entity.GrantEntityPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.entity.SubjectIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.person.GrantPersonPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionPersonById;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionSubjectDetails;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionSubjectDetailsType;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionsSubjectIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.search.PersonPermissionQueryType;
import pl.akmf.ksef.sdk.client.model.permission.search.PersonPermissionsAuthorizedIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.search.PersonPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryPersonPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.permission.subunit.SubunitPermissionsGrantRequest;
import java.util.List;

import static pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionType.ENFORCEMENTOPERATIONS;

/**
 * Metody pomocnicze testów integracyjnych dotyczące uprawnień (oczekiwanie na operację, odbieranie uprawnień).
 */
public final class PermissionTestUtils {

    private PermissionTestUtils() {
    }

    /**
     * Sprawdza, czy operacja nadania/odebrania uprawnień zakończyła się sukcesem (status 200).
     */
    public static Boolean isOperationFinished(KSeFClient ksefClient, String referenceNumber, String accessToken) throws ApiException {
        PermissionStatusInfo operations = ksefClient.permissionOperationStatus(referenceNumber, accessToken);
        return operations != null && operations.getStatus().getCode() == 200;
    }

    /**
     * Jak {@link #isOperationFinished}, ale od razu kończy test błędem, gdy operacja zakończyła się statusem 400 lub wyższym (zamiast czekać do timeoutu).
     */
    public static Boolean isOperationFinishedOrFail(KSeFClient ksefClient, String referenceNumber, String accessToken) throws ApiException {
        PermissionStatusInfo operations = ksefClient.permissionOperationStatus(referenceNumber, accessToken);
        if (operations != null && operations.getStatus().getCode() >= 400) {
            throw new RuntimeException("Could not finish operation: " + operations.getStatus().getDescription());
        }
        return operations != null && operations.getStatus().getCode() == 200;
    }

    /**
     * Jak {@link #isOperationFinished}, ale błąd API jest traktowany jako "jeszcze nie gotowe" (zwraca false), co pozwala ponawiać odpytywanie.
     */
    public static Boolean isOperationFinishedIgnoringErrors(KSeFClient ksefClient, String grantReferenceNumber, String accessToken) {
        try {
            PermissionStatusInfo status = ksefClient.permissionOperationStatus(grantReferenceNumber, accessToken);
            return status != null && status.getStatus().getCode() == 200;
        } catch (ApiException e) {
            return false;
        }
    }

    /**
     * Odbiera uprawnienie (endpoint "common") i zwraca numer referencyjny operacji; błąd API kończy test.
     */
    public static String revokeCommonPermission(KSeFClient ksefClient, String operationId, String accessToken) {
        try {
            return ksefClient.revokeCommonPermission(operationId, accessToken).getReferenceNumber();
        } catch (ApiException e) {
            Assertions.fail(e.getMessage());
        }
        return null;
    }

    /**
     * Odbiera uprawnienie (endpoint "authorizations") i zwraca numer referencyjny operacji; błąd API kończy test.
     */
    public static String revokeAuthorizationsPermission(KSeFClient ksefClient, String operationId, String accessToken) {
        try {
            return ksefClient.revokeAuthorizationsPermission(operationId, accessToken).getReferenceNumber();
        } catch (ApiException e) {
            Assertions.fail(e.getMessage());
        }
        return null;
    }

    /**
     * Wyszukuje uprawnienia osobowe nadane wskazanemu NIP-owi w bieżącym kontekście (pierwsza strona, 10 wyników).
     */
    public static QueryPersonPermissionsResponse searchGrantedPermission(KSeFClient ksefClient, String authorizedNip, String accessToken) throws ApiException {
        PersonPermissionsQueryRequest request = new PersonPermissionsQueryRequestBuilder()
                .withAuthorizedIdentifier(new PersonPermissionsAuthorizedIdentifier(PersonPermissionsAuthorizedIdentifier.IdentifierType.NIP, authorizedNip))
                .withQueryType(PersonPermissionQueryType.PERMISSION_GRANTED_IN_CURRENT_CONTEXT)
                .build();

        return ksefClient.searchGrantedPersonPermissions(request, 0, 10, accessToken);
    }

    /**
     * Nadaje podmiotowi uprawnienie EnforcementOperations i zwraca numer referencyjny operacji.
     */
    public static String grantEnforcementOperationsPermission(KSeFClient ksefClient, String subjectNip, String accessToken) throws ApiException {
        GrantPersonPermissionsRequest request = new GrantPersonPermissionsRequest();
        request.setPermissions(List.of(ENFORCEMENTOPERATIONS));
        request.setSubjectIdentifier(new PersonPermissionsSubjectIdentifier(PersonPermissionsSubjectIdentifier.IdentifierType.NIP, subjectNip));
        request.setDescription("e2e enforement test");
        request.setSubjectDetails(
                new PersonPermissionSubjectDetails(PersonPermissionSubjectDetailsType.PERSON_BY_IDENTIFIER,
                        new PersonPermissionPersonById("Anna", "Testowa"),
                        null,
                        null
                )
        );
        OperationResponse response = ksefClient.grantsPermissionPerson(request, accessToken);
        Assertions.assertNotNull(response);
        return response.getReferenceNumber();
    }

    /**
     * Nadaje podmiotowi uprawnienia podmiotowe do faktur (odczyt z prawem delegowania i zapis) i zwraca numer referencyjny operacji.
     */
    public static String grantEntityInvoicePermissions(KSeFClient ksefClient, String description, String targetNip, String accessToken) throws ApiException {
        GrantEntityPermissionsRequest request = new GrantEntityPermissionsRequestBuilder()
                .withPermissions(List.of(
                        new EntityPermission(EntityPermissionType.INVOICE_READ, true),
                        new EntityPermission(EntityPermissionType.INVOICE_WRITE, false)))
                .withDescription(description)
                .withSubjectIdentifier(new SubjectIdentifier(SubjectIdentifier.IdentifierType.NIP, targetNip))
                .withSubjectDetails(
                        new GrantEntityPermissionsRequest.PermissionsEntitySubjectDetails("Testowo")
                )
                .build();

        OperationResponse response = ksefClient.grantsPermissionEntity(request, accessToken);
        Assertions.assertNotNull(response);

        return response.getReferenceNumber();
    }

    /**
     * Nadaje uprawnienia jednostki podrzędnej na podstawie gotowego żądania i zwraca numer referencyjny operacji.
     */
    public static String grantSubunitPermissions(KSeFClient ksefClient, SubunitPermissionsGrantRequest request, String accessToken) throws ApiException {
        OperationResponse response = ksefClient.grantsPermissionSubUnit(request, accessToken);
        Assertions.assertNotNull(response);
        return response.getReferenceNumber();
    }
}
