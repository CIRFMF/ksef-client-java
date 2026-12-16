package pl.akmf.ksef.sdk.client.model.certificate;

/** Model OpenAPI {@code CertificateContextIdentifier}. */
public class CertificateContextIdentifier {

    /** Typ identyfikatora. */
    private CertificateContextIdentifierType type;

    /** Wartość identyfikatora. */
    private String value;


    public CertificateContextIdentifierType getType() {
        return type;
    }

    public void setType(CertificateContextIdentifierType type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

}
