package pl.akmf.ksef.sdk.client.model.certificate;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Typ identyfikatora kontekstu certyfikatu. */
public enum CertificateContextIdentifierType {

    NIP("Nip"), INTERNAL_ID("InternalId"), PEPPOL_ID("PeppolId");

    private final String value;

    CertificateContextIdentifierType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    @JsonCreator
    public static CertificateContextIdentifierType fromValue(String value) {
        for (CertificateContextIdentifierType b : CertificateContextIdentifierType.values()) {
            if (b.value.equals(value)) {
                return b;
            }
        }
        throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }
}
