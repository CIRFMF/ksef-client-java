package pl.akmf.ksef.sdk.client.model.rev2;

import java.util.List;

/** Model OpenAPI {@code QueryTokensResponseRev2}. */
public class QueryTokensResponseRev2 {

    /** Token służący do pobrania kolejnej strony wyników. Jeśli jest pusty, to nie ma kolejnych stron. */
    private String continuationToken;

    /** Lista tokenów uwierzytelniających. */
    private List<QueryTokensResponseItemRev2> tokens;

    public String getContinuationToken() {
        return continuationToken;
    }

    public void setContinuationToken(String continuationToken) {
        this.continuationToken = continuationToken;
    }

    public List<QueryTokensResponseItemRev2> getTokens() {
        return tokens;
    }

    public void setTokens(List<QueryTokensResponseItemRev2> tokens) {
        this.tokens = tokens;
    }
}
