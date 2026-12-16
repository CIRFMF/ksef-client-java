package pl.akmf.ksef.sdk.client.model.rev2;

import java.time.OffsetDateTime;
import java.util.List;

/** Model OpenAPI {@code QueryTokensResponseItemRev2}. */
public class QueryTokensResponseItemRev2 {

    /** Numer referencyjny tokena KSeF. */
    private String referenceNumber;

    /** Identyfikator osoby która wygenerowała token. */
    private TokenAuthorIdentifierTypeCodeRev2Identifier authorIdentifier;

    /** Identyfikator kontekstu, w którym został wygenerowany token i do którego daje dostęp. */
    private TokenContextIdentifierTypeCodeRev2Identifier contextIdentifier;

    /** Opis tokena. */
    private String description;

    /** Uprawnienia przypisane tokenowi. */
    private List<TokenPermissionRev2> requestedPermissions;

    /** Data i czas utworzenia tokena. */
    private OffsetDateTime dateCreated;

    /** Data ostatniego użycia tokena. */
    private OffsetDateTime lastUseDate;

    /** Data rozpoczęcia okresu ważności tokena. */
    private OffsetDateTime validFrom;

    /** Data wygaśnięcia tokena. */
    private OffsetDateTime validTo;

    /** Status tokena. */
    private TokenStatusRev2 status;

    /** Informacje o przyczynie niepowodzenia aktywacji tokenu. */
    private TokenFailureRev2 failure;

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public TokenAuthorIdentifierTypeCodeRev2Identifier getAuthorIdentifier() {
        return authorIdentifier;
    }

    public void setAuthorIdentifier(TokenAuthorIdentifierTypeCodeRev2Identifier authorIdentifier) {
        this.authorIdentifier = authorIdentifier;
    }

    public TokenContextIdentifierTypeCodeRev2Identifier getContextIdentifier() {
        return contextIdentifier;
    }

    public void setContextIdentifier(TokenContextIdentifierTypeCodeRev2Identifier contextIdentifier) {
        this.contextIdentifier = contextIdentifier;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<TokenPermissionRev2> getRequestedPermissions() {
        return requestedPermissions;
    }

    public void setRequestedPermissions(List<TokenPermissionRev2> requestedPermissions) {
        this.requestedPermissions = requestedPermissions;
    }

    public OffsetDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(OffsetDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }

    public OffsetDateTime getLastUseDate() {
        return lastUseDate;
    }

    public void setLastUseDate(OffsetDateTime lastUseDate) {
        this.lastUseDate = lastUseDate;
    }

    public OffsetDateTime getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(OffsetDateTime validFrom) {
        this.validFrom = validFrom;
    }

    public OffsetDateTime getValidTo() {
        return validTo;
    }

    public void setValidTo(OffsetDateTime validTo) {
        this.validTo = validTo;
    }

    public TokenStatusRev2 getStatus() {
        return status;
    }

    public void setStatus(TokenStatusRev2 status) {
        this.status = status;
    }

    public TokenFailureRev2 getFailure() {
        return failure;
    }

    public void setFailure(TokenFailureRev2 failure) {
        this.failure = failure;
    }
}
