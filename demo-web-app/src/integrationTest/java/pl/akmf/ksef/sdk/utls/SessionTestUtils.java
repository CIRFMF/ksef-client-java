package pl.akmf.ksef.sdk.utls;

import org.junit.jupiter.api.Assertions;
import pl.akmf.ksef.sdk.api.builders.session.OpenOnlineSessionRequestBuilder;
import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.FormCode;
import pl.akmf.ksef.sdk.client.model.session.SchemaVersion;
import pl.akmf.ksef.sdk.client.model.session.SessionInvoiceStatusResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionInvoicesResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionStatusResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionValue;
import pl.akmf.ksef.sdk.client.model.session.SystemCode;
import pl.akmf.ksef.sdk.client.model.session.online.OpenOnlineSessionRequest;
import pl.akmf.ksef.sdk.client.model.session.online.OpenOnlineSessionResponse;
import java.util.Objects;

/**
 * Metody pomocnicze testów integracyjnych dotyczące sesji interaktywnych (otwieranie sesji, oczekiwanie na przetworzenie faktur, UPO).
 */
public final class SessionTestUtils {

    private SessionTestUtils() {
    }

    /**
     * Otwiera sesję interaktywną dla podanego schematu faktury i zwraca numer referencyjny sesji.
     */
    public static String openOnlineSession(KSeFClient ksefClient, EncryptionData encryptionData, SystemCode systemCode,
            SchemaVersion schemaVersion, SessionValue value, String accessToken) throws ApiException {
        OpenOnlineSessionRequest request = new OpenOnlineSessionRequestBuilder()
                .withFormCode(new FormCode(systemCode, schemaVersion, value))
                .withEncryptionInfo(encryptionData.encryptionInfo())
                .build();

        OpenOnlineSessionResponse openOnlineSessionResponse = ksefClient.openOnlineSession(request, accessToken);
        Assertions.assertNotNull(openOnlineSessionResponse);
        Assertions.assertNotNull(openOnlineSessionResponse.getReferenceNumber());
        return openOnlineSessionResponse.getReferenceNumber();
    }

    /**
     * Sprawdza, czy w sesji przetworzono poprawnie co najmniej jedną fakturę; błąd API kończy test.
     */
    public static boolean isInvoicesInSessionProcessed(KSeFClient ksefClient, String sessionReferenceNumber, String accessToken) {
        try {
            SessionStatusResponse statusResponse = ksefClient.getSessionStatus(sessionReferenceNumber, accessToken);
            return statusResponse != null &&
                    statusResponse.getSuccessfulInvoiceCount() != null &&
                    statusResponse.getSuccessfulInvoiceCount() > 0;
        } catch (Exception e) {
            Assertions.fail(e.getMessage());
        }
        return false;
    }

    /**
     * Sprawdza, czy w sesji przetworzono poprawnie co najmniej jedną fakturę; błąd API jest traktowany jako "jeszcze nie gotowe" (zwraca false).
     */
    public static boolean isInvoicesInSessionProcessedIgnoringErrors(KSeFClient ksefClient, String sessionReferenceNumber, String accessToken) {
        try {
            SessionStatusResponse statusResponse = ksefClient.getSessionStatus(sessionReferenceNumber, accessToken);
            return statusResponse != null &&
                    statusResponse.getSuccessfulInvoiceCount() != null &&
                    statusResponse.getSuccessfulInvoiceCount() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Czeka, aż faktura zostanie zapisana (otrzyma numer KSeF) i zwraca jej numer KSeF.
     */
    public static boolean waitForStoringInvoice(KSeFClient ksefClient, String sessionReferenceNumber, String invoiceReferenceNumber, String accessToken) {
        try {
            SessionInvoiceStatusResponse statusResponse = ksefClient.getSessionInvoiceStatus(sessionReferenceNumber, invoiceReferenceNumber, accessToken);
            return Objects.nonNull(statusResponse.getPermanentStorageDate());
        } catch (Exception e) {
            Assertions.fail(e.getMessage());
        }
        return false;
    }

    /**
     * Pobiera statusy faktur z sesji interaktywnej.
     */
    public static SessionInvoiceStatusResponse getOnlineSessionDocuments(KSeFClient ksefClient, String sessionReferenceNumber, String accessToken) throws ApiException {
        SessionInvoicesResponse sessionInvoices = ksefClient.getSessionInvoices(sessionReferenceNumber, null, 10, accessToken);
        Assertions.assertEquals(1, sessionInvoices.getInvoices().size());
        SessionInvoiceStatusResponse invoice = sessionInvoices.getInvoices().getFirst();
        Assertions.assertNotNull(invoice);
        Assertions.assertNotNull(invoice.getOrdinalNumber());
        Assertions.assertNotNull(invoice.getInvoiceNumber());
        Assertions.assertNotNull(invoice.getKsefNumber());
        Assertions.assertNotNull(invoice.getReferenceNumber());
        Assertions.assertNotNull(invoice.getInvoiceHash());
        Assertions.assertNotNull(invoice.getInvoicingDate());
        Assertions.assertNotNull(invoice.getStatus());
        Assertions.assertEquals(200, invoice.getStatus().getCode());

        return invoice;
    }

    /**
     * Pobiera UPO pojedynczej faktury z sesji interaktywnej.
     */
    public static void getOnlineSessionInvoiceUpo(KSeFClient ksefClient, String sessionReferenceNumber, String ksefNumber, String accessToken) throws ApiException {
        byte[] upoResponse = ksefClient.getSessionInvoiceUpoByKsefNumber(sessionReferenceNumber, ksefNumber, accessToken);

        Assertions.assertNotNull(upoResponse);
    }
}
