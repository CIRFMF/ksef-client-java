package pl.akmf.ksef.sdk.utls;

import org.junit.jupiter.api.Assertions;
import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentStatusResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentsInfoResponse;

/**
 * Metody pomocnicze testów integracyjnych dotyczące wniosków o certyfikat KSeF.
 */
public final class CertificateTestUtils {

    private CertificateTestUtils() {
    }

    /**
     * Pobiera dane wymagane do złożenia wniosku o certyfikat KSeF.
     */
    public static CertificateEnrollmentsInfoResponse getEnrolmentInfo(KSeFClient ksefClient, String accessToken) throws ApiException {
        CertificateEnrollmentsInfoResponse response = ksefClient.getCertificateEnrollmentInfo(accessToken);

        Assertions.assertNotNull(response);
        Assertions.assertNotNull(response.getOrganizationIdentifier());

        return response;
    }

    /**
     * Sprawdza, czy wniosek o certyfikat został przetworzony (status 200).
     */
    public static Boolean isEnrolmentStatusReady(KSeFClient ksefClient, String referenceNumber, String accessToken) {
        try {
            CertificateEnrollmentStatusResponse response = ksefClient.getCertificateEnrollmentStatus(referenceNumber, accessToken);
            return response != null &&
                    response.getStatus().getCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Pobiera status wniosku o certyfikat i sprawdza, że odpowiedź ma status 200.
     */
    public static CertificateEnrollmentStatusResponse getEnrolmentStatus(KSeFClient ksefClient, String referenceNumber, String accessToken) throws ApiException {
        CertificateEnrollmentStatusResponse response = ksefClient.getCertificateEnrollmentStatus(referenceNumber, accessToken);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(200, response.getStatus().getCode());
        return response;
    }
}
