package pl.akmf.ksef.sdk;

import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.StatusInfo;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.SchemaVersion;
import pl.akmf.ksef.sdk.client.model.session.SessionInvoiceStatusResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionStatusResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionValue;
import pl.akmf.ksef.sdk.client.model.session.SystemCode;
import pl.akmf.ksef.sdk.client.model.session.UpoPageResponse;
import pl.akmf.ksef.sdk.configuration.BaseIntegrationTest;
import pl.akmf.ksef.sdk.system.KSeFNumberValidator;
import pl.akmf.ksef.sdk.util.IdentifierGeneratorUtils;
import pl.akmf.ksef.sdk.utls.InvoiceTestUtils;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static pl.akmf.ksef.sdk.client.Headers.X_MS_META_ACQUISITION_DATE;
import static pl.akmf.ksef.sdk.client.Headers.X_MS_META_HASH;
import static pl.akmf.ksef.sdk.client.Headers.X_MS_META_PERMANENT_STORAGE_DATE;
import static pl.akmf.ksef.sdk.utls.SessionTestUtils.getOnlineSessionDocuments;
import static pl.akmf.ksef.sdk.utls.SessionTestUtils.getOnlineSessionInvoiceUpo;
import static pl.akmf.ksef.sdk.utls.SessionTestUtils.isInvoicesInSessionProcessedIgnoringErrors;
import static pl.akmf.ksef.sdk.utls.SessionTestUtils.openOnlineSession;

class OnlineSessionIntegrationTest extends BaseIntegrationTest {

    private EncryptionData encryptionData;
    private String invSha;

    @Test
    void onlineSessionE2EIntegrationTest() throws JAXBException, IOException, ApiException {
        String contextNip = IdentifierGeneratorUtils.generateRandomNIP();
        String accessToken = authWithCustomNip(contextNip, contextNip).accessToken();

        encryptionData = cryptographyService.getEncryptionData();

        // Step 1: Open session and return referenceNumber
        String sessionReferenceNumber = openOnlineSession(ksefClient, encryptionData, SystemCode.FA_2, SchemaVersion.VERSION_1_0E, SessionValue.FA, accessToken);

        // Step 2: Send invoice
        String invoiceReferenceNumber = sendInvoiceOnlineSession(contextNip, sessionReferenceNumber, encryptionData,
                "/xml/invoices/sample/invoice-template.xml", accessToken);

        // Wait for invoice to be processed && check session status
        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isInvoicesInSessionProcessedIgnoringErrors(ksefClient, sessionReferenceNumber, accessToken));

        // Step 3: Close session
        ksefClient.closeOnlineSession(sessionReferenceNumber, accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isUpoGenerated(sessionReferenceNumber, accessToken));

        // Step 4: Get documents
        SessionInvoiceStatusResponse sessionInvoice = getOnlineSessionDocuments(ksefClient, sessionReferenceNumber, accessToken);
        String ksefNumber = sessionInvoice.getKsefNumber();

        // Step 5: Get status after close
        String upoReferenceNumber = getOnlineSessionUpoAfterCloseSession(sessionReferenceNumber, accessToken);

        // Step 6: Get UPO
        getOnlineSessionInvoiceUpo(ksefClient, sessionReferenceNumber, ksefNumber, accessToken);
        getOnlineSessionInvoiceUpoByInvoiceReferenceNumber(sessionReferenceNumber, invoiceReferenceNumber, accessToken);

        // Step 7: Get session UPO
        getOnlineSessionUpo(sessionReferenceNumber, upoReferenceNumber, accessToken);

        ksefClient.getResponseHeaderCaptureHandler().subscribe(X_MS_META_HASH);
        ksefClient.getResponseHeaderCaptureHandler().subscribe(X_MS_META_ACQUISITION_DATE);
        ksefClient.getResponseHeaderCaptureHandler().subscribe(X_MS_META_PERMANENT_STORAGE_DATE);
        try {
            // Step 8: Get invoice
            getInvoice(sessionInvoice.getKsefNumber(), accessToken);

            // sprawdzenie czy hash faktury który zwraca api w ksefClient.getInvoice() zgadza się z hashem faktury którą wysłalismy
            // getAndClear() odczytuje i czyści zapisane nagłówki w jednej, atomowej operacji (zastępuje getCaptured() + clear())
            Map<String, Map<String, List<String>>> capturedHeaders = ksefClient.getResponseHeaderCaptureHandler().getAndClear();
            Assertions.assertTrue(capturedHeaders.entrySet().stream()
                    .anyMatch(entry -> {
                        var values = entry.getValue().get(X_MS_META_HASH.toLowerCase());
                        return values != null &&
                                values.stream()
                                        .anyMatch(v -> v.contains(invSha));
                    })
            );

            capturedHeaders.values().forEach(headers -> {
                System.out.println("Data nadania numeru KSeF: " + headers.get(X_MS_META_ACQUISITION_DATE));
                System.out.println("Data trwałego zapisu: " + headers.get(X_MS_META_PERMANENT_STORAGE_DATE));
                System.out.println("SHA-256: " + headers.get(X_MS_META_HASH));
            });
        } finally {
            ksefClient.getResponseHeaderCaptureHandler().unsubscribe(X_MS_META_HASH);
            ksefClient.getResponseHeaderCaptureHandler().unsubscribe(X_MS_META_ACQUISITION_DATE);
            ksefClient.getResponseHeaderCaptureHandler().unsubscribe(X_MS_META_PERMANENT_STORAGE_DATE);
        }
    }

    @Test
    void shouldReturn445SessionStatusWhileSendingWrongInvoiceAndCloseSession() throws JAXBException, IOException, ApiException {
        String wrongNip = "123";
        String contextNip = IdentifierGeneratorUtils.generateRandomNIP();
        String accessToken = authWithCustomNip(contextNip, contextNip).accessToken();

        encryptionData = cryptographyService.getEncryptionData();

        String sessionReferenceNumber = openOnlineSession(ksefClient, encryptionData, SystemCode.FA_2, SchemaVersion.VERSION_1_0E, SessionValue.FA, accessToken);

        sendInvoiceOnlineSession(wrongNip, sessionReferenceNumber, encryptionData, "/xml/invoices/sample/invoice-template.xml", accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> {
                    SessionStatusResponse statusResponse = ksefClient.getSessionStatus(sessionReferenceNumber, accessToken);
                    return statusResponse.getFailedInvoiceCount() != null && statusResponse.getFailedInvoiceCount() > 0;
                });

        ksefClient.closeOnlineSession(sessionReferenceNumber, accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> {
                    SessionStatusResponse statusResponse = ksefClient.getSessionStatus(sessionReferenceNumber, accessToken);
                    StatusInfo sessionStatus = statusResponse.getStatus();
                    return statusResponse.getFailedInvoiceCount() > 0 && sessionStatus.getCode() == 445;
                });
    }

    @Test
    void onlineSessionV3E2EIntegrationTest() throws JAXBException, IOException, ApiException {
        String contextNip = IdentifierGeneratorUtils.generateRandomNIP();
        String accessToken = authWithCustomNip(contextNip, contextNip).accessToken();

        encryptionData = cryptographyService.getEncryptionData();

        // Step 1: Open session and return referenceNumber
        String sessionReferenceNumber = openOnlineSession(ksefClient, encryptionData, SystemCode.FA_3, SchemaVersion.VERSION_1_0E, SessionValue.FA, accessToken);

        // Step 2: Send invoice
        String invoiceReferenceNumber = sendInvoiceOnlineSession(contextNip, sessionReferenceNumber, encryptionData,
                "/xml/invoices/sample/invoice-template_v3.xml", accessToken);

        // Wait for invoice to be processed
        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isInvoicesInSessionProcessedIgnoringErrors(ksefClient, sessionReferenceNumber, accessToken));

        // Step 3: Close session
        ksefClient.closeOnlineSession(sessionReferenceNumber, accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isUpoGenerated(sessionReferenceNumber, accessToken));

        // Step 4: Get documents
        SessionInvoiceStatusResponse sessionInvoice = getOnlineSessionDocuments(ksefClient, sessionReferenceNumber, accessToken);
        String ksefNumber = sessionInvoice.getKsefNumber();

        validKseFNumber(ksefNumber);
        // Step 5: Get status after close
        String upoReferenceNumber = getOnlineSessionUpoAfterCloseSession(sessionReferenceNumber, accessToken);

        // Step 6: Get UPO
        getOnlineSessionInvoiceUpo(ksefClient, sessionReferenceNumber, ksefNumber, accessToken);
        getOnlineSessionInvoiceUpoByInvoiceReferenceNumber(sessionReferenceNumber, invoiceReferenceNumber, accessToken);

        // Step 7 Get session UPO
        getOnlineSessionUpo(sessionReferenceNumber, upoReferenceNumber, accessToken);

        // Step 8: Get invoice
        getInvoice(sessionInvoice.getKsefNumber(), accessToken);
    }

    private static void validKseFNumber(String ksefNumber) {
        KSeFNumberValidator.ValidationResult result = KSeFNumberValidator.isValid(ksefNumber);

        Assertions.assertTrue(result.isValid());
    }

    private boolean isUpoGenerated(String sessionReferenceNumber, String accessToken) {
        try {
            SessionStatusResponse statusResponse = ksefClient.getSessionStatus(sessionReferenceNumber, accessToken);
            return statusResponse != null && statusResponse.getStatus().getCode() == 200;
        } catch (Exception e) {
            Assertions.fail(e.getMessage());
        }
        return false;
    }

    private String getOnlineSessionUpoAfterCloseSession(String sessionReferenceNumber, String accessToken) throws ApiException {
        SessionStatusResponse statusResponse = ksefClient.getSessionStatus(sessionReferenceNumber, accessToken);
        Assertions.assertNotNull(statusResponse);
        Assertions.assertNotNull(statusResponse.getSuccessfulInvoiceCount());
        Assertions.assertEquals(1, (int) statusResponse.getSuccessfulInvoiceCount());
        Assertions.assertNull(statusResponse.getFailedInvoiceCount());
        Assertions.assertNotNull(statusResponse.getUpo());
        Assertions.assertEquals(200, (int) statusResponse.getStatus().getCode());
        UpoPageResponse upoPageResponse = statusResponse.getUpo().getPages().getFirst();
        Assertions.assertNotNull(upoPageResponse);
        Assertions.assertNotNull(upoPageResponse.getReferenceNumber());

        return upoPageResponse.getReferenceNumber();
    }

    private String sendInvoiceOnlineSession(String nip, String sessionReferenceNumber, EncryptionData encryptionData,
                                            String path, String accessToken) throws IOException, ApiException {
        String invoice = InvoiceTestUtils.loadInvoiceTemplate(path, LocalDate.of(2025, 6, 15), Map.of("#nip#", nip));
        InvoiceTestUtils.SentInvoice sentInvoice = InvoiceTestUtils.sendInvoiceOnlineSession(ksefClient, cryptographyService, sessionReferenceNumber, encryptionData, invoice, accessToken);
        invSha = sentInvoice.invoiceHash();
        return sentInvoice.referenceNumber();
    }

    private void getOnlineSessionInvoiceUpoByInvoiceReferenceNumber(String sessionReferenceNumber, String invoiceReferenceNumber, String accessToken) throws ApiException {
        byte[] upoResponse = ksefClient.getSessionInvoiceUpoByReferenceNumber(sessionReferenceNumber, invoiceReferenceNumber, accessToken);

        Assertions.assertNotNull(upoResponse);
    }

    private void getOnlineSessionUpo(String sessionReferenceNumber, String upoReferenceNumber, String accessToken) throws ApiException {
        byte[] sessionUpo = ksefClient.getSessionUpo(sessionReferenceNumber, upoReferenceNumber, accessToken);

        Assertions.assertNotNull(sessionUpo);
    }

    private void getInvoice(String ksefNumber, String accessToken) throws ApiException {
        byte[] invoice = ksefClient.getInvoice(ksefNumber, accessToken);
        Assertions.assertNotNull(invoice);
    }
}