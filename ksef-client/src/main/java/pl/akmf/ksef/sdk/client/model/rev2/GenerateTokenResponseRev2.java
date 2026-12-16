package pl.akmf.ksef.sdk.client.model.rev2;

/** Model OpenAPI {@code GenerateTokenResponseRev2}. */
public class GenerateTokenResponseRev2 {

    /** Numer referencyjny tokena KSeF. */
    private String referenceNumber;

    /** Token KSeF (maksymalnie 160 znaków, format określony w OpenAPI). */
    private String token;

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
