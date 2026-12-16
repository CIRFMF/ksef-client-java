package pl.akmf.ksef.sdk.client.model.rev2;

import java.util.List;

/** Model OpenAPI {@code TokenFailureRev2}. */
public class TokenFailureRev2 {

    /** Kod niepowodzenia. */
    private String code;

    /** Opis niepowodzenia przeznaczony do prezentacji użytkownikowi. */
    private String description;

    /** Dodatkowe szczegóły błędu. */
    private List<String> details;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getDetails() {
        return details;
    }

    public void setDetails(List<String> details) {
        this.details = details;
    }
}
