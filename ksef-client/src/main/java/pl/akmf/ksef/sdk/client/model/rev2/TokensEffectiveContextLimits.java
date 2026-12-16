package pl.akmf.ksef.sdk.client.model.rev2;

/** Model OpenAPI {@code TokensEffectiveContextLimits}. */
public class TokensEffectiveContextLimits {

    /** Maksymalna liczba tokenów KSeF w kontekście, wliczanych do limitu. */
    private Integer maxTokens;

    public Integer getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(Integer maxTokens) {
        this.maxTokens = maxTokens;
    }
}
