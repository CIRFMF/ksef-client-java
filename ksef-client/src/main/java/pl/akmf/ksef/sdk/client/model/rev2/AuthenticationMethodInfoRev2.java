package pl.akmf.ksef.sdk.client.model.rev2;

/** Model OpenAPI {@code AuthenticationMethodInfoRev2}. */
public class AuthenticationMethodInfoRev2 {

    /** Kategoria metody uwierzytelnienia. */
    private AuthenticationMethodCategoryRev2 category;

    /** Kod metody uwierzytelnienia. */
    private String code;

    /** Nazwa metody uwierzytelnienia do wyświetlenia użytkownikowi. */
    private String displayName;

    public AuthenticationMethodCategoryRev2 getCategory() {
        return category;
    }

    public void setCategory(AuthenticationMethodCategoryRev2 category) {
        this.category = category;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}
