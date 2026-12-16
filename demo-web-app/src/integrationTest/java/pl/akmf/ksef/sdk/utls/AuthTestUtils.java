package pl.akmf.ksef.sdk.utls;

import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.auth.AuthStatus;

/**
 * Metody pomocnicze testów integracyjnych dotyczące uwierzytelnienia.
 */
public final class AuthTestUtils {

    private AuthTestUtils() {
    }

    /**
     * Sprawdza, czy proces uwierzytelnienia zakończył się sukcesem (status 200).
     */
    public static boolean isAuthProcessReady(KSeFClient ksefClient, String referenceNumber, String tempAuthToken) throws ApiException {
        AuthStatus checkAuthStatus = ksefClient.getAuthStatus(referenceNumber, tempAuthToken);
        return checkAuthStatus.getStatus().getCode() == 200;
    }
}
