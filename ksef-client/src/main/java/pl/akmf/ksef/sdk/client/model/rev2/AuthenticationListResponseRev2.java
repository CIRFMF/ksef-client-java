package pl.akmf.ksef.sdk.client.model.rev2;

import java.util.List;

/** Model OpenAPI {@code AuthenticationListResponseRev2}. */
public class AuthenticationListResponseRev2 {

    /** Token służący do pobrania kolejnej strony wyników. Jeśli jest pusty, to nie ma kolejnych stron. */
    private String continuationToken;

    /** Lista sesji uwierzytelniania. */
    private List<AuthenticationListItemRev2> items;

    public String getContinuationToken() {
        return continuationToken;
    }

    public void setContinuationToken(String continuationToken) {
        this.continuationToken = continuationToken;
    }

    public List<AuthenticationListItemRev2> getItems() {
        return items;
    }

    public void setItems(List<AuthenticationListItemRev2> items) {
        this.items = items;
    }
}
