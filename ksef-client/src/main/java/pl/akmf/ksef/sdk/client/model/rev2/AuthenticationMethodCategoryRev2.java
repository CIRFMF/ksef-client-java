package pl.akmf.ksef.sdk.client.model.rev2;

/** Model OpenAPI {@code AuthenticationMethodCategoryRev2}. */
public class AuthenticationMethodCategoryRev2 {

    /** Kod wartości słownikowej. */
    private AuthenticationMethodCategoryRev2Code code;

    /** Oryginalny kod wartości słownikowej. */
    private String rawCode;

    /** Nazwa przeznaczona do prezentacji użytkownikowi. */
    private String displayName;

    public AuthenticationMethodCategoryRev2Code getCode() {
        return code;
    }

    public void setCode(AuthenticationMethodCategoryRev2Code code) {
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
