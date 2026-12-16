package pl.akmf.ksef.sdk.client.model.rev2;

import com.fasterxml.jackson.annotation.JsonValue;

/** Wartości słownikowe API KSeF rev2. */
public enum TokenContextIdentifierTypeCodeRev2 {
    NIP("Nip"),
    INTERNAL_ID("InternalId"),
    NIP_VAT_UE("NipVatUe"),
    PEPPOL_ID("PeppolId"),
    FUTURE_VALUE("FutureValue");

    private final String value;

    TokenContextIdentifierTypeCodeRev2(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
