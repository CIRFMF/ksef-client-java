package pl.akmf.ksef.sdk.utls;

import org.junit.jupiter.api.Assertions;
import pl.akmf.ksef.sdk.api.builders.batch.OpenBatchSessionRequestBuilder;
import pl.akmf.ksef.sdk.client.interfaces.CryptographyService;
import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.EncryptionInfo;
import pl.akmf.ksef.sdk.client.model.session.FileMetadata;
import pl.akmf.ksef.sdk.client.model.session.FormCode;
import pl.akmf.ksef.sdk.client.model.session.SchemaVersion;
import pl.akmf.ksef.sdk.client.model.session.SessionStatusResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionValue;
import pl.akmf.ksef.sdk.client.model.session.SystemCode;
import pl.akmf.ksef.sdk.client.model.session.batch.BatchFileInfo;
import pl.akmf.ksef.sdk.client.model.session.batch.BatchFilePartInfo;
import pl.akmf.ksef.sdk.client.model.session.batch.BatchPartSendingInfo;
import pl.akmf.ksef.sdk.client.model.session.batch.BatchPartStreamSendingInfo;
import pl.akmf.ksef.sdk.client.model.session.batch.CompressionType;
import pl.akmf.ksef.sdk.client.model.session.batch.OpenBatchSessionRequest;
import pl.akmf.ksef.sdk.client.model.session.batch.OpenBatchSessionResponse;
import pl.akmf.ksef.sdk.client.model.util.ZipInputStreamWithSize;
import pl.akmf.ksef.sdk.system.FilesUtil;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;

/**
 * Metody pomocnicze testów integracyjnych dotyczące sesji wsadowych.
 */
public final class BatchTestUtils {

    private BatchTestUtils() {
    }

    /**
     * Szyfruje części paczki ZIP kluczem symetrycznym (AES-256) i zwraca zaszyfrowane części.
     */
    public static List<BatchPartSendingInfo> encryptZipParts(CryptographyService cryptographyService, List<byte[]> packedFilesParts, byte[] cipherKey, byte[] cipherIv) {
        List<BatchPartSendingInfo> encryptedPackedFilesParts = new ArrayList<>();
        for (int i = 0; i < packedFilesParts.size(); i++) {
            byte[] encryptedPackedFilesPart = cryptographyService.encryptBytesWithAES256(
                    packedFilesParts.get(i),
                    cipherKey,
                    cipherIv
            );
            FileMetadata packedFilesPartMetadata = cryptographyService.getMetaData(encryptedPackedFilesPart);
            encryptedPackedFilesParts.add(new BatchPartSendingInfo(encryptedPackedFilesPart, packedFilesPartMetadata, (i + 1)));
        }
        return encryptedPackedFilesParts;
    }

    /**
     * Buduje żądanie otwarcia sesji wsadowej dla paczki zaszyfrowanej w częściach (tablice bajtów).
     *
     * @param systemCode          kod systemowy schematu faktur (np. FA_2, FA_3)
     * @param packedFilesMetadata metadane niezaszyfrowanej paczki (ZIP/TAR.GZ)
     * @param encryptedZipParts   zaszyfrowane części paczki
     * @param encryptionData      dane szyfrowania sesji
     * @param compressionType     rodzaj kompresji ({@code null} = domyślna)
     */
    public static OpenBatchSessionRequest buildOpenBatchSessionRequest(SystemCode systemCode, FileMetadata packedFilesMetadata,
                                                                       List<BatchPartSendingInfo> encryptedZipParts,
                                                                       EncryptionData encryptionData, CompressionType compressionType) {
        OpenBatchSessionRequestBuilder builder = OpenBatchSessionRequestBuilder.create()
                .withFormCode(systemCode, SchemaVersion.VERSION_1_0E, SessionValue.FA)
                .withOfflineMode(false)
                .withBatchFile(packedFilesMetadata.getFileSize(), packedFilesMetadata.getHashSHA(), compressionType);
        for (int i = 0; i < encryptedZipParts.size(); i++) {
            BatchPartSendingInfo part = encryptedZipParts.get(i);
            builder = builder.addBatchFilePart(i + 1,
                    part.getMetadata().getFileSize(), part.getMetadata().getHashSHA());
        }
        return builder.endBatchFile()
                .withEncryption(
                        encryptionData.encryptionInfo().getEncryptedSymmetricKey(),
                        encryptionData.encryptionInfo().getInitializationVector(),
                        encryptionData.encryptionInfo().getPublicKeyId()
                )
                .build();
    }

    /**
     * Buduje żądanie otwarcia sesji wsadowej dla paczki ZIP przesyłanej strumieniowo (zawsze kompresja ZIP).
     */
    public static OpenBatchSessionRequest buildOpenBatchSessionRequestForStream(SystemCode systemCode, FileMetadata zipMetadata,
                                                                                List<BatchPartStreamSendingInfo> encryptedZipParts,
                                                                                EncryptionData encryptionData) {
        OpenBatchSessionRequestBuilder builder = OpenBatchSessionRequestBuilder.create()
                .withFormCode(systemCode, SchemaVersion.VERSION_1_0E, SessionValue.FA)
                .withOfflineMode(false)
                .withBatchFile(zipMetadata.getFileSize(), zipMetadata.getHashSHA(), CompressionType.Zip);
        for (int i = 0; i < encryptedZipParts.size(); i++) {
            BatchPartStreamSendingInfo part = encryptedZipParts.get(i);
            builder = builder.addBatchFilePart(i + 1,
                    part.getMetadata().getFileSize(), part.getMetadata().getHashSHA());
        }
        return builder.endBatchFile()
                .withEncryption(
                        encryptionData.encryptionInfo().getEncryptedSymmetricKey(),
                        encryptionData.encryptionInfo().getInitializationVector(),
                        encryptionData.encryptionInfo().getPublicKeyId()
                )
                .build();
    }

    public static OpenBatchSessionRequest newOpenBatchSessionRequest(FileMetadata packedFilesMetadata, List<BatchPartSendingInfo> encryptedZipParts, EncryptionData encryptionData) {
        BatchFileInfo batchFile = new BatchFileInfo();
        batchFile.setFileSize(packedFilesMetadata.getFileSize());
        batchFile.setFileHash(packedFilesMetadata.getHashSHA());
        List<BatchFilePartInfo> parts = new ArrayList<>();
        for (int i = 0; i < encryptedZipParts.size(); i++) {
            BatchPartSendingInfo part = encryptedZipParts.get(i);
            BatchFilePartInfo batchFilePartInfo = new BatchFilePartInfo();
            batchFilePartInfo.setOrdinalNumber(i + 1);
            batchFilePartInfo.setFileSize(part.getMetadata().getFileSize());
            batchFilePartInfo.setFileHash(part.getMetadata().getHashSHA());
            parts.add(batchFilePartInfo);
        }

        batchFile.setFileParts(parts);
        batchFile.setCompressionType(CompressionType.TarGz);
        OpenBatchSessionRequest openBatchSessionRequest = new OpenBatchSessionRequest();
        openBatchSessionRequest.setFormCode(new FormCode(SystemCode.FA_2, SchemaVersion.VERSION_1_0E, SessionValue.FA));
        openBatchSessionRequest.setBatchFile(batchFile);
        openBatchSessionRequest.setEncryption(new EncryptionInfo(
                encryptionData.encryptionInfo().getEncryptedSymmetricKey(),
                encryptionData.encryptionInfo().getInitializationVector(),
                encryptionData.encryptionInfo().getPublicKeyId()
        ));
        openBatchSessionRequest.setOfflineMode(false);

        return openBatchSessionRequest;
    }

    /**
     * Pakuje faktury (ZIP albo TAR.GZ), dzieli i szyfruje paczkę, otwiera sesję wsadową i wysyła wszystkie części.
     *
     * @param invoicesInMemory faktury: nazwa pliku -> zawartość
     * @param partsCount       liczba części, na które dzielona jest paczka
     * @param compressionType  rodzaj kompresji ({@code null} lub ZIP = ZIP)
     * @return numer referencyjny sesji wsadowej
     */
    public static String openBatchSessionAndSendParts(KSeFClient ksefClient, CryptographyService cryptographyService,
                                                      SystemCode systemCode, Map<String, byte[]> invoicesInMemory, int partsCount,
                                                      CompressionType compressionType, EncryptionData encryptionData,
                                                      String accessToken) throws IOException, ApiException {
        byte[] packedFilesBytes;
        if (compressionType == null || compressionType == CompressionType.Zip) {
            packedFilesBytes = FilesUtil.createZip(invoicesInMemory);
        } else {
            packedFilesBytes = FilesUtil.createTarGz(invoicesInMemory);
        }
        FileMetadata packedFilesMetadata = cryptographyService.getMetaData(packedFilesBytes);
        List<byte[]> packedFilesParts = FilesUtil.splitZip(partsCount, packedFilesBytes);
        List<BatchPartSendingInfo> encryptedPackedFilesParts = encryptZipParts(cryptographyService, packedFilesParts, encryptionData.cipherKey(), encryptionData.cipherIv());
        OpenBatchSessionRequest request = buildOpenBatchSessionRequest(systemCode, packedFilesMetadata, encryptedPackedFilesParts, encryptionData, compressionType);
        OpenBatchSessionResponse response = ksefClient.openBatchSession(request, accessToken);
        Assertions.assertNotNull(response.getReferenceNumber());
        ksefClient.sendBatchParts(response, encryptedPackedFilesParts);
        return response.getReferenceNumber();
    }

    /**
     * Pakuje faktury do ZIP (strumień), dzieli i szyfruje paczkę, otwiera sesję wsadową i wysyła części strumieniowo.
     * Sesja NIE jest zamykana.
     *
     * @return odpowiedź otwarcia sesji wsadowej (zawiera numer referencyjny sesji)
     */
    public static OpenBatchSessionResponse openBatchSessionAndSendStreamParts(KSeFClient ksefClient, CryptographyService cryptographyService,
                                                                              SystemCode systemCode, Map<String, byte[]> invoicesInMemory,
                                                                              int partsCount, EncryptionData encryptionData,
                                                                              String accessToken) throws IOException, ApiException {
        ZipInputStreamWithSize zipInputStreamWithSize = FilesUtil.createZipInputStream(invoicesInMemory);
        InputStream zipInputStream = zipInputStreamWithSize.getInputStream();
        int zipLength = zipInputStreamWithSize.getZipLength();
        FileMetadata zipMetadata = cryptographyService.getMetaData(zipInputStream);
        zipInputStream.reset();
        List<BatchPartStreamSendingInfo> encryptedStreamParts = FilesUtil.splitAndEncryptZipStream(zipInputStream, partsCount, zipLength, encryptionData.cipherKey(),
                encryptionData.cipherIv(), cryptographyService);
        OpenBatchSessionRequest request = buildOpenBatchSessionRequestForStream(systemCode, zipMetadata, encryptedStreamParts, encryptionData);
        OpenBatchSessionResponse response = ksefClient.openBatchSession(request, accessToken);
        Assertions.assertNotNull(response.getReferenceNumber());
        ksefClient.sendBatchPartsWithStream(response, encryptedStreamParts);
        return response;
    }

    /**
     * Czeka (odpytując co 2 s, maksymalnie {@code timeoutSeconds}), aż sesja wsadowa osiągnie oczekiwany kod statusu,
     * a następnie sprawdza liczniki faktur (wszystkie, udane, nieudane).
     *
     * @return odpowiedź ze statusem sesji
     */
    public static SessionStatusResponse waitForBatchSessionStatus(KSeFClient ksefClient, String referenceNumber, String accessToken,
                                                                  int expectedStatusCode, Integer expectedInvoiceCount,
                                                                  Integer expectedSuccessfulInvoiceCount,
                                                                  Integer expectedFailedInvoicesCount, int timeoutSeconds) throws ApiException {
        await().pollDelay(Duration.ZERO)
                .atMost(timeoutSeconds, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> {
                    SessionStatusResponse response = ksefClient.getSessionStatus(referenceNumber, accessToken);
                    return response.getStatus().getCode() == expectedStatusCode;
                });
        SessionStatusResponse response = ksefClient.getSessionStatus(referenceNumber, accessToken);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(expectedInvoiceCount, response.getInvoiceCount());
        Assertions.assertEquals(expectedSuccessfulInvoiceCount, response.getSuccessfulInvoiceCount());
        Assertions.assertEquals(expectedFailedInvoicesCount, response.getFailedInvoiceCount());
        return response;
    }
}
