package pl.akmf.ksef.sdk;

import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.akmf.ksef.sdk.api.builders.invoices.InvoiceQueryFiltersBuilder;
import pl.akmf.ksef.sdk.api.builders.permission.proxy.GrantAuthorizationPermissionsRequestBuilder;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQueryDateRange;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQueryDateType;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQueryFilters;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQuerySubjectType;
import pl.akmf.ksef.sdk.client.model.invoice.QueryInvoiceMetadataResponse;
import pl.akmf.ksef.sdk.client.model.permission.OperationResponse;
import pl.akmf.ksef.sdk.client.model.permission.proxy.GrantAuthorizationPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.proxy.SubjectIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.search.InvoicePermissionType;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.SchemaVersion;
import pl.akmf.ksef.sdk.client.model.session.SessionValue;
import pl.akmf.ksef.sdk.client.model.session.SystemCode;
import pl.akmf.ksef.sdk.client.model.util.SortOrder;
import pl.akmf.ksef.sdk.configuration.BaseIntegrationTest;
import pl.akmf.ksef.sdk.util.IdentifierGeneratorUtils;

import pl.akmf.ksef.sdk.utls.InvoiceTestUtils;
import pl.akmf.ksef.sdk.utls.SessionTestUtils;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Map;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.isOperationFinished;
import static pl.akmf.ksef.sdk.utls.SessionTestUtils.isInvoicesInSessionProcessed;

class SelfInvoicingIntegrationTest extends BaseIntegrationTest {

    @Test
    void selfInvoicingIntegrationTest() throws JAXBException, IOException, ApiException {
        String contextNip = IdentifierGeneratorUtils.generateRandomNIP();
        String sefInvoicingNip = IdentifierGeneratorUtils.generateRandomNIP();

        String accessToken = authWithCustomNip(contextNip, contextNip).accessToken();

        //grant selfInvoicing role to subject
        grantSelfInvoicingPermission(sefInvoicingNip, accessToken);

        //auth as selfInvoicing subject
        String selfInvoicingAccessToken = authWithCustomNip(sefInvoicingNip, sefInvoicingNip).accessToken();

        EncryptionData encryptionData = cryptographyService.getEncryptionData();

        //Open session and return referenceNumber
        String sessionReferenceNumber = openOnlineSession(encryptionData, selfInvoicingAccessToken);

        //SelfInvoicing
        sendInvoiceOnlineSession(contextNip, sefInvoicingNip, sessionReferenceNumber, encryptionData, selfInvoicingAccessToken);

        //check if invoice has been processed
        await().pollDelay(Duration.ZERO)
                .atMost(50, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isInvoicesInSessionProcessed(ksefClient, sessionReferenceNumber, selfInvoicingAccessToken));

        //check if invoice is found by original seller
        InvoiceQueryFilters request = new InvoiceQueryFiltersBuilder()
                .withSubjectType(InvoiceQuerySubjectType.SUBJECT1)
                .withDateRange(
                        new InvoiceQueryDateRange(InvoiceQueryDateType.INVOICING, OffsetDateTime.now().minusDays(10),
                                OffsetDateTime.now().plusDays(2)))
                .build();

        QueryInvoiceMetadataResponse response = ksefClient.queryInvoiceMetadata(0, 10, SortOrder.ASC, request, accessToken);
        Assertions.assertEquals(1, response.getInvoices().size());
    }

    private String sendInvoiceOnlineSession(String contextNip, String selfInvoicingNip, String sessionReferenceNumber, EncryptionData encryptionData, String accessToken) throws IOException, ApiException {
        String invoice = InvoiceTestUtils.loadInvoiceTemplate("/xml/invoices/sample/invoice_template_v3_self_invoicing.xml", LocalDate.of(2025, 9, 15), Map.of("#nip#", contextNip, "#selfInvocingNip#", selfInvoicingNip));
        return InvoiceTestUtils.sendInvoiceOnlineSession(ksefClient, cryptographyService, sessionReferenceNumber, encryptionData, invoice, accessToken).referenceNumber();
    }

    private void grantSelfInvoicingPermission(String subjectNip, String accessToken) throws ApiException {
        GrantAuthorizationPermissionsRequest.PermissionsAuthorizationSubjectDetails subjectDetails =
                new GrantAuthorizationPermissionsRequest.PermissionsAuthorizationSubjectDetails();
        subjectDetails.setFullName("Test e2e");

        GrantAuthorizationPermissionsRequest request = new GrantAuthorizationPermissionsRequestBuilder()
                .withSubjectIdentifier(new SubjectIdentifier(SubjectIdentifier.IdentifierType.NIP, subjectNip))
                .withPermission(InvoicePermissionType.SELF_INVOICING)
                .withDescription("e2e test grant")
                .withSubjectDetails(subjectDetails)
                .build();

        OperationResponse response = ksefClient.grantsPermissionsProxyEntity(request, accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(15, SECONDS)
                .pollInterval(1, SECONDS)
                .until(() -> isOperationFinished(ksefClient, response.getReferenceNumber(), accessToken));
    }

    private String openOnlineSession(EncryptionData encryptionData, String accessToken) throws ApiException {
        return SessionTestUtils.openOnlineSession(ksefClient, encryptionData, SystemCode.FA_3, SchemaVersion.VERSION_1_0E,
                SessionValue.FA, accessToken);
    }
}
