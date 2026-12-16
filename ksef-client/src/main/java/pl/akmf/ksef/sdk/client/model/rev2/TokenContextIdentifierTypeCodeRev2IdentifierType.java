package pl.akmf.ksef.sdk.client.model.rev2;

/** Model OpenAPI {@code TokenContextIdentifierTypeCodeRev2IdentifierType}. */
public class TokenContextIdentifierTypeCodeRev2IdentifierType {

    /** Kod typu identyfikatora. */
    private TokenContextIdentifierTypeCodeRev2 code;

    /** Rzeczywisty, stabilny kod typu identyfikatora. */
    private String rawCode;

    /** Nazwa typu identyfikatora przeznaczona do prezentacji użytkownikowi. */
    private String displayName;

    public TokenContextIdentifierTypeCodeRev2 getCode() {
        return code;
    }

    public void setCode(TokenContextIdentifierTypeCodeRev2 code) {
        this.code = code;
    }

    public String getRawCode() {
        return rawCode;
    }

    public void setRawCode(String rawCode) {
        this.rawCode = rawCode;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}
