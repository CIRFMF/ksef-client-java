package pl.akmf.ksef.sdk.client;

public final class Headers {

    private Headers() {

    }

    public static final String SERVICE_KEY = "ServiceKey";
    public static final String CONTINUATION_TOKEN = "x-continuation-token";
    public static final String AUTHORIZATION = "Authorization";
    public static final String CONTENT_TYPE = "Content-Type";
    public static final String ACCEPT = "Accept";
    public static final String OCTET_STREAM = "application/octet-stream";
    public static final String APPLICATION_JSON = "application/json";
    public static final String APPLICATION_PROBLEM_JSON = "application/problem+json";
    public static final String APPLICATION_XML =  "application/xml";
    public static final String BEARER = "Bearer ";
    public static final String X_KSEF_FEATURE = "X-KSeF-Feature";
    public static final String DEPRECATION = "Deprecation";
    public static final String SUNSET = "Sunset";
    public static final String X_MS_META_ACQUISITION_DATE = "x-ms-meta-acquisition-date";
    public static final String X_MS_META_PERMANENT_STORAGE_DATE = "x-ms-meta-permanent-storage-date";
    public static final String X_MS_META_HASH = "x-ms-meta-hash";
    // Włącza walidację numerów NIP oraz identyfikatorów wewnętrznych podmiotów wskazanych na fakturze - Funkcjonalność dostępna jedynie na środowisku testowym.
    public static final String SUBJECT_IDENTIFIER_VALIDATION = "subject-identifier-validation";
    public static final String ENFORCE_XADES_COMPLIANCE = "enforce-xades-compliance";
    public static final String RETRY_AFTER = "Retry-After";
    public static final String X_ERROR_FORMAT = "X-Error-Format";
    public static final String X_ERROR_FORMAT_PROBLEM_DETAILS = "problem-details";
}
