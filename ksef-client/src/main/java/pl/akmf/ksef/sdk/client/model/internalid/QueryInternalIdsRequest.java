package pl.akmf.ksef.sdk.client.model.internalid;

/** Model OpenAPI {@code QueryInternalIdsRequest}. */
public class QueryInternalIdsRequest {

    /** Identyfikator wewnętrzny. */
    private String id;

    /** Nazwa jednostki. */
    private String name;


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
