package pl.akmf.ksef.sdk.client.model.rev2;

/** Model OpenAPI {@code TokenAuthorIdentifierTypeCodeRev2Identifier}. */
public class TokenAuthorIdentifierTypeCodeRev2Identifier {

    /** Informacje o typie identyfikatora. */
    private TokenAuthorIdentifierTypeCodeRev2IdentifierType type;

    /** Wartość identyfikatora. */
    private String value;

    public TokenAuthorIdentifierTypeCodeRev2IdentifierType getType() {
        return type;
    }

    public void setType(TokenAuthorIdentifierTypeCodeRev2IdentifierType type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
