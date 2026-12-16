package pl.akmf.ksef.sdk.client.model.rev2;

/** Model OpenAPI {@code TokenContextIdentifierTypeCodeRev2Identifier}. */
public class TokenContextIdentifierTypeCodeRev2Identifier {

    /** Informacje o typie identyfikatora. */
    private TokenContextIdentifierTypeCodeRev2IdentifierType type;

    /** Wartość identyfikatora. */
    private String value;

    public TokenContextIdentifierTypeCodeRev2IdentifierType getType() {
        return type;
    }

    public void setType(TokenContextIdentifierTypeCodeRev2IdentifierType type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
