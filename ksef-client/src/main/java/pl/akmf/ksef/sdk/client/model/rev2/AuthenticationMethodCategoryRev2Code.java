package pl.akmf.ksef.sdk.client.model.rev2;

import com.fasterxml.jackson.annotation.JsonValue;

/** Wartości słownikowe API KSeF rev2. */
public enum AuthenticationMethodCategoryRev2Code {
    XADES_SIGNATURE("XadesSignature"),
    NATIONAL_NODE("NationalNode"),
    TOKEN("Token"),
    FUTURE_VALUE("FutureValue");

    private final String value;

    AuthenticationMethodCategoryRev2Code(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
