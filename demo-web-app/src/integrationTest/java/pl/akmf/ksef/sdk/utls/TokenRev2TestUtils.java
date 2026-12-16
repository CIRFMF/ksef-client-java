package pl.akmf.ksef.sdk.utls;

import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.rev2.TokenStatusRev2Code;

/**
 * Metody pomocnicze dla tokenów rev2.
 */
public final class TokenRev2TestUtils {
    private TokenRev2TestUtils() {
    }

    public static boolean hasStatus(KSeFClient client, String referenceNumber,
                                    String accessToken, TokenStatusRev2Code expected) throws ApiException {
        return client.getKsefTokenRev2(referenceNumber, accessToken).getStatus().getCode() == expected;
    }
}
