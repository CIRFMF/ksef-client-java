package pl.akmf.ksef.sdk.api.builders.internalid;

import pl.akmf.ksef.sdk.client.model.internalid.UpdateInternalIdRequest;

public class UpdateInternalIdRequestBuilder {
    private String name;

    public UpdateInternalIdRequestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public UpdateInternalIdRequest build() {
        UpdateInternalIdRequest request = new UpdateInternalIdRequest();
        request.setName(name);
        return request;
    }
}
