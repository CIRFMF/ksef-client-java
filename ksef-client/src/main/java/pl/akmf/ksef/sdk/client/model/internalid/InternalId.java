package pl.akmf.ksef.sdk.client.model.internalid;

import java.time.OffsetDateTime;

/** Model OpenAPI {@code InternalId}. */
public class InternalId {

    /** Identyfikator wewnętrzny. */
    private String id;

    /** Nazwa jednostki. */
    private String name;

    /** Data utworzenia. */
    private OffsetDateTime dateCreated;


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

    public OffsetDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(OffsetDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }

}
