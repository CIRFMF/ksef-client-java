package pl.akmf.ksef.sdk.client.model.auth;

/** Model OpenAPI {@code TokenLimitsResponse}. */
public class KsefTokenLimitsResponse {

    /** Maksymalna liczba tokenów w kontekście. */
    private int limit;

    /** Liczba tokenów, które można jeszcze wygenerować. */
    private int remaining;


    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public int getRemaining() {
        return remaining;
    }

    public void setRemaining(int remaining) {
        this.remaining = remaining;
    }

}
