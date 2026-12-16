package pl.akmf.ksef.sdk.client.model.internalid;

import java.util.List;

/** Model OpenAPI {@code QueryInternalIdsResponse}. */
public class QueryInternalIdsResponse {

    /** Lista identyfikatorów. */
    private List<InternalId> internalIds;

    /** Token kolejnej strony; pusty oznacza koniec. */
    private String continuationToken;


    public List<InternalId> getInternalIds() {
        return internalIds;
    }

    public void setInternalIds(List<InternalId> internalIds) {
        this.internalIds = internalIds;
    }

    public String getContinuationToken() {
        return continuationToken;
    }

    public void setContinuationToken(String continuationToken) {
        this.continuationToken = continuationToken;
    }

}
