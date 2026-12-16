package pl.akmf.ksef.sdk.utls;

import org.junit.jupiter.api.Assertions;
import pl.akmf.ksef.sdk.api.builders.session.SendInvoiceOnlineSessionRequestBuilder;
import pl.akmf.ksef.sdk.client.interfaces.CryptographyService;
import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceExportStatus;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.FileMetadata;
import pl.akmf.ksef.sdk.client.model.session.online.SendInvoiceOnlineSessionRequest;
import pl.akmf.ksef.sdk.client.model.session.online.SendInvoiceResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

import static pl.akmf.ksef.sdk.utls.ResourceUtils.readBytesFromPath;

/**
 * Metody pomocnicze testów integracyjnych dotyczące faktur.
 */
public final class InvoiceTestUtils {

    private InvoiceTestUtils() {
    }

    /**
     * Sprawdza, czy faktura jest już dostępna do pobrania (zapytanie o metadane zwraca wynik).
     */
    public static Boolean isInvoiceFetched(KSeFClient ksefClient, String referenceNumber, String accessToken) throws ApiException {
        InvoiceExportStatus response = ksefClient.checkStatusAsyncQueryInvoice(referenceNumber, accessToken);

        Assertions.assertNotNull(response);
        return response.getStatus().getCode().equals(200);
    }

    /**
     * Wynik wysłania faktury w sesji interaktywnej.
     *
     * @param referenceNumber numer referencyjny faktury nadany przez KSeF
     * @param invoiceHash     skrót SHA-256 faktury (liczony przed zaszyfrowaniem)
     */
    public record SentInvoice(String referenceNumber, String invoiceHash) {
    }

    /**
     * Wczytuje szablon faktury z classpath i podstawia placeholdery: wskazane w {@code replacements},
     * {@code #invoicing_date#} (format yyyy-MM-dd) oraz {@code #invoice_number#} (losowy UUID).
     *
     * @param path         bezwzględna ścieżka szablonu
     * @param invoicingDate data wystawienia wstawiana w miejsce {@code #invoicing_date#}
     * @param replacements dodatkowe podstawienia (placeholder -> wartość)
     * @return treść faktury (XML)
     */
    public static String loadInvoiceTemplate(String path, LocalDate invoicingDate, Map<String, String> replacements) throws IOException {
        String template = new String(readBytesFromPath(path), StandardCharsets.UTF_8);
        for (Map.Entry<String, String> replacement : replacements.entrySet()) {
            template = template.replace(replacement.getKey(), replacement.getValue());
        }
        return template
                .replace("#invoicing_date#", invoicingDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                .replace("#invoice_number#", UUID.randomUUID().toString());
    }

    /**
     * Zwraca fragment XML identyfikujący trzeci podmiot: {@code <NIP>} dla 10-znakowego identyfikatora,
     * w pozostałych przypadkach {@code <IDWew>}.
     */
    public static String thirdSubjectIdentifierXml(String thirdSubject) {
        return thirdSubject.length() == 10 ? "<NIP>" + thirdSubject + "</NIP>" : "<IDWew>" + thirdSubject + "</IDWew>";
    }

    /**
     * Szyfruje fakturę kluczem sesji i wysyła ją w sesji interaktywnej (zwykły tryb, bez korekty technicznej).
     *
     * @return numer referencyjny faktury i jej skrót
     */
    public static SentInvoice sendInvoiceOnlineSession(KSeFClient ksefClient, CryptographyService cryptographyService,
                                                       String sessionReferenceNumber, EncryptionData encryptionData,
                                                       String invoiceXml, String accessToken) throws ApiException {
        return sendInvoiceOnlineSession(ksefClient, cryptographyService, sessionReferenceNumber, encryptionData,
                invoiceXml, false, null, accessToken);
    }

    /**
     * Szyfruje fakturę kluczem sesji i wysyła ją w sesji interaktywnej.
     *
     * @param offlineMode             czy faktura jest wysyłana w trybie offline
     * @param hashOfCorrectedInvoice  skrót korygowanej faktury (korekta techniczna); {@code null} lub pusty - pomijany
     * @return numer referencyjny faktury i jej skrót
     */
    public static SentInvoice sendInvoiceOnlineSession(KSeFClient ksefClient, CryptographyService cryptographyService,
                                                       String sessionReferenceNumber, EncryptionData encryptionData,
                                                       String invoiceXml, boolean offlineMode, String hashOfCorrectedInvoice,
                                                       String accessToken) throws ApiException {
        byte[] invoice = invoiceXml.getBytes(StandardCharsets.UTF_8);
        byte[] encryptedInvoice = cryptographyService.encryptBytesWithAES256(invoice, encryptionData.cipherKey(), encryptionData.cipherIv());
        FileMetadata invoiceMetadata = cryptographyService.getMetaData(invoice);
        FileMetadata encryptedInvoiceMetadata = cryptographyService.getMetaData(encryptedInvoice);

        SendInvoiceOnlineSessionRequest request = new SendInvoiceOnlineSessionRequestBuilder()
                .withInvoiceHash(invoiceMetadata.getHashSHA())
                .withInvoiceSize(invoiceMetadata.getFileSize())
                .withEncryptedInvoiceHash(encryptedInvoiceMetadata.getHashSHA())
                .withEncryptedInvoiceSize(encryptedInvoiceMetadata.getFileSize())
                .withEncryptedInvoiceContent(Base64.getEncoder().encodeToString(encryptedInvoice))
                .withOfflineMode(offlineMode)
                .build();
        if (hashOfCorrectedInvoice != null && !hashOfCorrectedInvoice.isBlank()) {
            request.setHashOfCorrectedInvoice(hashOfCorrectedInvoice);
        }

        SendInvoiceResponse response = ksefClient.onlineSessionSendInvoice(sessionReferenceNumber, request, accessToken);
        Assertions.assertNotNull(response);
        Assertions.assertNotNull(response.getReferenceNumber());
        return new SentInvoice(response.getReferenceNumber(), invoiceMetadata.getHashSHA());
    }
}
