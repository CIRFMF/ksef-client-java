package pl.akmf.ksef.sdk.client.model.rev2;

import java.time.OffsetDateTime;
import pl.akmf.ksef.sdk.client.model.StatusInfo;

/** Model OpenAPI {@code AuthenticationListItemRev2}. */
public class AuthenticationListItemRev2 {

    /** Data rozpoczęcia operacji uwierzytelnienia. */
    private OffsetDateTime startDate;

    /** Użyta metoda uwierzytelnienia. */
    private AuthenticationMethodInfoRev2 authenticationMethodInfo;

    /** Informacje o aktualnym statusie. */
    private StatusInfo status;

    /** Czy został już wydany refresh token powiązany z danym uwierzytelnieniem. */
    private Boolean isTokenRedeemed;

    /** Data ostatniego odświeżenia tokena. */
    private OffsetDateTime lastTokenRefreshDate;

    /** Termin ważności refresh tokena (o ile nie zostanie wcześniej unieważniony). */
    private OffsetDateTime refreshTokenValidUntil;

    /** Numer referencyjny sesji uwierzytelnienia. */
    private String referenceNumber;

    /** Czy sesja jest powiązana z aktualnie używanym tokenem. */
    private Boolean isCurrent;

    public OffsetDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(OffsetDateTime startDate) {
        this.startDate = startDate;
    }

    public AuthenticationMethodInfoRev2 getAuthenticationMethodInfo() {
        return authenticationMethodInfo;
    }

    public void setAuthenticationMethodInfo(AuthenticationMethodInfoRev2 authenticationMethodInfo) {
        this.authenticationMethodInfo = authenticationMethodInfo;
    }

    public StatusInfo getStatus() {
        return status;
    }

    public void setStatus(StatusInfo status) {
        this.status = status;
    }

    public Boolean getIsTokenRedeemed() {
        return isTokenRedeemed;
    }

    public void setIsTokenRedeemed(Boolean isTokenRedeemed) {
        this.isTokenRedeemed = isTokenRedeemed;
    }

    public OffsetDateTime getLastTokenRefreshDate() {
        return lastTokenRefreshDate;
    }

    public void setLastTokenRefreshDate(OffsetDateTime lastTokenRefreshDate) {
        this.lastTokenRefreshDate = lastTokenRefreshDate;
    }

    public OffsetDateTime getRefreshTokenValidUntil() {
        return refreshTokenValidUntil;
    }

    public void setRefreshTokenValidUntil(OffsetDateTime refreshTokenValidUntil) {
        this.refreshTokenValidUntil = refreshTokenValidUntil;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public Boolean getIsCurrent() {
        return isCurrent;
    }

    public void setIsCurrent(Boolean isCurrent) {
        this.isCurrent = isCurrent;
    }
}
