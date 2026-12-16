package pl.akmf.ksef.sdk.client.model.rev2;

import java.time.OffsetDateTime;
import java.util.List;
import pl.akmf.ksef.sdk.client.model.auth.TokenPermissionType;

/** Model OpenAPI {@code GenerateTokenRequestRev2}. */
public class GenerateTokenRequestRev2 {

    /** Uprawnienia przypisane tokenowi. */
    private List<TokenPermissionType> permissions;

    /** Opis tokena. */
    private String description;

    /** Data rozpoczęcia okresu ważności tokena. Może przypadać najpóźniej 60 dni po zainicjowaniu generowania tokena. Jeśli nie zostanie podana, przyjmuje wartość odpowiadającą momentowi inicjacji. */
    private OffsetDateTime validFrom;

    /** Data wygaśnięcia tokena. Może przypadać najpóźniej 365 dni po `validFrom`. Jeśli nie zostanie podana, okres ważności wynosi 90 dni od `validFrom`. */
    private OffsetDateTime validTo;

    public List<TokenPermissionType> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<TokenPermissionType> permissions) {
        this.permissions = permissions;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
}
