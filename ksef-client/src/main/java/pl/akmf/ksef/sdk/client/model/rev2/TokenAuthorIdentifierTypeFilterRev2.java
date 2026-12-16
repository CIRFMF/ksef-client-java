package pl.akmf.ksef.sdk.client.model.rev2;

import com.fasterxml.jackson.annotation.JsonValue;

/** Wartości słownikowe API KSeF rev2. */
public enum TokenAuthorIdentifierTypeFilterRev2 {
    NIP("Nip"),
    PESEL("Pesel"),
    FINGERPRINT("Fingerprint");

    private final String value;

    TokenAuthorIdentifierTypeFilterRev2(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
