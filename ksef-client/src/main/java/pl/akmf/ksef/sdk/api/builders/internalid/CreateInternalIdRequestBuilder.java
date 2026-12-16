package pl.akmf.ksef.sdk.api.builders.internalid;

import pl.akmf.ksef.sdk.client.model.internalid.CreateInternalIdRequest;

public class CreateInternalIdRequestBuilder {
    private String id;
    private String name;

    public CreateInternalIdRequestBuilder withId(String id) {
        this.id = id;
        return this;
    }

    public CreateInternalIdRequestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CreateInternalIdRequest build() {
        CreateInternalIdRequest request = new CreateInternalIdRequest();
        request.setId(id);
        request.setName(name);
        return request;
    }
}
