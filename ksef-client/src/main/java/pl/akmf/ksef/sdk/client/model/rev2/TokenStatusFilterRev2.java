package pl.akmf.ksef.sdk.client.model.rev2;

import com.fasterxml.jackson.annotation.JsonValue;

/** Wartości słownikowe API KSeF rev2. */
public enum TokenStatusFilterRev2 {
    PENDING("Pending"),
    ACTIVE("Active"),
    REVOKING("Revoking"),
    REVOKED("Revoked"),
    FAILED("Failed"),
    NOT_YET_ACTIVE("NotYetActive"),
    AWAITING_APPROVAL("AwaitingApproval"),
    APPROVAL_EXPIRED("ApprovalExpired"),
    EXPIRED("Expired");

    private final String value;

    TokenStatusFilterRev2(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
