package pl.akmf.ksef.sdk;

import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.akmf.ksef.sdk.api.builders.invoices.InvoiceQueryFiltersBuilder;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQueryDateRange;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQueryDateType;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQueryFilters;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQuerySubjectType;
import pl.akmf.ksef.sdk.client.model.invoice.QueryInvoiceMetadataResponse;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.SchemaVersion;
import pl.akmf.ksef.sdk.client.model.session.SessionValue;
import pl.akmf.ksef.sdk.client.model.session.SystemCode;
import pl.akmf.ksef.sdk.client.model.util.SortOrder;
import pl.akmf.ksef.sdk.configuration.BaseIntegrationTest;
import pl.akmf.ksef.sdk.util.IdentifierGeneratorUtils;
import pl.akmf.ksef.sdk.utls.InvoiceTestUtils;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Map;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static pl.akmf.ksef.sdk.utls.SessionTestUtils.isInvoicesInSessionProcessed;
import static pl.akmf.ksef.sdk.utls.SessionTestUtils.openOnlineSession;
import static pl.akmf.ksef.sdk.utls.SessionTestUtils.waitForStoringInvoice;

class SearchInvoiceForSubject3IntegrationTest extends BaseIntegrationTest {

    @Test
    void queryInvoiceE2EForSubject3Test() throws JAXBException, IOException, ApiException {
        String contextNip = IdentifierGeneratorUtils.generateRandomNIP();
        String recipientNip = IdentifierGeneratorUtils.generateRandomNIP();
        String companyAccessToken = authWithCustomNip(contextNip, contextNip).accessToken();

        EncryptionData encryptionData = cryptographyService.getEncryptionData();

        //open Session as company && send invoice
        String sessionReferenceNumber = openOnlineSession(ksefClient, encryptionData, SystemCode.FA_3, SchemaVersion.VERSION_1_0E, SessionValue.FA, companyAccessToken);

        String invoiceReferenceNumber = sendInvoiceOnlineSession(contextNip, recipientNip, recipientNip, sessionReferenceNumber,
                encryptionData, "/xml/invoices/sample/invoice-template-fa-3-with-custom-subject_3.xml", companyAccessToken);

        //check if invoice has been processed correctly
        await().pollDelay(Duration.ZERO)
                .atMost(50, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isInvoicesInSessionProcessed(ksefClient, sessionReferenceNumber, companyAccessToken));

        await().pollDelay(Duration.ZERO)
                .atMost(50, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> waitForStoringInvoice(ksefClient, sessionReferenceNumber, invoiceReferenceNumber, companyAccessToken));

        //auth as recipient (subject3 )
        String recipientAccessToken = authWithCustomNip(recipientNip, recipientNip).accessToken();

        //check if invoice can be accessed by recipient
        getInvoiceMetadata(recipientAccessToken);
    }

    private void getInvoiceMetadata(String accessToken) throws ApiException {
        InvoiceQueryFilters request = new InvoiceQueryFiltersBuilder()
                .withSubjectType(InvoiceQuerySubjectType.SUBJECT3)
                .withDateRange(
                        new InvoiceQueryDateRange(InvoiceQueryDateType.INVOICING, OffsetDateTime.now().minusDays(10),
                                OffsetDateTime.now().plusDays(2)))
                .build();

        QueryInvoiceMetadataResponse response = ksefClient.queryInvoiceMetadata(0, 10, SortOrder.ASC, request, accessToken);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(1, response.getInvoices().size());
    }

    private String sendInvoiceOnlineSession(String nip, String recipientNip, String thirdSubject, String sessionReferenceNumber,
                                            EncryptionData encryptionData, String path, String accessToken) throws IOException, ApiException {
        String invoice = InvoiceTestUtils.loadInvoiceTemplate(path,
                LocalDate.of(2025, 9, 15),
                Map.of("#nip#", nip,
                        "#subject2nip#", recipientNip,
                        "#subject3IdentifierValue#", InvoiceTestUtils.thirdSubjectIdentifierXml(thirdSubject)
                )
        );
        return InvoiceTestUtils.sendInvoiceOnlineSession(ksefClient, cryptographyService, sessionReferenceNumber, encryptionData, invoice, accessToken).referenceNumber();
    }
}
