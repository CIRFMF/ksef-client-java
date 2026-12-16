package pl.akmf.ksef.sdk.utls;

import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationToken;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationTokenStatus;
import pl.akmf.ksef.sdk.client.model.auth.GenerateTokenResponse;

/**
 * Metody pomocnicze testów integracyjnych dotyczące tokenów KSeF.
 */
public final class TokenTestUtils {

    private TokenTestUtils() {
    }

    /**
     * Sprawdza, czy wygenerowany token KSeF ma status aktywny.
     */
    public static Boolean isActiveToken(KSeFClient ksefClient, GenerateTokenResponse token, String accessToken) throws ApiException {
        AuthenticationToken ksefToken = ksefClient.getKsefToken(token.getReferenceNumber(), accessToken);
        return ksefToken != null && ksefToken.getStatus() == AuthenticationTokenStatus.ACTIVE;
    }
}
