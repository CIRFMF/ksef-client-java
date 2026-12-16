package pl.akmf.ksef.sdk.api.builders.tokens;

import pl.akmf.ksef.sdk.client.model.auth.TokenPermissionType;
import pl.akmf.ksef.sdk.client.model.rev2.GenerateTokenRequestRev2;

import java.time.OffsetDateTime;
import java.util.List;

/** Buduje żądanie wygenerowania tokena KSeF rev2. */
public class KsefTokenRequestRev2Builder {
    private List<TokenPermissionType> permissions;
    private String description;
    private OffsetDateTime validFrom;
    private OffsetDateTime validTo;

    public KsefTokenRequestRev2Builder withPermissions(List<TokenPermissionType> permissions) {
        this.permissions = permissions;
        return this;
    }

    public KsefTokenRequestRev2Builder withDescription(String description) {
        this.description = description;
        return this;
    }

    public KsefTokenRequestRev2Builder withValidFrom(OffsetDateTime validFrom) {
        this.validFrom = validFrom;
        return this;
    }

    public KsefTokenRequestRev2Builder withValidTo(OffsetDateTime validTo) {
        this.validTo = validTo;
        return this;
    }

    public GenerateTokenRequestRev2 build() {
        GenerateTokenRequestRev2 request = new GenerateTokenRequestRev2();
        request.setPermissions(permissions);
        request.setDescription(description);
        request.setValidFrom(validFrom);
        request.setValidTo(validTo);
        return request;
    }
}
