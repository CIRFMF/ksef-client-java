package pl.akmf.ksef.sdk.client.model.rev2;

import com.fasterxml.jackson.annotation.JsonValue;

/** Wartości słownikowe API KSeF rev2. */
public enum TokenStatusRev2Code {
    PENDING("Pending"),
    ACTIVE("Active"),
    REVOKING("Revoking"),
    REVOKED("Revoked"),
    FAILED("Failed"),
    NOT_YET_ACTIVE("NotYetActive"),
    AWAITING_APPROVAL("AwaitingApproval"),
    APPROVAL_EXPIRED("ApprovalExpired"),
    EXPIRED("Expired"),
    FUTURE_VALUE("FutureValue");

    private final String value;

    TokenStatusRev2Code(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
