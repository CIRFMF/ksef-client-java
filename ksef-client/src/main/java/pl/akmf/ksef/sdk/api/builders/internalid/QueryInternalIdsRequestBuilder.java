package pl.akmf.ksef.sdk.api.builders.internalid;

import pl.akmf.ksef.sdk.client.model.internalid.QueryInternalIdsRequest;

public class QueryInternalIdsRequestBuilder {
    private String id;
    private String name;

    public QueryInternalIdsRequestBuilder withId(String id) {
        this.id = id;
        return this;
    }

    public QueryInternalIdsRequestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public QueryInternalIdsRequest build() {
        QueryInternalIdsRequest request = new QueryInternalIdsRequest();
        request.setId(id);
        request.setName(name);
        return request;
    }
}
