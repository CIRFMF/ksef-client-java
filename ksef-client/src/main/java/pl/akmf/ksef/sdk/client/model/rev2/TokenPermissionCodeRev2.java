package pl.akmf.ksef.sdk.client.model.rev2;

import com.fasterxml.jackson.annotation.JsonValue;

/** Wartości słownikowe API KSeF rev2. */
public enum TokenPermissionCodeRev2 {
    INVOICE_READ("InvoiceRead"),
    INVOICE_WRITE("InvoiceWrite"),
    CREDENTIALS_READ("CredentialsRead"),
    CREDENTIALS_MANAGE("CredentialsManage"),
    SUBUNIT_MANAGE("SubunitManage"),
    ENFORCEMENT_OPERATIONS("EnforcementOperations"),
    INTROSPECTION("Introspection"),
    COLLECTIVE_IDENTIFIER_MANAGE("CollectiveIdentifierManage"),
    FUTURE_VALUE("FutureValue");

    private final String value;

    TokenPermissionCodeRev2(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
