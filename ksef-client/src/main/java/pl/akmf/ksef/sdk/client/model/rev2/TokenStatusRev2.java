package pl.akmf.ksef.sdk.client.model.rev2;

/** Model OpenAPI {@code TokenStatusRev2}. */
public class TokenStatusRev2 {

    /** Kod wartości słownikowej. */
    private TokenStatusRev2Code code;

    /** Oryginalny kod wartości słownikowej. */
    private String rawCode;

    /** Nazwa przeznaczona do prezentacji użytkownikowi. */
    private String displayName;

    public TokenStatusRev2Code getCode() {
        return code;
    }

    public void setCode(TokenStatusRev2Code code) {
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
