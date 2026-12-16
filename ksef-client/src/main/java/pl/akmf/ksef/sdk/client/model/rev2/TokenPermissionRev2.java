package pl.akmf.ksef.sdk.client.model.rev2;

/** Model OpenAPI {@code TokenPermissionRev2}. */
public class TokenPermissionRev2 {

    /** Uprawnienie tokenu. */
    private TokenPermissionCodeRev2 code;

    /** Rzeczywisty, stabilny kod uprawnienia. */
    private String rawCode;

    /** Nazwa uprawnienia przeznaczona do prezentacji użytkownikowi. */
    private String displayName;

    public TokenPermissionCodeRev2 getCode() {
        return code;
    }

    public void setCode(TokenPermissionCodeRev2 code) {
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
