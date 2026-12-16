package pl.akmf.ksef.sdk.client.interfaces;

import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.rev2.GenerateTokenRequestRev2;
import pl.akmf.ksef.sdk.client.model.rev2.GenerateTokenResponseRev2;
import pl.akmf.ksef.sdk.client.model.rev2.QueryTokensResponseRev2;
import pl.akmf.ksef.sdk.client.model.rev2.TokenStatusResponseRev2;
import pl.akmf.ksef.sdk.client.model.rev2.TokenStatusFilterRev2;
import pl.akmf.ksef.sdk.client.model.rev2.TokenAuthorIdentifierTypeFilterRev2;
import pl.akmf.ksef.sdk.client.model.rev2.AuthenticationOperationStatusResponseRev2;
import pl.akmf.ksef.sdk.client.model.rev2.AuthenticationListResponseRev2;
import pl.akmf.ksef.sdk.client.model.UpoVersion;
import pl.akmf.ksef.sdk.client.model.auth.AuthKsefTokenRequest;
import pl.akmf.ksef.sdk.client.model.auth.AuthOperationStatusResponse;
import pl.akmf.ksef.sdk.client.model.auth.AuthStatus;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationChallengeResponse;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationToken;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationTokenRefreshResponse;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationTokenStatus;
import pl.akmf.ksef.sdk.client.model.auth.AuthorTokenIdentifier;
import pl.akmf.ksef.sdk.client.model.auth.GenerateTokenResponse;
import pl.akmf.ksef.sdk.client.model.auth.KsefTokenRequest;
import pl.akmf.ksef.sdk.client.model.auth.QueryTokensResponse;
import pl.akmf.ksef.sdk.client.model.auth.SignatureResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateContextIdentifierType;
import pl.akmf.ksef.sdk.client.model.auth.KsefTokenLimitsResponse;
import pl.akmf.ksef.sdk.client.model.internalid.CreateInternalIdRequest;
import pl.akmf.ksef.sdk.client.model.internalid.UpdateInternalIdRequest;
import pl.akmf.ksef.sdk.client.model.internalid.QueryInternalIdsRequest;
import pl.akmf.ksef.sdk.client.model.internalid.QueryInternalIdsResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentStatusResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentsInfoResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateLimitsResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateListRequest;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateListResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateMetadataListResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateRevokeRequest;
import pl.akmf.ksef.sdk.client.model.certificate.QueryCertificatesRequest;
import pl.akmf.ksef.sdk.client.model.certificate.SendCertificateEnrollmentRequest;
import pl.akmf.ksef.sdk.client.model.certificate.publickey.PublicKeyCertificate;
import pl.akmf.ksef.sdk.client.model.collectiveidentifiers.CollectiveIdentifierInvoicesQueryRequest;
import pl.akmf.ksef.sdk.client.model.collectiveidentifiers.CollectiveIdentifierInvoicesQueryResponse;
import pl.akmf.ksef.sdk.client.model.collectiveidentifiers.CollectiveIdentifiersByKsefNumberQueryResponse;
import pl.akmf.ksef.sdk.client.model.collectiveidentifiers.CollectiveIdentifiersQueryRequest;
import pl.akmf.ksef.sdk.client.model.collectiveidentifiers.CollectiveIdentifiersQueryResponse;
import pl.akmf.ksef.sdk.client.model.collectiveidentifiers.GenerateCollectiveIdentifierRequest;
import pl.akmf.ksef.sdk.client.model.collectiveidentifiers.GenerateCollectiveIdentifierResponse;
import pl.akmf.ksef.sdk.client.model.invoice.InitAsyncInvoicesQueryResponse;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceExportRequest;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceExportStatus;
import pl.akmf.ksef.sdk.client.model.invoice.InvoicePackagePart;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQueryFilters;
import pl.akmf.ksef.sdk.client.model.invoice.QueryInvoiceMetadataResponse;
import pl.akmf.ksef.sdk.client.model.limit.ChangeContextLimitRequest;
import pl.akmf.ksef.sdk.client.model.limit.ChangeSubjectCertificateLimitRequest;
import pl.akmf.ksef.sdk.client.model.limit.GetContextLimitResponse;
import pl.akmf.ksef.sdk.client.model.limit.GetRateLimitResponse;
import pl.akmf.ksef.sdk.client.model.limit.GetSubjectLimitResponse;
import pl.akmf.ksef.sdk.client.model.limit.SetRateLimitsRequest;
import pl.akmf.ksef.sdk.client.model.permission.OperationResponse;
import pl.akmf.ksef.sdk.client.model.permission.PermissionAttachmentStatusResponse;
import pl.akmf.ksef.sdk.client.model.permission.PermissionStatusInfo;
import pl.akmf.ksef.sdk.client.model.permission.entity.GrantEntityPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.euentity.EuEntityPermissionsGrantRequest;
import pl.akmf.ksef.sdk.client.model.permission.euentity.GrantEUEntityRepresentativePermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.indirect.GrantIndirectEntityPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.person.GrantPersonPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.proxy.GrantAuthorizationPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.EntityAuthorizationPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.EntityPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.EuEntityPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.PersonPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryEntityAuthorizationPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryEntityPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryEntityRolesResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryEuEntityPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryPersonPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryPersonalGrantRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryPersonalGrantResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.QuerySubunitPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.SubordinateEntityRolesQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.SubordinateEntityRolesQueryResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.SubunitPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.subunit.SubunitPermissionsGrantRequest;
import pl.akmf.ksef.sdk.client.model.session.AuthenticationListResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionInvoiceStatusResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionInvoicesResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionStatusResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.session.SessionsQueryResponse;
import pl.akmf.ksef.sdk.client.model.session.batch.BatchPartSendingInfo;
import pl.akmf.ksef.sdk.client.model.session.batch.BatchPartStreamSendingInfo;
import pl.akmf.ksef.sdk.client.model.session.batch.OpenBatchSessionRequest;
import pl.akmf.ksef.sdk.client.model.session.batch.OpenBatchSessionResponse;
import pl.akmf.ksef.sdk.client.model.session.batch.PackagePartSignatureInitResponseType;
import pl.akmf.ksef.sdk.client.model.session.online.OpenOnlineSessionRequest;
import pl.akmf.ksef.sdk.client.model.session.online.OpenOnlineSessionResponse;
import pl.akmf.ksef.sdk.client.model.session.online.SendInvoiceOnlineSessionRequest;
import pl.akmf.ksef.sdk.client.model.session.online.SendInvoiceResponse;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataAttachmentRemoveRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataAttachmentRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataContextIdentifier;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataPermissionRemoveRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataPermissionRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataPersonCreateRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataPersonRemoveRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataSubjectCreateRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataSubjectRemoveRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataUpdateCertificateRequest;
import pl.akmf.ksef.sdk.client.model.util.SortOrder;
import pl.akmf.ksef.sdk.client.peppol.PeppolProvidersListResponse;
import pl.akmf.ksef.sdk.system.headerobservation.ResponseHeaderCaptureHandler;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public interface KSeFClient {

    /**
     * Pobranie kopii domyślnych nagłówków
     *
     * @return {@code Map<String, String>}
     */
    Map<String, String> getDefaultHeaders();

    /**
     * Usunięcie domyślnego nagłówka po kluczu
     *
     * @param key Nazwa (klucz) domyślnego nagłówka do usunięcia.
     */
    void removeDefaultHeader(String key);

    /**
     * Dodanie domyślnego nagłówka
     *
     * @param key   Nazwa (klucz) domyślnego nagłówka.
     * @param value Wartość domyślnego nagłówka.
     */
    void addDefaultHeader(String key, String value);

    /**
     * Pobranie instancji handlera nagłówków,
     * jeśli nie był wcześniej utworzony np bo w property jest wyłączony to mimo tego
     * możemy w runtime go utworzyć wywołując tą metodę, pozostaje zasubskrybować się na nagłówek
     */
    ResponseHeaderCaptureHandler getResponseHeaderCaptureHandler();

    /**
     * Otwarcie sesji wsadowej
     * <p>
     * Otwiera sesję do wysyłki wsadowej faktur. Należy przekazać schemat wysyłanych faktur, informacje o paczce faktur oraz informacje o kluczu używanym do szyfrowania.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/sesja-wsadowa.md">Przygotowanie paczki faktur</a> [Klucz publiczny Ministerstwa Finansów](/docs/v2/index.html#tag/Certyfikaty-klucza-publicznego)
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * {@code X-KSeF-Feature: subject-identifier-validation} - Włącza walidację numerów NIP oraz identyfikatorów wewnętrznych podmiotów wskazanych na fakturze.
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: POST /sessions/batch
     *
     * @param openBatchSessionRequest - OpenBatchSessionRequest - schemat wysyłanych faktur, informacje o paczce faktur oraz informacje o kluczu używanym do szyfrowania.
     * @param upoVersion              - Opcjonalna wersja formatu UPO. Dostępne wartości: "upo-v4-3". Generuje nagłówek X-KSeF-Feature z odpowiednią wartością. Domyślnie: v4-2 (v4-3 od 05.01.2026).
     * @param accessToken             Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OpenBatchSessionResponse
     */
    @Deprecated
    OpenBatchSessionResponse openBatchSession(OpenBatchSessionRequest openBatchSessionRequest, UpoVersion upoVersion, String accessToken) throws ApiException;

    /**
     * Otwarcie sesji wsadowej
     * <p>
     * Otwiera sesję do wysyłki wsadowej faktur. Należy przekazać schemat wysyłanych faktur, informacje o paczce faktur oraz informacje o kluczu używanym do szyfrowania.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/sesja-wsadowa.md">Przygotowanie paczki faktur</a> [Klucz publiczny Ministerstwa Finansów](/docs/v2/index.html#tag/Certyfikaty-klucza-publicznego)
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * {@code X-KSeF-Feature: subject-identifier-validation} - Włącza walidację numerów NIP oraz identyfikatorów wewnętrznych podmiotów wskazanych na fakturze.
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: POST /sessions/batch
     *
     * @param openBatchSessionRequest - OpenBatchSessionRequest - schemat wysyłanych faktur, informacje o paczce faktur oraz informacje o kluczu używanym do szyfrowania.
     * @param accessToken             Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OpenBatchSessionResponse
     */
    OpenBatchSessionResponse openBatchSession(OpenBatchSessionRequest openBatchSessionRequest, String accessToken) throws ApiException;

    /**
     * Otwarcie sesji wsadowej
     * <p>
     * Otwiera sesję do wysyłki wsadowej faktur. Należy przekazać schemat wysyłanych faktur, informacje o paczce faktur oraz informacje o kluczu używanym do szyfrowania.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/sesja-wsadowa.md">Przygotowanie paczki faktur</a> [Klucz publiczny Ministerstwa Finansów](/docs/v2/index.html#tag/Certyfikaty-klucza-publicznego)
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * {@code X-KSeF-Feature: subject-identifier-validation} - Włącza walidację numerów NIP oraz identyfikatorów wewnętrznych podmiotów wskazanych na fakturze.
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: POST /sessions/batch
     *
     * @param openBatchSessionRequest - OpenBatchSessionRequest - schemat wysyłanych faktur, informacje o paczce faktur oraz informacje o kluczu używanym do szyfrowania.
     * @param accessToken             Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @param feature                 - Opcjonalna wartość nagłówka X-KSeF-Feature.
     * @return OpenBatchSessionResponse
     */
    OpenBatchSessionResponse openBatchSession(OpenBatchSessionRequest openBatchSessionRequest, String accessToken, String feature) throws ApiException;

    /**
     * Zamknięcie sesji wsadowej
     * <p>
     * Zamyka sesję wsadową, rozpoczyna procesowanie paczki faktur i generowanie UPO dla prawidłowych faktur oraz zbiorczego UPO dla sesji.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: POST /sessions/batch/{referenceNumber}/close
     *
     * @param referenceNumber Numer referencyjny sesji (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void closeBatchSession(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Wysyłanie faktur w częściach
     * Inicjalizacja wysyłki wsadowej paczki faktur.
     *
     * @param openBatchSessionResponse Odpowiedź zwrócona przy otwarciu sesji wsadowej (zawiera m.in. numer referencyjny sesji).
     * @param parts                    Kolekcja informacji o częściach paczki do wysłania.
     */
    void sendBatchParts(OpenBatchSessionResponse openBatchSessionResponse, List<BatchPartSendingInfo> parts) throws ApiException;

    /**
     * Wysyłanie faktur w częściach
     * Inicjalizacja wysyłki wsadowej paczki faktur.
     *
     * @param openBatchSessionResponse Odpowiedź zwrócona przy otwarciu sesji wsadowej (zawiera m.in. numer referencyjny sesji).
     * @param parts                    Kolekcja informacji (strumieniowych) o częściach paczki do wysłania.
     */
    void sendBatchPartsWithStream(OpenBatchSessionResponse openBatchSessionResponse, List<BatchPartStreamSendingInfo> parts) throws ApiException;

    /**
     * Otwarcie sesji interaktywnej
     * <p>
     * Otwiera sesję do wysyłki pojedynczych faktur. Należy przekazać schemat wysyłanych faktur oraz informacje o kluczu używanym do szyfrowania.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/sesja-interaktywna.md#1-otwarcie-sesji">Otwarcie sesji interaktywnej</a> [Klucz publiczny Ministerstwa Finansów](/docs/v2/index.html#tag/Certyfikaty-klucza-publicznego)
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * {@code X-KSeF-Feature: subject-identifier-validation} - Włącza walidację numerów NIP oraz identyfikatorów wewnętrznych podmiotów wskazanych na fakturze.
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code PefInvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: POST /sessions/online
     *
     * @param openOnlineSessionRequest Treść żądania — patrz opis pól klasy {@link OpenOnlineSessionRequest}.
     * @param upoVersion               - Opcjonalna wersja formatu UPO. Dostępne wartości: "upo-v4-3". Generuje nagłówek X-KSeF-Feature z odpowiednią wartością. Domyślnie: v4-2 (v4-3 od 05.01.2026).
     * @param accessToken              Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OpenOnlineSessionResponse
     */
    @Deprecated
    OpenOnlineSessionResponse openOnlineSession(OpenOnlineSessionRequest openOnlineSessionRequest, UpoVersion upoVersion, String accessToken) throws ApiException;

    /**
     * Otwarcie sesji interaktywnej
     * <p>
     * Otwiera sesję do wysyłki pojedynczych faktur. Należy przekazać schemat wysyłanych faktur oraz informacje o kluczu używanym do szyfrowania.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/sesja-interaktywna.md#1-otwarcie-sesji">Otwarcie sesji interaktywnej</a> [Klucz publiczny Ministerstwa Finansów](/docs/v2/index.html#tag/Certyfikaty-klucza-publicznego)
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * {@code X-KSeF-Feature: subject-identifier-validation} - Włącza walidację numerów NIP oraz identyfikatorów wewnętrznych podmiotów wskazanych na fakturze.
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code PefInvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: POST /sessions/online
     *
     * @param openOnlineSessionRequest Treść żądania — patrz opis pól klasy {@link OpenOnlineSessionRequest}.
     * @param accessToken              Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @param feature                  - Opcjonalna wartość nagłówka X-KSeF-Feature.
     * @return OpenOnlineSessionResponse
     */
    OpenOnlineSessionResponse openOnlineSession(OpenOnlineSessionRequest openOnlineSessionRequest, String accessToken, String feature) throws ApiException;

    /**
     * Otwarcie sesji interaktywnej
     * <p>
     * Otwiera sesję do wysyłki pojedynczych faktur. Należy przekazać schemat wysyłanych faktur oraz informacje o kluczu używanym do szyfrowania.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/sesja-interaktywna.md#1-otwarcie-sesji">Otwarcie sesji interaktywnej</a> [Klucz publiczny Ministerstwa Finansów](/docs/v2/index.html#tag/Certyfikaty-klucza-publicznego)
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * {@code X-KSeF-Feature: subject-identifier-validation} - Włącza walidację numerów NIP oraz identyfikatorów wewnętrznych podmiotów wskazanych na fakturze.
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code PefInvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: POST /sessions/online
     *
     * @param openOnlineSessionRequest Treść żądania — patrz opis pól klasy {@link OpenOnlineSessionRequest}.
     * @param accessToken              Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OpenOnlineSessionResponse
     */
    OpenOnlineSessionResponse openOnlineSession(OpenOnlineSessionRequest openOnlineSessionRequest, String accessToken) throws ApiException;

    /**
     * Zamknięcie sesji interaktywnej
     * <p>
     * Zamyka sesję interaktywną i rozpoczyna generowanie zbiorczego UPO dla sesji.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code PefInvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: POST /sessions/online/{referenceNumber}/close
     *
     * @param referenceNumber Numer referencyjny sesji (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void closeOnlineSession(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Wysłanie faktury
     * <p>
     * Przyjmuje zaszyfrowaną fakturę oraz jej metadane i rozpoczyna jej przetwarzanie.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/sesja-interaktywna.md#2-wys%C5%82anie-faktury">Wysłanie faktury</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code PefInvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: POST /sessions/online/{referenceNumber}/invoices
     *
     * @param referenceNumber                 Numer referencyjny sesji (required)
     * @param sendInvoiceOnlineSessionRequest Dane faktury
     * @param accessToken                     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return SendInvoiceResponse
     */
    SendInvoiceResponse onlineSessionSendInvoice(String referenceNumber, SendInvoiceOnlineSessionRequest sendInvoiceOnlineSessionRequest, String accessToken) throws ApiException;

    /**
     * Pobranie danych o limitach certyfikatów
     * <p>
     * Zwraca informacje o limitach certyfikatów oraz informacje czy użytkownik może zawnioskować o certyfikat KSeF.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: GET /certificates/limits
     *
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return CertificateLimitsResponse
     */
    CertificateLimitsResponse getCertificateLimits(String accessToken) throws ApiException;

    /**
     * Pobranie danych do wniosku certyfikacyjnego
     * <p>
     * Zwraca dane wymagane do przygotowania wniosku certyfikacyjnego PKCS#10.
     * <p>
     * Dane te są zwracane na podstawie certyfikatu użytego w procesie uwierzytelnienia i identyfikują podmiot, który składa wniosek o certyfikat.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/certyfikaty-KSeF.md#2-pobranie-danych-do-wniosku-certyfikacyjnego">Pobranie danych do wniosku certyfikacyjnego</a> <a href="https://github.com/CIRFMF/ksef-api/blob/main/certyfikaty-KSeF.md#3-przygotowanie-csr-certificate-signing-request">Przygotowanie wniosku</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: GET /certificates/enrollments/data
     *
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return CertificateEnrollmentsInfoResponse
     */
    CertificateEnrollmentsInfoResponse getCertificateEnrollmentInfo(String accessToken) throws ApiException;

    /**
     * Wysyłka wniosku certyfikacyjnego
     * <p>
     * Przyjmuje wniosek certyfikacyjny i rozpoczyna jego przetwarzanie.
     * <p>
     * Dozwolone typy kluczy prywatnych: RSA (OID: 1.2.840.113549.1.1.1), długość klucza równa 2048 bitów, EC (klucze oparte na krzywych eliptycznych, OID: 1.2.840.10045.2.1), krzywa NIST P-256 (secp256r1)
     * <p>
     * Zalecane jest stosowanie kluczy EC.
     * <p>
     * Dozwolone algorytmy podpisu: RSA PKCS#1 v1.5, RSA PSS, ECDSA (format podpisu zgodny z RFC 3279)
     * <p>
     * Dozwolone funkcje skrótu użyte do podpisu CSR: SHA1, SHA256, SHA384, SHA512
     * <p>
     * Opcjonalny atrybut OU (2.5.4.11) w CSR ogranicza certyfikat do kontekstu Nip, InternalId lub PeppolId.
     * Błędy ograniczenia kontekstu: 25013, 25014, 25015, 25016.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/certyfikaty-KSeF.md#4-wys%C5%82anie-wniosku-certyfikacyjnego">Wysłanie wniosku certyfikacyjnego</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /certificates/enrollments
     *
     * @param enrollCertificateRequest Treść żądania — patrz opis pól klasy {@link SendCertificateEnrollmentRequest}.
     * @param accessToken              Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return CertificateEnrollmentResponse
     */
    CertificateEnrollmentResponse sendCertificateEnrollment(SendCertificateEnrollmentRequest enrollCertificateRequest, String accessToken) throws ApiException;

    /**
     * Pobranie statusu przetwarzania wniosku certyfikacyjnego
     * <p>
     * Status wniosku jest dostępny przez 30 dni.
     * <p>
     * Zwraca informacje o statusie wniosku certyfikacyjnego.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: GET /certificates/enrollments/{referenceNumber}
     *
     * @param referenceNumber Numer referencyjny wniosku certyfikacyjnego (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return CertificateEnrollmentStatusResponse
     */
    CertificateEnrollmentStatusResponse getCertificateEnrollmentStatus(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie certyfikatu lub listy certyfikatów
     * <p>
     * Zwraca certyfikaty o podanych numerach seryjnych w formacie DER zakodowanym w Base64.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /certificates/retrieve
     *
     * @param certificateListRequest Treść żądania — patrz opis pól klasy {@link CertificateListRequest}.
     * @param accessToken            Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return CertificateListResponse
     */
    CertificateListResponse getCertificateList(CertificateListRequest certificateListRequest, String accessToken) throws ApiException;

    /**
     * Unieważnienie certyfikatu
     * <p>
     * Unieważnia certyfikat o podanym numerze seryjnym. Operacja nie jest dostępna dla podmiotu uwierzytelnionego tokenem KSeF.
     * <p>
     * Podmiot może unieważnić wyłącznie certyfikat wygenerowany na jego identyfikator uwierzytelnienia lub na identyfikator powiązany w ramach powiązania NIP–PESEL.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /certificates/{certificateSerialNumber}/revoke
     *
     * @param certificateRevokeRequest Treść żądania — patrz opis pól klasy {@link CertificateRevokeRequest}.
     * @param certificateSerialNumber  Numer seryjny certyfikatu (required)
     * @param accessToken              Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void revokeCertificate(CertificateRevokeRequest certificateRevokeRequest, String certificateSerialNumber, String accessToken) throws ApiException;

    /**
     * Pobranie listy metadanych certyfikatów
     * <p>
     * Zwraca listę certyfikatów spełniających podane kryteria wyszukiwania. W przypadku braku podania kryteriów wyszukiwania zwrócona zostanie nieprzefiltrowana lista.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * requestDate (Desc)
     * <p>
     * Endpoint: POST /certificates/query
     *
     * @param queryCertificatesRequest Kryteria filtrowania
     * @param pageSize                 Rozmiar strony wyników
     * @param pageOffset               Numner strony wyników
     * @param accessToken              Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return CertificateMetadataListResponse
     */
    CertificateMetadataListResponse getCertificateMetadataList(QueryCertificatesRequest queryCertificatesRequest, int pageSize, int pageOffset, String accessToken) throws ApiException;

    /**
     * Inicjalizacja uwierzytelnienia
     * <p>
     * Generuje unikalny challenge wymagany w kolejnym kroku operacji uwierzytelnienia.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /auth/challenge
     *
     * @return AuthenticationChallengeResponse
     */
    AuthenticationChallengeResponse getAuthChallenge() throws ApiException;

    /**
     * Rozpoczyna operację uwierzytelniania za pomocą dokumentu XML podpisanego podpisem elektroniczny XAdES.
     * Rozpoczyna proces uwierzytelnienia na podstawie podpisanego XML-a.
     *
     * @param signedXml              - Podpisany XML z żądaniem uwierzytelnienia.
     * @param verifyCertificateChain - Flaga określająca, czy sprawdzić łańcuch certyfikatów. (Domyślnie false)
     * @return SignatureResponse
     */
    SignatureResponse submitAuthTokenRequest(String signedXml, boolean verifyCertificateChain) throws ApiException;

    /**
     * Uwierzytelnienie z wykorzystaniem podpisu XAdES
     * <p>
     * Rozpoczyna operację uwierzytelniania za pomocą dokumentu XML podpisanego podpisem elektronicznym XAdES.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uwierzytelnianie.md#1-przygotowanie-dokumentu-xml-authtokenrequest">Przygotowanie dokumentu XML</a> <a href="https://github.com/CIRFMF/ksef-api/blob/main/uwierzytelnianie.md#2-podpisanie-dokumentu-xades">Podpis dokumentu XML</a> Obsługiwane schematy: <a href="https://github.com/CIRFMF/ksef-api/blob/main/auth/schemy/schemat_auth_v2-0.xsd">auth v2.0</a> <a href="https://github.com/CIRFMF/ksef-api/blob/main/auth/schemy/schemat_auth_v2-1.xsd">auth v2.1</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /auth/xades-signature
     *
     * @param signedXml              - Podpisany XML z żądaniem uwierzytelnienia.
     * @param verifyCertificateChain - Flaga określająca, czy sprawdzić łańcuch certyfikatów. (Domyślnie false)
     * @param enforceXadesCompliance - Flaga umożliwiająca wcześniejsze włączenie nowych wymagań walidacji XAdES na środowiskach DEMO i PRD poprzez nagłówek `X-KSeF-Feature: enforce-xades-compliance`.
     * @return SignatureResponse
     */
    SignatureResponse submitAuthTokenRequest(String signedXml, boolean verifyCertificateChain, boolean enforceXadesCompliance) throws ApiException;

    /**
     * Uwierzytelnienie z wykorzystaniem tokena KSeF
     * <p>
     * Rozpoczyna operację uwierzytelniania z wykorzystaniem wcześniej wygenerowanego tokena KSeF.
     * <p>
     * Token KSeF wraz z timestampem ze wcześniej wygenerowanego challenge'a (w formacie ``{@code token|timestamp}``) powinien zostać zaszyfrowany dedykowanym do tego celu kluczem publicznym. Timestamp powinien zostać przekazany jako <b>liczba milisekund od 1 stycznia 1970 roku (Unix timestamp)</b>. Algorytm szyfrowania: <b>RSA-OAEP (z użyciem SHA-256 jako funkcji skrótu)</b>.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /auth/ksef-token
     *
     * @param body Treść żądania — patrz opis pól klasy {@link AuthKsefTokenRequest}. (required)
     * @return SignatureResponse
     */
    SignatureResponse authenticateByKSeFToken(AuthKsefTokenRequest body) throws ApiException;

    /**
     * Pobranie statusu uwierzytelniania
     * <p>
     * Sprawdza bieżący status operacji uwierzytelniania dla podanego tokena.
     * <p>
     * Sposób uwierzytelnienia: {@code AuthenticationToken} otrzymany przy rozpoczęciu operacji uwierzytelniania. Operacja jest dostępna przez 7 dni.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: GET /auth/{referenceNumber}
     *
     * @param referenceNumber     numer referencyjny związany z procesem uwierzytelnienia
     * @param authenticationToken Token służący do uwierzytelnienia, zwrócony w trakcie inicjalizacji operacji uwierzytelniania, przekazywany w nagłówku Authorization jako Bearer.
     * @return AuthStatus
     * @deprecated Użyj {@link #getAuthStatusRev2}. Koniec wsparcia: 2027-06-15.
     */
    @Deprecated(since = "2.10.0")
    AuthStatus getAuthStatus(String referenceNumber, String authenticationToken) throws ApiException;

    /**
     * Pobranie tokenów dostępowych
     * <p>
     * Pobiera parę tokenów (access token i refresh token) wygenerowanych w ramach pozytywnie zakończonego procesu uwierzytelniania. <b>Tokeny można pobrać tylko raz.</b>
     * <p>
     * Sposób uwierzytelnienia: {@code AuthenticationToken} otrzymany przy rozpoczęciu operacji uwierzytelniania.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /auth/token/redeem
     *
     * @param authenticationToken Token służący do uwierzytelnienia, zwrócony w trakcie inicjalizacji operacji uwierzytelniania, przekazywany w nagłówku Authorization jako Bearer.
     * @return AuthOperationStatusResponse
     */
    AuthOperationStatusResponse redeemToken(String authenticationToken) throws ApiException;

    /**
     * Odświeżenie tokena dostępowego
     * <p>
     * Generuje nowy token dostępu na podstawie ważnego refresh tokena.
     * <p>
     * Sposób uwierzytelnienia: {@code RefreshToken}.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /auth/token/refresh
     *
     * @param refreshToken Token odświeżający (refresh token), przekazywany w nagłówku Authorization jako Bearer, służący do uzyskania nowego tokena dostępowego.
     * @return AuthenticationTokenRefreshResponse
     */
    AuthenticationTokenRefreshResponse refreshAccessToken(String refreshToken) throws ApiException;

    /**
     * Nadanie uprawnień podmiotowych
     * <p>
     * Metoda pozwala na nadanie jednego z uprawnień podmiotowych do obsługi podmiotu kontekstu  podmiotowi wskazanemu w żądaniu.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#nadanie-uprawnie%C5%84-podmiotowych">Nadawanie uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane uprawnienie</b>: {@code CredentialsManage}.
     * <p>
     * Endpoint: POST /permissions/authorizations/grants
     *
     * @param entityAuthorizationPermissionsGrantRequest Treść żądania — patrz opis pól klasy {@link GrantAuthorizationPermissionsRequest}.
     * @param accessToken                                Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OperationResponse
     */
    OperationResponse grantsPermissionsProxyEntity(GrantAuthorizationPermissionsRequest entityAuthorizationPermissionsGrantRequest, String accessToken) throws ApiException;

    /**
     * Nadanie uprawnień w sposób pośredni
     * <p>
     * Metoda pozwala na nadanie w sposób pośredni osobie wskazanej w żądaniu uprawnień do obsługi faktur innego podmiotu – klienta. Może to być jedna z możliwości: nadanie uprawnień generalnych – do obsługi wszystkich klientów nadanie uprawnień selektywnych – do obsługi wskazanego klienta
     * <p>
     * Uprawnienie selektywne może być nadane wyłącznie wtedy, gdy klient nadał wcześniej podmiotowi bieżącego kontekstu dowolne uprawnienie z prawem do jego dalszego przekazywania (patrz [POST /v2/permissions/entities/grants](/docs/v2/index.html#tag/Nadawanie-uprawnien/paths/~1permissions~1entities~1grants/post)).
     * <p>
     * W żądaniu określane są nadawane uprawnienia ze zbioru: <b>InvoiceWrite</b> – wystawianie faktur <b>InvoiceRead</b> – przeglądanie faktur
     * <p>
     * Metoda pozwala na wybór dowolnej kombinacji powyższych uprawnień.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#nadanie-uprawnie%C5%84-w-spos%C3%B3b-po%C5%9Bredni">Nadawanie uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane uprawnienie</b>: {@code CredentialsManage}.
     * <p>
     * Endpoint: POST /permissions/indirect/grants
     *
     * @param grantIndirectEntityPermissionsRequest Treść żądania — patrz opis pól klasy {@link GrantIndirectEntityPermissionsRequest}.
     * @param accessToken                           Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OperationResponse
     */
    OperationResponse grantsPermissionIndirectEntity(GrantIndirectEntityPermissionsRequest grantIndirectEntityPermissionsRequest, String accessToken) throws ApiException;

    /**
     * Pobranie statusu operacji
     * <p>
     * Zwraca status operacji asynchronicznej związanej z nadaniem lub odebraniem uprawnień.
     * <p>
     * Status operacji jest dostępny przez 30 dni.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: GET /permissions/operations/{referenceNumber}
     *
     * @param referenceNumber Numer referencyjny operacji (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return PermissionStatusInfo
     */
    PermissionStatusInfo permissionOperationStatus(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie listy uprawnień do pracy w KSeF nadanych osobom fizycznym lub podmiotom
     * <p>
     * Metoda pozwala na odczytanie uprawnień nadanych osobie fizycznej lub podmiotowi. Lista pobranych uprawnień może być dwóch rodzajów: Lista wszystkich uprawnień obowiązujących w bieżącym kontekście logowania (używana, gdy administrator chce przejrzeć uprawnienia wszystkich użytkowników w bieżącym kontekście) Lista wszystkich uprawnień nadanych w bieżącym kontekście przez uwierzytelnionego klienta API (używana, gdy administrator chce przejrzeć listę nadanych przez siebie uprawnień w bieżącym kontekście)
     * <p>
     * Dla pierwszej listy (obowiązujących uprawnień) w odpowiedzi przekazywane są: osoby i podmioty mogące pracować w bieżącym kontekście z wyjątkiem osób uprawnionych w sposób pośredni osoby uprawnione w sposób pośredni przez podmiot bieżącego kontekstu
     * <p>
     * Dla drugiej listy (nadanych uprawnień) w odpowiedzi przekazywane są: uprawnienia nadane w sposób bezpośredni do pracy w bieżącym kontekście lub w kontekście jednostek podrzędnych uprawnienia nadane w sposób pośredni do obsługi klientów podmiotu bieżącego kontekstu
     * <p>
     * Uprawnienia zwracane przez operację obejmują: <b>CredentialsManage</b> – zarządzanie uprawnieniami <b>CredentialsRead</b> – przeglądanie uprawnień <b>InvoiceWrite</b> – wystawianie faktur <b>InvoiceRead</b> – przeglądanie faktur <b>Introspection</b> – przeglądanie historii sesji <b>SubunitManage</b> – zarządzanie podmiotami podrzędnymi <b>EnforcementOperations</b> – wykonywanie operacji egzekucyjnych <b>CollectiveIdentifierManage</b> – zarządzanie identyfikatorami zbiorczymi
     * <p>
     * Odpowiedź może być filtrowana na podstawie parametrów: <b>authorIdentifier</b> – identyfikator osoby, która nadała uprawnienie <b>authorizedIdentifier</b> – identyfikator osoby lub podmiotu uprawnionego <b>targetIdentifier</b> – identyfikator podmiotu docelowego dla uprawnień nadanych pośrednio <b>permissionTypes</b> – lista rodzajów wyszukiwanych uprawnień <b>permissionState</b> – status uprawnienia <b>queryType</b> – typ zapytania określający, która z dwóch list ma zostać zwrócona
     * <p>
     * #### Stronicowanie wyników Zapytanie zwraca <b>jedną stronę wyników</b> o numerze i rozmiarze podanym w ścieżce. Przy pierwszym wywołaniu należy ustawić parametr {@code pageOffset = 0}. Jeżeli dostępna jest kolejna strona wyników, w odpowiedzi pojawi się flaga <b>{@code hasMore}</b>. W takim przypadku można wywołać zapytanie ponownie z kolejnym numerem strony.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#pobranie-listy-uprawnie%C5%84-do-pracy-w-ksef-nadanych-osobom-fizycznym-lub-podmiotom">Pobieranie listy uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * startDate (Desc) id (Asc)
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code CredentialsManage}, {@code CredentialsRead}, {@code SubunitManage}.
     * <p>
     * Endpoint: POST /permissions/query/persons/grants
     *
     * @param personPermissionsQueryRequest Treść żądania — patrz opis pól klasy {@link PersonPermissionsQueryRequest}.
     * @param pageOffset                    Numer strony wyników.
     * @param pageSize                      Rozmiar strony wyników.
     * @param accessToken                   Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return QueryPersonPermissionsResponse
     */
    QueryPersonPermissionsResponse searchGrantedPersonPermissions(PersonPermissionsQueryRequest personPermissionsQueryRequest, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy uprawnień administratorów jednostek i podmiotów podrzędnych
     * <p>
     * Metoda pozwala na odczytanie uprawnień do zarządzania uprawnieniami nadanych administratorom: jednostek podrzędnych identyfikowanych identyfikatorem wewnętrznym podmiotów podrzędnych (podrzędnych JST lub członków grupy VAT) identyfikowanych przez NIP
     * <p>
     * Lista zwraca wyłącznie uprawnienia do zarządzania uprawnieniami nadane z kontekstu bieżącego (z podmiotu nadrzędnego). Nie są odczytywane uprawnienia nadane przez administratorów jednostek podrzędnych wewnątrz tych jednostek.
     * <p>
     * Odpowiedź może być filtrowana na podstawie parametru: <b>subunitIdentifier</b> – identyfikator jednostki lub podmiotu podrzędnego
     * <p>
     * #### Stronicowanie wyników Zapytanie zwraca <b>jedną stronę wyników</b> o numerze i rozmiarze podanym w ścieżce. Przy pierwszym wywołaniu należy ustawić parametr {@code pageOffset = 0}. Jeżeli dostępna jest kolejna strona wyników, w odpowiedzi pojawi się flaga <b>{@code hasMore}</b>. W takim przypadku można wywołać zapytanie ponownie z kolejnym numerem strony.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#pobranie-listy-uprawnie%C5%84-administrator%C3%B3w-jednostek-i-podmiot%C3%B3w-podrz%C4%99dnych">Pobieranie listy uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * startDate (Desc) id (Asc)
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code CredentialsManage}, {@code CredentialsRead}, {@code SubunitManage}.
     * <p>
     * Endpoint: POST /permissions/query/subunits/grants
     *
     * @param subunitPermissionsQueryRequest Treść żądania — patrz opis pól klasy {@link SubunitPermissionsQueryRequest}.
     * @param pageOffset                     Numer strony wyników.
     * @param pageSize                       Rozmiar strony wyników.
     * @param accessToken                    Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return QuerySubunitPermissionsResponse
     */
    QuerySubunitPermissionsResponse searchSubunitAdminPermissions(SubunitPermissionsQueryRequest subunitPermissionsQueryRequest, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy własnych uprawnień
     * <p>
     * Metoda pozwala na odczytanie własnych uprawnień uwierzytelnionego klienta API w bieżącym kontekście logowania.
     * <p>
     * W odpowiedzi przekazywane są następujące uprawnienia: nadane w sposób bezpośredni w bieżącym kontekście nadane przez podmiot nadrzędny nadane w sposób pośredni, jeżeli podmiot kontekstu logowania jest w uprawnieniu pośrednikiem lub podmiotem docelowym nadane podmiotowi do obsługi faktur przez inny podmiot, jeśli podmiot uwierzytelniony ma w bieżącym kontekście uprawnienia właścicielskie
     * <p>
     * Uprawnienia zwracane przez operację obejmują: <b>CredentialsManage</b> – zarządzanie uprawnieniami <b>CredentialsRead</b> – przeglądanie uprawnień <b>InvoiceWrite</b> – wystawianie faktur <b>InvoiceRead</b> – przeglądanie faktur <b>Introspection</b> – przeglądanie historii sesji <b>SubunitManage</b> – zarządzanie podmiotami podrzędnymi <b>EnforcementOperations</b> – wykonywanie operacji egzekucyjnych <b>VatEuManage</b> – zarządzanie uprawnieniami w ramach podmiotu unijnego <b>CollectiveIdentifierManage</b> – zarządzanie identyfikatorami zbiorczymi
     * <p>
     * Odpowiedź może być filtrowana na podstawie następujących parametrów: <b>contextIdentifier</b> – identyfikator podmiotu, który nadał uprawnienie do obsługi faktur <b>targetIdentifier</b> – identyfikator podmiotu docelowego dla uprawnień nadanych pośrednio <b>permissionTypes</b> – lista rodzajów wyszukiwanych uprawnień <b>permissionState</b> – status uprawnienia
     * <p>
     * #### Stronicowanie wyników Zapytanie zwraca <b>jedną stronę wyników</b> o numerze i rozmiarze podanym w ścieżce. Przy pierwszym wywołaniu należy ustawić parametr {@code pageOffset = 0}. Jeżeli dostępna jest kolejna strona wyników, w odpowiedzi pojawi się flaga <b>{@code hasMore}</b>. W takim przypadku można wywołać zapytanie ponownie z kolejnym numerem strony.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#pobranie-listy-w%C5%82asnych-uprawnie%C5%84">Pobieranie listy uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * startDate (Desc) id (Asc)
     * <p>
     * Endpoint: POST /permissions/query/personal/grants
     *
     * @param request     Treść żądania — patrz opis pól klasy {@link QueryPersonalGrantRequest}.
     * @param pageOffset  - Index strony wyników (domyślnie 0)
     * @param pageSize    - Ilość elementów na stronie (domyślnie 10)
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return QueryPersonalGrantResponse
     */
    QueryPersonalGrantResponse searchPersonalGrantPermission(QueryPersonalGrantRequest request, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy ról podmiotu
     * <p>
     * Metoda pozwala na <b>odczytanie listy ról podmiotu bieżącego kontekstu logowania</b>.
     * <p>
     * #### Role podmiotów zwracane przez operację: <b>CourtBailiff</b> – komornik sądowy <b>EnforcementAuthority</b> – organ egzekucyjny <b>LocalGovernmentUnit</b> – nadrzędna JST <b>LocalGovernmentSubUnit</b> – podrzędne JST <b>VatGroupUnit</b> – grupa VAT <b>VatGroupSubUnit</b> – członek grupy VAT
     * <p>
     * #### Stronicowanie wyników Zapytanie zwraca <b>jedną stronę wyników</b> o numerze i rozmiarze podanym w ścieżce. Przy pierwszym wywołaniu należy ustawić parametr {@code pageOffset = 0}. Jeżeli dostępna jest kolejna strona wyników, w odpowiedzi pojawi się flaga <b>{@code hasMore}</b>. W takim przypadku można wywołać zapytanie ponownie z kolejnym numerem strony.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#pobranie-listy-r%C3%B3l-podmiotu">Pobieranie listy ról</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * startDate (Desc) id (Asc)
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code CredentialsManage}, {@code CredentialsRead}.
     * <p>
     * Endpoint: GET /permissions/query/entities/roles
     *
     * @param pageOffset  Numer strony wyników.
     * @param pageSize    Rozmiar strony wyników.
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return QueryEntityRolesResponse
     */
    QueryEntityRolesResponse searchEntityInvoiceRoles(int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy uprawnień do obsługi faktur w bieżącym kontekście
     * <p>
     * Metoda pozwala na odczytanie otrzymanych uprawnień do obsługi faktur w bieżącym kontekście logowania.
     * <p>
     * W odpowiedzi przekazywane są następujące uprawnienia: nadane podmiotowi do obsługi faktur przez inny podmiot
     * <p>
     * Uprawnienia zwracane przez operację obejmują: <b>InvoiceWrite</b> – wystawianie faktur <b>InvoiceRead</b> – przeglądanie faktur
     * <p>
     * Odpowiedź może być filtrowana na podstawie następujących parametrów: <b>contextIdentifier</b> – identyfikator podmiotu, który nadał uprawnienie do obsługi faktur
     * <p>
     * #### Stronicowanie wyników Zapytanie zwraca <b>jedną stronę wyników</b> o numerze i rozmiarze podanym w ścieżce. Przy pierwszym wywołaniu należy ustawić parametr {@code pageOffset = 0}. Jeżeli dostępna jest kolejna strona wyników, w odpowiedzi pojawi się flaga <b>{@code hasMore}</b>. W takim przypadku można wywołać zapytanie ponownie z kolejnym numerem strony.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#pobranie-listy-uprawnie%C5%84-do-obs%C5%82ugi-faktur-w-bie%C5%BC%C4%85cym-kontek%C5%9Bcie">Pobieranie listy uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * startDate (Desc) id (Asc)
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code CredentialsManage}, {@code CredentialsRead}.
     * <p>
     * Endpoint: POST /permissions/query/entities/grants
     *
     * @param request     Treść żądania — patrz opis pól klasy {@link EntityPermissionsQueryRequest}.
     * @param pageOffset  Numer strony wyników.
     * @param pageSize    Rozmiar strony wyników.
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return QueryEntityPermissionsResponse
     */
    QueryEntityPermissionsResponse searchEntityInvoiceContext(EntityPermissionsQueryRequest request, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy podmiotów podrzędnych
     * <p>
     * Metoda pozwala na odczytanie listy podmiotów podrzędnych, jeżeli podmiot bieżącego kontekstu ma rolę podmiotu nadrzędnego: <b>nadrzędna JST</b> – odczytywane są podrzędne JST, <b>grupa VAT</b> – odczytywane są podmioty będące członkami grupy VAT.
     * <p>
     * Role podmiotów zwracane przez operację obejmują: <b>LocalGovernmentSubUnit</b> – podrzędne JST, <b>VatGroupSubUnit</b> – członek grupy VAT.
     * <p>
     * Odpowiedź może być filtrowana według parametru: <b>subordinateEntityIdentifier</b> – identyfikator podmiotu podrzędnego.
     * <p>
     * #### Stronicowanie wyników Zapytanie zwraca <b>jedną stronę wyników</b> o numerze i rozmiarze podanym w ścieżce. Przy pierwszym wywołaniu należy ustawić parametr {@code pageOffset = 0}. Jeżeli dostępna jest kolejna strona wyników, w odpowiedzi pojawi się flaga <b>{@code hasMore}</b>. W takim przypadku można wywołać zapytanie ponownie z kolejnym numerem strony.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#pobranie-listy-podmiot%C3%B3w-podrz%C4%99dnych">Pobieranie listy podmiotów podrzędnych</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * startDate (Desc) id (Asc)
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code CredentialsManage}, {@code CredentialsRead}, {@code SubunitManage}.
     * <p>
     * Endpoint: POST /permissions/query/subordinate-entities/roles
     *
     * @param subordinateEntityRolesQueryRequest Treść żądania — patrz opis pól klasy {@link SubordinateEntityRolesQueryRequest}.
     * @param pageOffset                         Numer strony wyników.
     * @param pageSize                           Rozmiar strony wyników.
     * @param accessToken                        Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return SubordinateEntityRolesQueryResponse
     */
    SubordinateEntityRolesQueryResponse searchSubordinateEntityInvoiceRoles(SubordinateEntityRolesQueryRequest subordinateEntityRolesQueryRequest, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy uprawnień podmiotowych do obsługi faktur
     * <p>
     * Metoda pozwala na odczytanie uprawnień podmiotowych: otrzymanych przez podmiot bieżącego kontekstu nadanych przez podmiot bieżącego kontekstu
     * <p>
     * Wybór listy nadanych lub otrzymanych uprawnień odbywa się przy użyciu parametru <b>queryType</b>.
     * <p>
     * Uprawnienia zwracane przez operację obejmują: <b>SelfInvoicing</b> – wystawianie faktur w trybie samofakturowania <b>TaxRepresentative</b> – wykonywanie operacji przedstawiciela podatkowego <b>RRInvoicing</b> – wystawianie faktur VAT RR <b>PefInvoicing</b> – wystawianie faktur PEF
     * <p>
     * Odpowiedź może być filtrowana na podstawie następujących parametrów: <b>authorizingIdentifier</b> – identyfikator podmiotu uprawniającego (stosowane przy queryType = Received) <b>authorizedIdentifier</b> – identyfikator podmiotu uprawnionego (stosowane przy queryType = Granted) <b>permissionTypes</b> – lista rodzajów wyszukiwanych uprawnień
     * <p>
     * #### Stronicowanie wyników Zapytanie zwraca <b>jedną stronę wyników</b> o numerze i rozmiarze podanym w ścieżce. Przy pierwszym wywołaniu należy ustawić parametr {@code pageOffset = 0}. Jeżeli dostępna jest kolejna strona wyników, w odpowiedzi pojawi się flaga <b>{@code hasMore}</b>. W takim przypadku można wywołać zapytanie ponownie z kolejnym numerem strony.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#pobranie-listy-uprawnie%C5%84-podmiotowych-do-obs%C5%82ugi-faktur">Pobieranie listy uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * startDate (Desc) id (Asc)
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code CredentialsManage}, {@code CredentialsRead}, {@code PefInvoiceWrite}.
     * <p>
     * Endpoint: POST /permissions/query/authorizations/grants
     *
     * @param entityAuthorizationPermissionsQueryRequest Treść żądania — patrz opis pól klasy {@link EntityAuthorizationPermissionsQueryRequest}.
     * @param pageOffset                                 Numer strony wyników.
     * @param pageSize                                   Rozmiar strony wyników.
     * @param accessToken                                Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return QueryEntityAuthorizationPermissionsResponse
     */
    QueryEntityAuthorizationPermissionsResponse searchEntityAuthorizationGrants(EntityAuthorizationPermissionsQueryRequest entityAuthorizationPermissionsQueryRequest, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy uprawnień administratorów lub reprezentantów podmiotów unijnych uprawnionych do samofakturowania
     * <p>
     * Metoda pozwala na odczytanie uprawnień administratorów lub reprezentantów podmiotów unijnych: Jeżeli kontekstem logowania jest NIP, możliwe jest odczytanie uprawnień administratorów podmiotów unijnych powiązanych z podmiotem bieżącego kontekstu, czyli takich, dla których pierwszy człon kontekstu złożonego jest równy NIP-owi kontekstu logowania. Jeżeli kontekst logowania jest złożony (NIP-VAT UE), możliwe jest pobranie wszystkich uprawnień administratorów i reprezentantów podmiotu w bieżącym kontekście złożonym.
     * <p>
     * Uprawnienia zwracane przez operację obejmują: <b>VatUeManage</b> – zarządzanie uprawnieniami w ramach podmiotu unijnego <b>InvoiceWrite</b> – wystawianie faktur <b>InvoiceRead</b> – przeglądanie faktur <b>Introspection</b> – przeglądanie historii sesji
     * <p>
     * Odpowiedź może być filtrowana na podstawie następujących parametrów: <b>vatUeIdentifier</b> – identyfikator podmiotu unijnego <b>authorizedFingerprintIdentifier</b> – odcisk palca certyfikatu uprawnionej osoby lub podmiotu <b>permissionTypes</b> – lista rodzajów wyszukiwanych uprawnień
     * <p>
     * #### Stronicowanie wyników Zapytanie zwraca <b>jedną stronę wyników</b> o numerze i rozmiarze podanym w ścieżce. Przy pierwszym wywołaniu należy ustawić parametr {@code pageOffset = 0}. Jeżeli dostępna jest kolejna strona wyników, w odpowiedzi pojawi się flaga <b>{@code hasMore}</b>. W takim przypadku można wywołać zapytanie ponownie z kolejnym numerem strony.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#pobranie-listy-uprawnie%C5%84-administrator%C3%B3w-lub-reprezentant%C3%B3w-podmiot%C3%B3w-unijnych-uprawnionych-do-samofakturowania">Pobieranie listy uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * startDate (Desc) id (Asc)
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code CredentialsManage}, {@code CredentialsRead}, {@code VatUeManage}.
     * <p>
     * Endpoint: POST /permissions/query/eu-entities/grants
     *
     * @param euEntityPermissionsQueryRequest Treść żądania — patrz opis pól klasy {@link EuEntityPermissionsQueryRequest}.
     * @param pageOffset                      Numer strony wyników.
     * @param pageSize                        Rozmiar strony wyników.
     * @param accessToken                     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return QueryEuEntityPermissionsResponse
     */
    QueryEuEntityPermissionsResponse searchGrantedEuEntityPermissions(EuEntityPermissionsQueryRequest euEntityPermissionsQueryRequest, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Nadanie uprawnień administratora podmiotu unijnego
     * <p>
     * Metoda pozwala na nadanie wskazanemu w żądaniu podmiotowi lub osobie fizycznej uprawnień administratora w kontekście złożonym z identyfikatora NIP podmiotu kontekstu bieżącego oraz numeru VAT UE podmiotu unijnego wskazanego w żądaniu. Wraz z utworzeniem administratora podmiotu unijnego tworzony jest kontekst złożony składający się z numeru NIP podmiotu kontekstu logowania oraz wskazanego numeru identyfikacyjnego VAT UE podmiotu unijnego. W żądaniu podaje się również nazwę i adres podmiotu unijnego.
     * <p>
     * Jedynym sposobem identyfikacji uprawnianego jest odcisk palca certyfikatu kwalifikowanego: certyfikat podpisu elektronicznego dla osób fizycznych certyfikat pieczęci elektronicznej dla podmiotów
     * <p>
     * Uprawnienia administratora podmiotu unijnego obejmują: <b>VatEuManage</b> – zarządzanie uprawnieniami w ramach podmiotu unijnego <b>InvoiceWrite</b> – wystawianie faktur <b>InvoiceRead</b> – przeglądanie faktur <b>Introspection</b> – przeglądanie historii sesji
     * <p>
     * Metoda automatycznie nadaje wszystkie powyższe uprawnienia, bez konieczności ich wskazywania w żądaniu.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#nadanie-uprawnie%C5%84-administratora-podmiotu-unijnego">Nadawanie uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane uprawnienie</b>: {@code CredentialsManage}.
     * <p>
     * Endpoint: POST /permissions/eu-entities/administration/grants
     *
     * @param euEntityPermissionsGrantRequest Treść żądania — patrz opis pól klasy {@link EuEntityPermissionsGrantRequest}.
     * @param accessToken                     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OperationResponse
     */
    OperationResponse grantsPermissionEUEntity(EuEntityPermissionsGrantRequest euEntityPermissionsGrantRequest, String accessToken) throws ApiException;

    /**
     * Nadanie uprawnień reprezentanta podmiotu unijnego
     * <p>
     * Metoda pozwala na nadanie wskazanemu w żądaniu podmiotowi lub osobie fizycznej uprawnień do wystawiania i/lub przeglądania faktur w kontekście złożonym kontekstu bieżącego.
     * <p>
     * Jedynym sposobem identyfikacji uprawnianego jest odcisk palca certyfikatu kwalifikowanego: certyfikat podpisu elektronicznego dla osób fizycznych certyfikat pieczęci elektronicznej dla podmiotów
     * <p>
     * W żądaniu określane są nadawane uprawnienia ze zbioru: <b>InvoiceWrite</b> – wystawianie faktur <b>InvoiceRead</b> – przeglądanie faktur
     * <p>
     * Metoda pozwala na wybór dowolnej kombinacji powyższych uprawnień.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#nadanie-uprawnie%C5%84-reprezentanta-podmiotu-unijnego">Nadawanie uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane uprawnienie</b>: {@code VatUeManage}.
     * <p>
     * Endpoint: POST /permissions/eu-entities/grants
     *
     * @param grantEUEntityRepresentativePermissionsRequest Treść żądania — patrz opis pól klasy {@link GrantEUEntityRepresentativePermissionsRequest}.
     * @param accessToken                                   Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OperationResponse
     */
    OperationResponse grantsPermissionEUEntityRepresentative(GrantEUEntityRepresentativePermissionsRequest grantEUEntityRepresentativePermissionsRequest, String accessToken) throws ApiException;

    /**
     * Pobranie statusu sesji
     * <p>
     * Sprawdza bieżący status sesji o podanym numerze referencyjnym.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code Introspection}, {@code PefInvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: GET /sessions/{referenceNumber}
     *
     * @param referenceNumber Numer referencyjny sesji. (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return SessionStatusResponse
     */
    SessionStatusResponse getSessionStatus(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie statusu faktury z sesji
     * <p>
     * Zwraca fakturę przesłaną w sesji wraz ze statusem.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code Introspection}, {@code PefInvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: GET /sessions/{referenceNumber}/invoices/{invoiceReferenceNumber}
     *
     * @param referenceNumber        Numer referencyjny sesji. (required)
     * @param invoiceReferenceNumber Numer referencyjny faktury. (required)
     * @param accessToken            Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return SessionInvoiceStatusResponse
     */
    SessionInvoiceStatusResponse getSessionInvoiceStatus(String referenceNumber, String invoiceReferenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie UPO faktury z sesji na podstawie numeru referencyjnego faktury
     * <p>
     * Zwraca UPO faktury przesłanego w sesji na podstawie jego numeru KSeF.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code Introspection}, {@code PefInvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: GET /sessions/{referenceNumber}/invoices/{invoiceReferenceNumber}/upo
     *
     * @param referenceNumber        Numer referencyjny sesji. (required)
     * @param invoiceReferenceNumber Numer referencyjny faktury. (required)
     * @param accessToken            Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return Tablica bajtów zawierająca pobraną część. UPO w formie XML.
     */
    byte[] getSessionInvoiceUpoByReferenceNumber(String referenceNumber, String invoiceReferenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie UPO faktury z sesji na podstawie numeru KSeF
     * <p>
     * Zwraca UPO faktury przesłanego w sesji na podstawie jego numeru KSeF.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code Introspection}, {@code PefInvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: GET /sessions/{referenceNumber}/invoices/ksef/{ksefNumber}/upo
     *
     * @param referenceNumber Numer referencyjny sesji. (required)
     * @param ksefNumber      Numer KSeF faktury. (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return Tablica bajtów zawierająca pobraną część. UPO w formie XML.
     */
    byte[] getSessionInvoiceUpoByKsefNumber(String referenceNumber, String ksefNumber, String accessToken) throws ApiException;

    /**
     * Pobranie UPO dla sesji
     * <p>
     * Zwraca XML zawierający zbiorcze UPO dla sesji.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code Introspection}, {@code PefInvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: GET /sessions/{referenceNumber}/upo/{upoReferenceNumber}
     *
     * @param referenceNumber    Numer referencyjny sesji. (required)
     * @param upoReferenceNumber Numer referencyjny UPO. (required)
     * @param accessToken        Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return Tablica bajtów zawierająca pobraną część. Zbiorcze UPO w formie XML.
     */
    byte[] getSessionUpo(String referenceNumber, String upoReferenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie faktur sesji
     * <p>
     * Zwraca listę faktur przesłanych w sesji wraz z ich statusami, oraz informacje na temat ilości poprawnie i niepoprawnie przetworzonych faktur.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code Introspection}, {@code PefInvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: GET /sessions/{referenceNumber}/invoices
     *
     * @param referenceNumber   Numer referencyjny sesji. (required)
     * @param continuationToken Token służący do pobrania kolejnej strony wyników. (optional)
     * @param pageSize          Rozmiar strony wyników.
     * @param accessToken       Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return SessionInvoicesResponse
     */
    SessionInvoicesResponse getSessionInvoices(String referenceNumber, String continuationToken, Integer pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie niepoprawnie przetworzonych faktur sesji
     * <p>
     * Zwraca listę niepoprawnie przetworzonych faktur przesłanych w sesji wraz z ich statusami.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceWrite}, {@code Introspection}, {@code PefInvoiceWrite}, {@code EnforcementOperations}.
     * <p>
     * Endpoint: GET /sessions/{referenceNumber}/invoices/failed
     *
     * @param referenceNumber   Numer referencyjny sesji. (required)
     * @param continuationToken Token służący do pobrania kolejnej strony wyników. (optional)
     * @param pageSize          Rozmiar strony wyników.
     * @param accessToken       Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return SessionInvoicesResponse
     */
    SessionInvoicesResponse getSessionFailedInvoices(String referenceNumber, String continuationToken, Integer pageSize, String accessToken) throws ApiException;

    /**
     * Nadanie osobom fizycznym uprawnień do pracy w KSeF
     * <p>
     * Metoda pozwala na nadanie osobie wskazanej w żądaniu uprawnień do pracy w KSeF w kontekście bieżącym.
     * <p>
     * W żądaniu określane są nadawane uprawnienia ze zbioru: <b>InvoiceWrite</b> – wystawianie faktur, <b>InvoiceRead</b> – przeglądanie faktur, <b>CredentialsManage</b> – zarządzanie uprawnieniami, <b>CredentialsRead</b> – przeglądanie uprawnień, <b>Introspection</b> – przeglądanie historii sesji i generowanie UPO, <b>SubunitManage</b> – zarządzanie jednostkami podrzędnymi, <b>EnforcementOperations</b> – wykonywanie operacji egzekucyjnych. <b>CollectiveIdentifierManage</b> – zarządzanie identyfikatorami zbiorczymi
     * <p>
     * Metoda pozwala na wybór dowolnej kombinacji powyższych uprawnień. Uprawnienie <b>EnforcementOperations</b> może być nadane wyłącznie wtedy, gdy podmiot kontekstu ma rolę <b>EnforcementAuthority</b> (organ egzekucyjny) lub <b>CourtBailiff</b> (komornik sądowy).
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#nadawanie-uprawnie%C5%84-osobom-fizycznym-do-pracy-w-ksef">Nadawanie uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane uprawnienie</b>: {@code CredentialsManage}.
     * <p>
     * Endpoint: POST /permissions/persons/grants
     *
     * @param grantPersonPermissionsRequest Treść żądania — patrz opis pól klasy {@link GrantPersonPermissionsRequest}.
     * @param accessToken                   Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OperationResponse
     */
    OperationResponse grantsPermissionPerson(GrantPersonPermissionsRequest grantPersonPermissionsRequest, String accessToken) throws ApiException;

    /**
     * Pobranie faktury po numerze KSeF
     * <p>
     * Zwraca fakturę o podanym numerze KSeF.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane uprawnienie</b>: {@code InvoiceRead}.
     * <p>
     * Endpoint: GET /invoices/ksef/{ksefReferenceNumber}
     *
     * @param ksefReferenceNumber Numer KSeF dokumentu (required)
     * @param accessToken         Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return Tablica bajtów zawierająca pobraną część. Faktura w formie XML.
     */
    byte[] getInvoice(String ksefReferenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie listy metadanych faktur
     * <p>
     * Zwraca metadane faktur spełniających filtry.
     * <p>
     * Limit techniczny: ≤ 10 000 rekordów na zestaw filtrów, po jego osiągnięciu &lt;b&gt;isTruncated = true&lt;/b&gt; i należy ponownie ustawić &lt;b&gt;dateRange&lt;/b&gt;, używając ostatniej daty z wyników (tj. ustawić from/to - w zależności od kierunku sortowania, od daty ostatniego zwróconego rekordu) oraz wyzerować &lt;b&gt;pageOffset&lt;/b&gt;.
     * <p>
     * {@code Do scenariusza przyrostowego należy używać daty PermanentStorage oraz kolejność sortowania Asc}.
     * <p>
     * &lt;b&gt;Scenariusz pobierania przyrostowego (skrót):&lt;/b&gt; * Gdy &lt;b&gt;hasMore = false&lt;/b&gt;, należy zakończyć, * Gdy &lt;b&gt;hasMore = true&lt;/b&gt; i &lt;b&gt;isTruncated = false&lt;/b&gt;, należy zwiększyć &lt;b&gt;pageOffset&lt;/b&gt;, * Gdy &lt;b&gt;hasMore = true&lt;/b&gt; i &lt;b&gt;isTruncated = true&lt;/b&gt;, należy zawęzić &lt;b&gt;dateRange&lt;/b&gt; (ustawić from od daty ostatniego rekordu), wyzerować &lt;b&gt;pageOffset&lt;/b&gt; i kontynuować
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * permanentStorageDate | invoicingDate | issueDate (Asc | Desc) - pole wybierane na podstawie filtrów
     *
     * <b>Wymagane uprawnienie</b>: {@code InvoiceRead}.
     * <p>
     * Endpoint: POST /invoices/query/metadata
     *
     * @param pageOffset          - Index strony wyników (domyślnie 0)
     * @param pageSize            - Ilość elementów na stronie (domyślnie 10)
     * @param sortOrder           - Kolejność sortowania wyników.
     * @param invoiceQueryFilters InvoicesQueryRequest - zestaw filtrów
     * @param accessToken         Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return QueryInvoiceMetadataResponse
     */
    QueryInvoiceMetadataResponse queryInvoiceMetadata(Integer pageOffset, Integer pageSize, SortOrder sortOrder, InvoiceQueryFilters invoiceQueryFilters, String accessToken) throws ApiException;

    /**
     * Eksport paczki faktur
     * <p>
     * Rozpoczyna asynchroniczny proces wyszukiwania faktur w systemie KSeF na podstawie przekazanych filtrów oraz przygotowania ich w formie zaszyfrowanej paczki. Wymagane jest przekazanie informacji o szyfrowaniu w polu &lt;b&gt;Encryption&lt;/b&gt;, które służą do zabezpieczenia przygotowanej paczki z fakturami. Maksymalnie można uruchomić 10 równoczesnych eksportów w zalogowanym kontekście.
     * <p>
     * System pobiera faktury rosnąco według daty określonej w filtrze (Invoicing, Issue, PermanentStorage) i dodaje faktury(nazwa pliku: &lt;b&gt;{ksefNumber}.xml&lt;/b&gt;) do paczki aż do osiągnięcia jednego z poniższych limitów: * Limit liczby faktur: 10 000 sztuk * Limit rozmiaru danych(skompresowanych): 1GB
     * <p>
     * Paczka eksportu zawiera dodatkowy plik z metadanymi faktur w formacie JSON ({@code _metadata.json}). Zawartość pliku to obiekt z tablicą &lt;b&gt;invoices&lt;/b&gt;, gdzie każdy element jest obiektem typu &lt;b&gt;InvoiceMetadata&lt;/b&gt; (taki jak zwracany przez endpoint {@code POST /invoices/query/metadata}).
     * <p>
     * &lt;b&gt;Plik z metadanymi(_metadata.json) nie jest wliczany do limitów algorytmu budowania paczki&lt;/b&gt;.
     * <p>
     * {@code Do realizacji pobierania przyrostowego należy stosować filtrowanie po dacie PermanentStorage}.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * permanentStorageDate | invoicingDate | issueDate (Asc) - pole wybierane na podstawie filtrów
     *
     * <b>Wymagane uprawnienie</b>: {@code InvoiceRead}.
     * <p>
     * Endpoint: POST /invoices/exports
     *
     * @param invoiceExportRequest Zestaw filtrów dla wyszukiwania faktur.
     * @param accessToken          Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return InitAsyncInvoicesQueryResponse
     */
    InitAsyncInvoicesQueryResponse initAsyncQueryInvoice(InvoiceExportRequest invoiceExportRequest, String accessToken) throws ApiException;

    /**
     * Pobranie statusu eksportu paczki faktur
     * <p>
     * Paczka faktur jest dzielona na części o maksymalnym rozmiarze 50 MB. Każda część jest zaszyfrowana algorytmem AES-256-CBC z dopełnieniem PKCS#7, przy użyciu klucza symetrycznego przekazanego podczas inicjowania eksportu.
     * <p>
     * W przypadku ucięcia wyniku eksportu z powodu przekroczenia limitów, zwracana jest flaga &lt;b&gt;IsTruncated = true&lt;/b&gt; oraz odpowiednia data, którą należy wykorzystać do wykonania kolejnego eksportu, aż do momentu, gdy flaga &lt;b&gt;IsTruncated = false&lt;/b&gt;.
     * <p>
     * Status eksportu paczki faktur jest dostępny przez 7 dni.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * permanentStorageDate | invoicingDate | issueDate (Asc) - pole wybierane na podstawie filtrów
     *
     * <b>Wymagane uprawnienie</b>: {@code InvoiceRead}.
     * <p>
     * Endpoint: GET /invoices/exports/{referenceNumber}
     *
     * @param referenceNumber Unikalny identyfikator operacji zwrócony podczas inicjalizacji zapytania. (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return InvoiceExportStatus
     */
    InvoiceExportStatus checkStatusAsyncQueryInvoice(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Nadanie podmiotom uprawnień do obsługi faktur
     * <p>
     * Metoda pozwala na nadanie podmiotowi wskazanemu w żądaniu uprawnień do obsługi faktur podmiotu kontekstu. W żądaniu określane są nadawane uprawnienia ze zbioru: <b>InvoiceWrite</b> – wystawianie faktur <b>InvoiceRead</b> – przeglądanie faktur
     * <p>
     * Metoda pozwala na wybór dowolnej kombinacji powyższych uprawnień. Dla każdego uprawnienia może być ustawiona flaga <b>canDelegate</b>, mówiąca o możliwości jego dalszego przekazywania poprzez nadawanie w sposób pośredni.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#nadanie-podmiotom-uprawnie%C5%84-do-obs%C5%82ugi-faktur">Nadawanie uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane uprawnienie</b>: {@code CredentialsManage}.
     * <p>
     * Endpoint: POST /permissions/entities/grants
     *
     * @param grantEntityPermissionsRequest Treść żądania — patrz opis pól klasy {@link GrantEntityPermissionsRequest}.
     * @param accessToken                   Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OperationResponse
     */
    OperationResponse grantsPermissionEntity(GrantEntityPermissionsRequest grantEntityPermissionsRequest, String accessToken) throws ApiException;

    /**
     * Nadanie uprawnień administratora podmiotu podrzędnego
     * <p>
     * Metoda pozwala na nadanie wskazanemu w żądaniu podmiotowi lub osobie fizycznej uprawnień administratora w kontekście: wskazanego NIP podmiotu podrzędnego – wyłącznie jeżeli podmiot bieżącego kontekstu logowania ma rolę podmiotu nadrzędnego: <b>LocalGovernmentUnit</b> <b>VatGroupUnit</b> wskazanego lub utworzonego identyfikatora wewnętrznego
     * <p>
     * Wraz z utworzeniem administratora jednostki podrzędnej tworzony jest identyfikator wewnętrzny składający się z numeru NIP podmiotu kontekstu logowania oraz 5 cyfr unikalnie identyfikujących jednostkę wewnętrzną. Ostatnia cyfra musi być poprawną sumą kontrolną, która jest obliczana według poniższego algorytmu.
     * <p>
     * Algorytm używa naprzemiennych wag (1×, 3×, 1×, 3×, ...), sumuje wyniki i zwraca resztę z dzielenia przez 10.
     * <p>
     * Przykład: Wejście: "6824515772-1234" (bez cyfry kontrolnej) Pozycja 0 (1. cyfra): 6 × 1 = 6 Pozycja 1 (2. cyfra): 8 × 3 = 24 Pozycja 2 (3. cyfra): 2 × 1 = 2 Pozycja 3 (4. cyfra): 4 × 3 = 12 Pozycja 4 (5. cyfra): 5 × 1 = 5 Pozycja 5 (6. cyfra): 1 × 3 = 3 Pozycja 6 (7. cyfra): 5 × 1 = 5 Pozycja 7 (8. cyfra): 7 × 3 = 21 Pozycja 8 (9. cyfra): 7 × 1 = 7 Pozycja 9 (10. cyfra): 2 × 3 = 6 Pozycja 10 (11. cyfra): 1 × 1 = 1 Pozycja 11 (12. cyfra): 2 × 3 = 6 Pozycja 12 (13. cyfra): 3 × 1 = 3 Pozycja 13 (14. cyfra): 4 × 3 = 12 Suma: 6 + 24 + 2 + 12 + 5 + 3 + 5 + 21 + 7 + 6 + 1 + 6 + 3 + 12 = 113 Cyfra kontrolna (15. cyfra): 113 % 10 = 3
     * <p>
     * W żądaniu podaje się również nazwę tej jednostki.
     * <p>
     * Uprawnienia administratora jednostki podrzędnej obejmują: <b>CredentialsManage</b> – zarządzanie uprawnieniami
     * <p>
     * Metoda automatycznie nadaje powyższe uprawnienie, bez konieczności podawania go w żądaniu.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#nadanie-uprawnie%C5%84-administratora-podmiotu-podrz%C4%99dnego">Nadawanie uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane uprawnienie</b>: {@code SubunitManage}.
     * <p>
     * Endpoint: POST /permissions/subunits/grants
     *
     * @param subunitPermissionsGrantRequest Treść żądania — patrz opis pól klasy {@link SubunitPermissionsGrantRequest}.
     * @param accessToken                    Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OperationResponse
     */
    OperationResponse grantsPermissionSubUnit(SubunitPermissionsGrantRequest subunitPermissionsGrantRequest, String accessToken) throws ApiException;

    /**
     * Odebranie uprawnień
     * <p>
     * Metoda pozwala na odebranie uprawnienia o wskazanym identyfikatorze. Wymagane jest wcześniejsze odczytanie uprawnień w celu uzyskania identyfikatora uprawnienia, które ma zostać odebrane.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#odebranie-uprawnie%C5%84">Odbieranie uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code CredentialsManage}, {@code VatUeManage}, {@code SubunitManage}.
     * <p>
     * Endpoint: DELETE /permissions/common/grants/{permissionId}
     *
     * @param permissionId Id uprawnienia. (required)
     * @param accessToken  Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OperationResponse
     */
    OperationResponse revokeCommonPermission(String permissionId, String accessToken) throws ApiException;

    /**
     * Odebranie uprawnień podmiotowych
     * <p>
     * Metoda pozwala na odebranie uprawnienia podmiotowego o wskazanym identyfikatorze. Wymagane jest wcześniejsze odczytanie uprawnień w celu uzyskania identyfikatora uprawnienia, które ma zostać odebrane.
     * <p>
     * Więcej informacji: <a href="https://github.com/CIRFMF/ksef-api/blob/main/uprawnienia.md#odebranie-uprawnie%C5%84-podmiotowych">Odbieranie uprawnień</a>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane uprawnienie</b>: {@code CredentialsManage}.
     * <p>
     * Endpoint: DELETE /permissions/authorizations/grants/{permissionId}
     *
     * @param permissionId Id uprawnienia. (required)
     * @param accessToken  Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return OperationResponse
     */
    OperationResponse revokeAuthorizationsPermission(String permissionId, String accessToken) throws ApiException;

    /**
     * Sprawdzenie statusu zgody na wystawianie faktur z załącznikiem
     * <p>
     * Sprawdzenie czy obecny kontekst posiada zgodę na wystawianie faktur z załącznikiem.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code CredentialsManage}, {@code CredentialsRead}.
     * <p>
     * Endpoint: GET /permissions/attachments/status
     *
     * @param accessToken - token sesyjny
     * @return PermissionAttachmentStatusResponse
     */
    PermissionAttachmentStatusResponse checkPermissionAttachmentInvoiceStatus(String accessToken) throws ApiException;

    /**
     * Wygenerowanie nowego tokena
     * <p>
     * Zwraca token, który może być użyty do uwierzytelniania się w KSeF.
     * <p>
     * Token może być generowany tylko w kontekście NIP lub identyfikatora wewnętrznego. Jest zwracany tylko raz. Zaczyna być aktywny w momencie gdy jego status zmieni się na {@code Active}.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /tokens
     *
     * @param ksefTokenRequest Treść żądania — patrz opis pól klasy {@link KsefTokenRequest}.
     * @param accessToken      Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return GenerateTokenResponse
     * @deprecated Użyj {@link #generateKsefTokenRev2}. Koniec wsparcia: 2027-09-30.
     */
    @Deprecated(since = "2.10.0")
    GenerateTokenResponse generateKsefToken(KsefTokenRequest ksefTokenRequest, String accessToken) throws ApiException;

    /**
     * Pobranie listy wygenerowanych tokenów
     * <p>
     * Zwraca listę metadanych tokenów. Zakres wyników zależy od sposobu uwierzytelnienia oraz uprawnień podmiotu wywołującego.
     * <p>
     * Jeżeli podmiot posiada uprawnienie <b>CredentialsManage</b> lub <b>CredentialsRead</b>, usługa zwraca wszystkie tokeny wygenerowane w danym kontekście niezależnie od metody uwierzytelnienia.
     * <p>
     * Jeżeli podmiot nie posiada żadnego z powyższych uprawnień, zakres wyników jest ograniczony: Dla podmiotu uwierzytelnionego tokenem zwracany jest wyłącznie token użyty do uwierzytelnienia. Dla pozostałych metod uwierzytelnienia zwracane są tokeny, których autorem jest wywołujący podmiot – z uwzględnieniem powiązania NIP–PESEL.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * dateCreated (Desc)
     * <p>
     * Endpoint: GET /tokens
     *
     * @param statuses             Status tokenów do zwrócenia. W przypadku braku parametru zwracane są wszystkie tokeny. Parametr można przekazać wielokrotnie.
     * @param description          Umożliwia filtrowanie tokenów po opisie. Wartość parametru jest wyszukiwana w opisie tokena (operacja nie rozróżnia wielkości liter). Należy podać co najmniej 3 znaki.
     * @param authorIdentifier     Umożliwia filtrowanie tokenów po ich twórcy. Wartość parametru jest wyszukiwana w identyfikatorze (operacja nie rozróżnia wielkości liter). Należy podać co najmniej 3 znaki.
     * @param authorIdentifierType Umożliwia filtrowanie tokenów po ich twórcy. Wartość parametru określa typ identyfikatora w którym będzie wyszukiwany ciąg znaków przekazany w parametrze `authorIdentifier`.
     *                             | Wartość | Opis |
     *                             | --- | --- |
     *                             | Nip | NIP. |
     *                             | Pesel | PESEL. |
     *                             | Fingerprint | Odcisk palca certyfikatu. |
     * @param continuationToken    Token służący do pobrania kolejnej strony wyników. (optional)
     * @param pageSize             Rozmiar strony wyników. (optional, default to 10)
     * @param accessToken          Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return QueryTokensResponse
     * @deprecated Użyj {@link #queryKsefTokensRev2}. Koniec wsparcia: 2027-09-30.
     */
    @Deprecated(since = "2.10.0")
    QueryTokensResponse queryKsefTokens(List<AuthenticationTokenStatus> statuses, String description, String authorIdentifier, AuthorTokenIdentifier.IdentifierType authorIdentifierType, String continuationToken, Integer pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie statusu tokena
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: GET /tokens/{referenceNumber}
     *
     * @param referenceNumber Numer referencyjny tokena. (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return AuthenticationToken
     * @deprecated Użyj {@link #getKsefTokenRev2}. Koniec wsparcia: 2027-09-30.
     */
    @Deprecated(since = "2.10.0")
    AuthenticationToken getKsefToken(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Unieważnienie tokena
     * <p>
     * Unieważnia token o podanym numerze referencyjnym. Zakres tokenów dostępnych do unieważnienia zależy od sposobu uwierzytelnienia oraz uprawnień podmiotu wywołującego.
     * <p>
     * Jeżeli podmiot posiada uprawnienie <b>CredentialsManage</b>, może unieważnić dowolny aktywny token w danym kontekście niezależnie od metody uwierzytelnienia.
     * <p>
     * Jeżeli podmiot nie posiada powyższego uprawnienia, zakres unieważnienia jest ograniczony: Dla podmiotu uwierzytelnionego tokenem możliwe jest unieważnienie wyłącznie tokena użytego do uwierzytelnienia. Dla pozostałych metod uwierzytelnienia podmiot może unieważnić tokeny, których jest autorem – z uwzględnieniem powiązania NIP–PESEL.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: DELETE /tokens/{referenceNumber}
     *
     * @param referenceNumber Numer referencyjny tokena do unieważeniania. (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * Kody błędów: 21409 (token nie istnieje), 26004 (status nie pozwala na odwołanie).
     */
    void revokeKsefToken(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie certyfikatów
     * <p>
     * Zwraca informacje o kluczach publicznych używanych do szyfrowania danych przesyłanych do systemu KSeF.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: GET /security/public-key-certificates
     *
     * @return {@code List<PublicKeyCertificate>}
     */
    List<PublicKeyCertificate> retrievePublicKeyCertificate() throws ApiException;

    /**
     * Pobranie listy sesji
     * <p>
     * Zwraca listę sesji spełniających podane kryteria wyszukiwania.
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code Introspection}/{@code EnforcementOperations} – pozwala pobrać wszystkie sesje w bieżącym kontekście uwierzytelnienia {@code (ContextIdentifier)}. {@code InvoiceWrite} – pozwala pobrać wyłącznie sesje utworzone przez podmiot uwierzytelniający, czyli podmiot inicjujący uwierzytelnienie.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * dateCreated (Desc)
     * <p>
     * Endpoint: GET /sessions
     *
     * @param request           enkapsulowane wszystkie pola requesta
     * @param pageSize          page size
     * @param continuationToken continuation token
     * @param accessToken       Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return SessionsQueryResponse
     */
    SessionsQueryResponse getSessions(SessionsQueryRequest request, Integer pageSize, String continuationToken, String accessToken) throws ApiException;

    /**
     * Pobranie listy aktywnych sesji
     * <p>
     * Zwraca listę aktywnych sesji uwierzytelnienia.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * startDate (Desc)
     * <p>
     * Endpoint: GET /auth/sessions
     *
     * @param pageSize          Rozmiar strony wyników.
     * @param continuationToken Token służący do pobrania kolejnej strony wyników.
     * @param accessToken       Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return AuthenticationListResponse
     * @deprecated Użyj {@link #getActiveSessionsRev2}. Koniec wsparcia: 2027-06-15.
     */
    @Deprecated(since = "2.10.0")
    AuthenticationListResponse getActiveSessions(Integer pageSize, String continuationToken, String accessToken) throws ApiException;

    /**
     * Unieważnienie aktualnej sesji uwierzytelnienia
     * <p>
     * Unieważnia sesję powiązaną z tokenem użytym do wywołania tej operacji.
     * <p>
     * Unieważnienie sesji sprawia, że powiązany z nią refresh token przestaje działać i nie można już za jego pomocą uzyskać kolejnych access tokenów. <b>Aktywne access tokeny działają do czasu minięcia ich termin ważności.</b>
     * <p>
     * Sposób uwierzytelnienia: {@code RefreshToken} lub {@code AccessToken}.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: DELETE /auth/sessions/current
     *
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void revokeCurrentSession(String accessToken) throws ApiException;

    /**
     * Unieważnienie sesji uwierzytelnienia
     * <p>
     * Unieważnia sesję o podanym numerze referencyjnym.
     * <p>
     * Unieważnienie sesji sprawia, że powiązany z nią refresh token przestaje działać i nie można już za jego pomocą uzyskać kolejnych access tokenów. <b>Aktywne access tokeny działają do czasu minięcia ich termin ważności.</b>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: DELETE /auth/sessions/{referenceNumber}
     *
     * @param referenceNumber Numer referencyjny sesji uwierzytelnienia. (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void revokeSession(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie listy dostawców usług Peppol
     * <p>
     * Zwraca listę dostawców usług Peppol zarejestrowanych w systemie.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * dateCreated (Desc) id (Asc)
     * <p>
     * Endpoint: GET /peppol/query
     *
     * @param pageOffset - Index strony wyników (domyślnie 0)
     * @param pageSize   - Ilość elementów na stronie (domyślnie 10)
     * @return PeppolProvidersListResponse
     */
    PeppolProvidersListResponse getPeppolProvidersList(int pageOffset, int pageSize) throws ApiException;

    /**
     * Pobranie limitów dla bieżącego kontekstu
     * <p>
     * Zwraca wartości aktualnie obowiązujących limitów dla bieżącego kontekstu.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: GET /limits/context
     *
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return GetContextLimitResponse
     */
    GetContextLimitResponse getContextSessionLimit(String accessToken) throws ApiException;

    /**
     * Pobranie limitów dla bieżącego podmiotu
     * <p>
     * Zwraca wartości aktualnie obowiązujących limitów dla bieżącego podmiotu.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: GET /limits/subject
     *
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return GetSubjectLimitResponse
     */
    GetSubjectLimitResponse getSubjectCertificateLimit(String accessToken) throws ApiException;

    /**
     * Zmiana limitów sesji dla bieżącego kontekstu
     * <p>
     * Zmienia wartości aktualnie obowiązujących limitów sesji dla bieżącego kontekstu. <b>Tylko na środowiskach testowych.</b>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/limits/context/session
     *
     * @param changeContextLimitRequest Treść żądania — patrz opis pól klasy {@link ChangeContextLimitRequest}.
     * @param accessToken               Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void changeContextLimitTest(ChangeContextLimitRequest changeContextLimitRequest, String accessToken) throws ApiException;

    /**
     * Zmiana limitów API dla bieżącego kontekstu na wartości produkcyjne
     * <p>
     * Zmienia wartości aktualnie obowiązujących limitów żądań przesyłanych do API dla bieżącego kontekstu na wartości takie jakie będą na środowisku produkcyjnym. <b>Tylko na środowiskach testowych.</b>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/rate-limits/production
     *
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void restoreProductionRateLimitsAsync(String accessToken) throws ApiException;

    /**
     * Zablokowanie kontekstu
     * <p>
     * Blokuje możliwość uwierzytelniania dla wskazanego kontekstu. Uwierzytelnianie zakończy się błędem 480.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/context/block
     *
     * @param contextIdentifier Treść żądania — patrz opis pól klasy {@link TestDataContextIdentifier}.
     * @param accessToken       Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void blockContext(TestDataContextIdentifier contextIdentifier, String accessToken) throws ApiException;

    /**
     * Odblokowanie kontekstu
     * <p>
     * Odblokowuje możliwość uwierzytelniania dla wskazanego kontekstu.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/context/unblock
     *
     * @param contextIdentifier Treść żądania — patrz opis pól klasy {@link TestDataContextIdentifier}.
     * @param accessToken       Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void unblockContext(TestDataContextIdentifier contextIdentifier, String accessToken) throws ApiException;

    /**
     * Zmiana limitów API dla bieżącego kontekstu
     * <p>
     * Zmienia wartości aktualnie obowiązujących limitów żądań przesyłanych do API dla bieżącego kontekstu. <b>Tylko na środowiskach testowych.</b>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/rate-limits
     *
     * @param setRateLimitsRequest Treść żądania — patrz opis pól klasy {@link SetRateLimitsRequest}.
     * @param accessToken          Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void setRateLimits(SetRateLimitsRequest setRateLimitsRequest, String accessToken) throws ApiException;

    /**
     * Przywrócenie domyślnych wartości limitów API dla bieżącego kontekstu
     * <p>
     * Przywraca wartości aktualnie obowiązujących limitów żądań przesyłanych do API dla bieżącego kontekstu do wartości domyślnych. <b>Tylko na środowiskach testowych.</b>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: DELETE /testdata/rate-limits
     *
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void restoreRateLimits(String accessToken) throws ApiException;

    /**
     * Zmiana limitów certyfikatów dla bieżącego podmiotu
     * <p>
     * Zmienia wartości aktualnie obowiązujących limitów certyfikatów dla bieżącego podmiotu. <b>Tylko na środowiskach testowych.</b>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/limits/subject/certificate
     *
     * @param changeSubjectCertificateLimitRequest Treść żądania — patrz opis pól klasy {@link ChangeSubjectCertificateLimitRequest}.
     * @param accessToken                          Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void changeSubjectLimitTest(ChangeSubjectCertificateLimitRequest changeSubjectCertificateLimitRequest, String accessToken) throws ApiException;

    /**
     * Przywrócenie domyślnych wartości limitów sesji dla bieżącego kontekstu
     * <p>
     * Przywraca wartości aktualnie obowiązujących limitów sesji dla bieżącego kontekstu do wartości domyślnych. <b>Tylko na środowiskach testowych.</b>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: DELETE /testdata/limits/context/session
     *
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void resetContextLimitTest(String accessToken) throws ApiException;

    /**
     * Aktualizacja certyfikatu
     * <p>
     * Aktualizuje dane wskazanego certyfikatu KSeF uwierzytelnionego podmiotu. <b>Tylko na środowiskach testowych.</b>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: PUT /testdata/certificates/{certificateSerialNumber}
     *
     * @param serialNumber Numer seryjny certyfikatu (w formacie szesnastkowym).
     * @param request      Treść żądania — patrz opis pól klasy {@link TestDataUpdateCertificateRequest}.
     * @param accessToken  Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void updateCertificate(String serialNumber, TestDataUpdateCertificateRequest request, String accessToken) throws ApiException;

    /**
     * Przywrócenie domyślnych wartości limitów certyfikatów dla bieżącego podmiotu
     * <p>
     * Przywraca wartości aktualnie obowiązujących limitów certyfikatów dla bieżącego podmiotu do wartości domyślnych. <b>Tylko na środowiskach testowych.</b>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: DELETE /testdata/limits/subject/certificate
     *
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void resetSubjectCertificateLimit(String accessToken) throws ApiException;

    /**
     * Utworzenie podmiotu
     * <p>
     * Tworzenie nowego podmiotu testowego. W przypadku grupy VAT i JST istnieje możliwość stworzenia jednostek podrzędnych. W wyniku takiego działania w systemie powstanie powiązanie między tymi podmiotami.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/subject
     *
     * @param testDataSubjectCreateRequest Treść żądania — patrz opis pól klasy {@link TestDataSubjectCreateRequest}.
     */
    void createTestSubject(TestDataSubjectCreateRequest testDataSubjectCreateRequest) throws ApiException;

    /**
     * Usunięcie podmiotu
     * <p>
     * Usuwanie podmiotu testowego. W przypadku grupy VAT i JST usunięte zostaną również jednostki podrzędne.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/subject/remove
     *
     * @param testDataSubjectRemoveRequest Treść żądania — patrz opis pól klasy {@link TestDataSubjectRemoveRequest}.
     */
    void removeTestSubject(TestDataSubjectRemoveRequest testDataSubjectRemoveRequest) throws ApiException;

    /**
     * Utworzenie osoby fizycznej
     * <p>
     * Tworzenie nowej osoby fizycznej, której system nadaje uprawnienia właścicielskie. Można również określić, czy osoba ta jest komornikiem – wówczas otrzyma odpowiednie uprawnienie egzekucyjne.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/person
     *
     * @param testDataPersonCreateRequest Treść żądania — patrz opis pól klasy {@link TestDataPersonCreateRequest}.
     */
    void createTestPerson(TestDataPersonCreateRequest testDataPersonCreateRequest) throws ApiException;

    /**
     * Usunięcie osoby fizycznej
     * <p>
     * Usuwanie testowej osoby fizycznej. System automatycznie odbierze jej wszystkie uprawnienia.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/person/remove
     *
     * @param testDataPersonRemoveRequest Treść żądania — patrz opis pól klasy {@link TestDataPersonRemoveRequest}.
     */
    void removeTestPerson(TestDataPersonRemoveRequest testDataPersonRemoveRequest) throws ApiException;

    /**
     * Nadanie uprawnień testowemu podmiotowi/osobie fizycznej
     * <p>
     * Nadawanie uprawnień testowemu podmiotowi lub osobie fizycznej, a także w ich kontekście.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/permissions
     *
     * @param testDataPermissionRequest Treść żądania — patrz opis pól klasy {@link TestDataPermissionRequest}.
     */
    void addTestPermission(TestDataPermissionRequest testDataPermissionRequest) throws ApiException;

    /**
     * Odebranie uprawnień testowemu podmiotowi/osobie fizycznej
     * <p>
     * Odbieranie uprawnień nadanych testowemu podmiotowi lub osobie fizycznej, a także w ich kontekście.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/permissions/revoke
     *
     * @param testDataPermissionRemoveRequest Treść żądania — patrz opis pól klasy {@link TestDataPermissionRemoveRequest}.
     */
    void removeTestPermission(TestDataPermissionRemoveRequest testDataPermissionRemoveRequest) throws ApiException;

    /**
     * Umożliwienie wysyłania faktur z załącznikiem
     * <p>
     * Dodaje możliwość wysyłania faktur z załącznikiem przez wskazany podmiot
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/attachment
     *
     * @param testDataAttachmentRequest Treść żądania — patrz opis pól klasy {@link TestDataAttachmentRequest}.
     */
    void addAttachmentPermissionTest(TestDataAttachmentRequest testDataAttachmentRequest) throws ApiException;

    /**
     * Odebranie możliwości wysyłania faktur z załącznikiem
     * <p>
     * Odbiera możliwość wysyłania faktur z załącznikiem przez wskazany podmiot
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/attachment/revoke
     *
     * @param testDataAttachmentRemoveRequest Treść żądania — patrz opis pól klasy {@link TestDataAttachmentRemoveRequest}.
     */
    void removeAttachmentPermissionTest(TestDataAttachmentRemoveRequest testDataAttachmentRemoveRequest) throws ApiException;

    /**
     * Pobranie aktualnie obowiązujących limitów API
     * <p>
     * Zwraca wartości aktualnie obowiązujących limitów ilości żądań przesyłanych do API.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     * <p>
     * Endpoint: GET /rate-limits
     *
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return GetRateLimitResponse
     */
    GetRateLimitResponse getRateLimit(String accessToken) throws ApiException;

    /**
     * Wysyłka pojedyńczego partu
     *
     * @param part         (required)
     * @param responsePart (required)
     * @param errors       (required)
     */
    void singleBatchPartSendingProcess(BatchPartSendingInfo part, PackagePartSignatureInitResponseType responsePart, List<String> errors);

    /**
     * Wysyłka strumieniowa pojedyńczego partu
     *
     * @param part         (required)
     * @param responsePart (required)
     * @param errors       (required)
     */
    void singleBatchPartSendingProcessByStream(BatchPartStreamSendingInfo part, PackagePartSignatureInitResponseType responsePart, List<String> errors);

    /**
     * Pobiera pojedynczą część paczki eksportu z URL.
     *
     * @param part - Część paczki do pobrania.
     * @return Tablica bajtów zawierająca pobraną część.
     */
    byte[] downloadPackagePart(InvoicePackagePart part);

    /**
     * Generowanie identyfikatora zbiorczego
     * <p>
     * Generuje identyfikator zbiorczy dla przekazanej listy numerów KSeF faktur wystawionych przez tego samego sprzedawcę.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceRead}, {@code InvoiceWrite}, {@code CollectiveIdentifierManage}.
     * <p>
     * Endpoint: POST /collective-identifiers
     *
     * @param request     Treść żądania — patrz opis pól klasy {@link GenerateCollectiveIdentifierRequest}.
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return GenerateCollectiveIdentifierResponse
     */
    GenerateCollectiveIdentifierResponse generateCollectiveIdentifier(GenerateCollectiveIdentifierRequest request, String accessToken) throws ApiException;

    /**
     * Pobranie listy identyfikatorów zbiorczych powiązanych z kontekstem
     * <p>
     * Zwraca listę identyfikatorów zbiorczych wygenerowanych w kontekście. Dla kontekstu typu NIP zwracane są również identyfikatory zbiorcze, dla których podmiot występuje w roli Podmiotu 1 na fakturze.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * dateCreated (Desc) collectiveIdentifierNumber (Desc)
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceRead}, {@code InvoiceWrite}, {@code CollectiveIdentifierManage}.
     * <p>
     * Endpoint: POST /collective-identifiers/query
     *
     * @param request           Treść żądania — patrz opis pól klasy {@link CollectiveIdentifiersQueryRequest}.
     * @param accessToken       Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @param continuationToken Token służący do pobrania kolejnej strony wyników.
     * @param pageSize          Rozmiar strony wyników.
     * @return CollectiveIdentifiersQueryResponse
     */
    CollectiveIdentifiersQueryResponse queryCollectiveIdentifiers(CollectiveIdentifiersQueryRequest request, String accessToken, String continuationToken, Integer pageSize) throws ApiException;

    /**
     * Pobranie listy identyfikatorów zbiorczych po numerze KSeF
     * <p>
     * Zwraca listę identyfikatorów zbiorczych związanych z podanym numerem KSeF.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * dateCreated (Desc) collectiveIdentifierNumber (Desc)
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceRead}, {@code InvoiceWrite}, {@code CollectiveIdentifierManage}.
     * <p>
     * Endpoint: GET /collective-identifiers/ksef/{ksefNumber}
     *
     * @param ksefNumber        Numer KSeF faktury.
     * @param accessToken       Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @param continuationToken Token służący do pobrania kolejnej strony wyników.
     * @param pageSize          Rozmiar strony wyników.
     * @return CollectiveIdentifiersByKsefNumberQueryResponse
     */
    CollectiveIdentifiersByKsefNumberQueryResponse getCollectiveIdentifiersByKsefNumber(String ksefNumber, String accessToken, String continuationToken, Integer pageSize) throws ApiException;

    /**
     * Pobranie listy faktur wchodzących w skład identyfikatora zbiorczego
     * <p>
     * Zwraca listę numerów KSeF faktur wchodzących w skład identyfikatora zbiorczego.
     * <p>
     * Informacje o opisie, kwocie i walucie płatności są zwracane wyłącznie podmiotowi, który utworzył identyfikator zbiorczy, lub podmiotowi występującemu w roli na danej fakturze.
     * <p>
     * Jeżeli opis, kwota i waluta płatności zostały określone podczas tworzenia identyfikatora zbiorczego, a podmiot nie ma dostępu do tych informacji, pola dotyczące opisu, kwoty i waluty płatności nie są zwracane, a pole &lt;b&gt;detailsHidden&lt;/b&gt; przyjmuje wartość &lt;b&gt;true&lt;/b&gt;.
     * <p>
     * Jeżeli opis, kwota i waluta płatności nie zostały określone podczas tworzenia identyfikatora zbiorczego, ich wartości pozostają puste, a pole &lt;b&gt;detailsHidden&lt;/b&gt; przyjmuje wartość &lt;b&gt;false&lt;/b&gt;.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka powoduje zwracanie błędów w formacie <b>Problem Details</b> ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * ksefNumber (Desc)
     *
     * <b>Wymagane jedno z uprawnień</b>: {@code InvoiceRead}, {@code InvoiceWrite}, {@code CollectiveIdentifierManage}.
     * <p>
     * Endpoint: POST /collective-identifiers/invoices
     *
     * @param request           Treść żądania — patrz opis pól klasy {@link CollectiveIdentifierInvoicesQueryRequest}.
     * @param accessToken       Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @param continuationToken Token służący do pobrania kolejnej strony wyników.
     * @param pageSize          Rozmiar strony wyników.
     * @return CollectiveIdentifierInvoicesQueryResponse
     */
    CollectiveIdentifierInvoicesQueryResponse getCollectiveIdentifierInvoices(CollectiveIdentifierInvoicesQueryRequest request, String accessToken, String continuationToken, Integer pageSize) throws ApiException;

    /**
     * Wygenerowanie nowego tokena o określonym okresie ważności (rev2)
     * <p>
     * Zwraca token, który może być użyty do uwierzytelniania w KSeF.
     * Token jest zwracany tylko raz i może być generowany wyłącznie
     * w kontekście NIP lub identyfikatora wewnętrznego.
     * Do uwierzytelniania można go użyć dopiero po uzyskaniu statusu {@code Active}.
     * <p>
     * Okres ważności tokena określają właściwości {@code validFrom} i {@code validTo}:
     * <ul>
     *     <li>{@code validFrom} może przypadać najpóźniej 60 dni po zainicjowaniu
     *     generowania tokena. Jeśli nie zostanie podana, przyjmuje wartość
     *     odpowiadającą momentowi inicjacji.</li>
     *     <li>{@code validTo} może przypadać najpóźniej 365 dni po {@code validFrom}.
     *     Jeśli nie zostanie podana, okres ważności wynosi 90 dni od {@code validFrom}.</li>
     * </ul>
     * <p>
     * Jeśli okres ważności jeszcze się nie rozpoczął, token, który został zatwierdzony
     * lub nie wymaga zatwierdzenia, ma status {@code NotYetActive}.
     * Każdy token ma niezależny okres ważności. Wygaśnięcie lub unieważnienie
     * tokena użytego do uwierzytelnienia sesji nie wpływa na ważność nowego tokena.
     * <p>
     * Pierwszy token można wygenerować wyłącznie po uwierzytelnieniu za pomocą
     * Węzła Krajowego lub podpisu w formacie XAdES akceptowanego w procesie
     * uwierzytelniania w KSeF. Kolejne tokeny można generować również
     * w sesji uwierzytelnionej tokenem KSeF.
     * <p>
     * Token wygenerowany po uwierzytelnieniu za pomocą Węzła Krajowego
     * lub podpisu XAdES nie wymaga zatwierdzenia.
     * Token wygenerowany w sesji uwierzytelnionej tokenem KSeF otrzymuje
     * status {@code AwaitingApproval} i przed użyciem musi zostać zatwierdzony
     * osobnym endpointem, po uwierzytelnieniu za pomocą Węzła Krajowego
     * lub podpisu XAdES.
     * Na zatwierdzenie przewidziano 24 godziny od nadania statusu
     * {@code AwaitingApproval}. Po tym czasie token przechodzi w status
     * {@code ApprovalExpired} i nie może już zostać zatwierdzony.
     * <p>
     * Maksymalna liczba tokenów w kontekście to 100. Do limitu wliczają się
     * tokeny w statusach {@code Active}, {@code NotYetActive}, {@code Pending}
     * i {@code AwaitingApproval}, niezależnie od autora i rewizji endpointu,
     * za pomocą której zostały wygenerowane.
     * Próba wygenerowania tokena ponad limit kończy się błędem.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka
     * powoduje zwracanie błędów w formacie <b>Problem Details</b>
     * ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /tokens/rev2
     *
     * @param request     Treść żądania — patrz opis pól klasy {@link GenerateTokenRequestRev2}.
     * @param accessToken Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return GenerateTokenResponseRev2
     */
    GenerateTokenResponseRev2 generateKsefTokenRev2(GenerateTokenRequestRev2 request, String accessToken) throws ApiException;

    /**
     * Pobranie listy wygenerowanych tokenów (rev2)
     * <p>
     * Zwraca listę metadanych tokenów. Zakres wyników zależy od sposobu
     * uwierzytelnienia oraz uprawnień podmiotu wywołującego.
     * <p>
     * Jeżeli podmiot posiada uprawnienie <b>CredentialsManage</b>
     * lub <b>CredentialsRead</b>, usługa zwraca wszystkie tokeny wygenerowane
     * w danym kontekście niezależnie od metody uwierzytelnienia.
     * <p>
     * Jeżeli podmiot nie posiada żadnego z powyższych uprawnień,
     * zakres wyników jest ograniczony:
     * <ul>
     *     <li>Dla podmiotu uwierzytelnionego tokenem zwracany jest wyłącznie
     *     token użyty do uwierzytelnienia.</li>
     *     <li>Dla pozostałych metod uwierzytelnienia zwracane są tokeny,
     *     których autorem jest wywołujący podmiot – z uwzględnieniem
     *     powiązania NIP–PESEL.</li>
     * </ul>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka
     * powoduje zwracanie błędów w formacie <b>Problem Details</b>
     * ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * dateCreated (Desc)
     * <p>
     * Endpoint: GET /tokens/rev2
     *
     * @param statuses             Status tokenów do zwrócenia.
     *                             W przypadku braku parametru zwracane są wszystkie tokeny.
     *                             Parametr można przekazać wielokrotnie.
     *                             <ul>
     *                                 <li>{@code Pending} - token został utworzony, ale jest jeszcze
     *                                 w trakcie aktywacji i nadawania uprawnień.</li>
     *                                 <li>{@code Active} - token jest aktywny i może być
     *                                 wykorzystywany do uwierzytelniania.</li>
     *                                 <li>{@code Revoking} - token jest w trakcie unieważniania
     *                                 i nie może już być wykorzystywany do uwierzytelniania.</li>
     *                                 <li>{@code Revoked} - token został unieważniony
     *                                 i nie może być wykorzystywany do uwierzytelniania.</li>
     *                                 <li>{@code Failed} - nie udało się aktywować tokena.
     *                                 Należy wygenerować nowy token.</li>
     *                                 <li>{@code NotYetActive} - token został wygenerowany poprawnie,
     *                                 natomiast termin jego ważności jeszcze się nie rozpoczął.</li>
     *                                 <li>{@code AwaitingApproval} - token został wygenerowany
     *                                 za pomocą tokena KSeF i oczekuje na zatwierdzenie.</li>
     *                                 <li>{@code ApprovalExpired} - upłynął czas na zatwierdzenie
     *                                 (24 godziny od nadania statusu {@code AwaitingApproval}).
     *                                 Token nie może już zostać zatwierdzony ani być wykorzystywany
     *                                 do uwierzytelniania. Należy wygenerować nowy token.</li>
     *                                 <li>{@code Expired} - termin ważności tokena upłynął.</li>
     *                             </ul>
     * @param description          Umożliwia filtrowanie tokenów po opisie.
     *                             Wartość parametru jest wyszukiwana w opisie tokena
     *                             (operacja nie rozróżnia wielkości liter).
     *                             Należy podać co najmniej 3 znaki.
     * @param authorIdentifier     Umożliwia filtrowanie tokenów po ich twórcy.
     *                             Wartość parametru jest wyszukiwana w identyfikatorze
     *                             (operacja nie rozróżnia wielkości liter).
     *                             Należy podać co najmniej 3 znaki.
     * @param authorIdentifierType Umożliwia filtrowanie tokenów po ich twórcy.
     *                             Wartość parametru określa typ identyfikatora,
     *                             w którym będzie wyszukiwany ciąg znaków przekazany
     *                             w parametrze {@code authorIdentifier}.
     *                             <ul>
     *                                 <li>{@code Nip} - NIP.</li>
     *                                 <li>{@code Pesel} - PESEL.</li>
     *                                 <li>{@code Fingerprint} - odcisk palca certyfikatu.</li>
     *                             </ul>
     * @param validFrom            Umożliwia filtrowanie tokenów po dacie rozpoczęcia
     *                             okresu ważności. Zwracane są tokeny, których
     *                             {@code validFrom} przypada w tym samym momencie
     *                             lub później niż wskazana data. (optional)
     * @param validTo              Umożliwia filtrowanie tokenów po dacie zakończenia
     *                             okresu ważności. Zwracane są tokeny, których
     *                             {@code validTo} przypada w tym samym momencie
     *                             lub wcześniej niż wskazana data. (optional)
     * @param continuationToken    Token służący do pobrania kolejnej strony wyników. (optional)
     * @param pageSize             Rozmiar strony wyników. Minimum: 10, maksimum: 100.
     *                             (optional, default to 10)
     * @param accessToken          Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return QueryTokensResponseRev2
     */
    QueryTokensResponseRev2 queryKsefTokensRev2(List<TokenStatusFilterRev2> statuses, String description, String authorIdentifier, TokenAuthorIdentifierTypeFilterRev2 authorIdentifierType, OffsetDateTime validFrom, OffsetDateTime validTo, String continuationToken, Integer pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie statusu tokena (rev2)
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka
     * powoduje zwracanie błędów w formacie <b>Problem Details</b>
     * ({@code application/problem+json}).
     * <p>
     * Endpoint: GET /tokens/rev2/{referenceNumber}
     *
     * @param referenceNumber Numer referencyjny tokena KSeF. (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return TokenStatusResponseRev2
     */
    TokenStatusResponseRev2 getKsefTokenRev2(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Zatwierdzenie tokena
     * <p>
     * Zatwierdza token w statusie {@code AwaitingApproval} wskazany numerem
     * referencyjnym. Zatwierdzenia wymaga wyłącznie token, którego generowanie
     * zainicjowano w {@code rev2} po uwierzytelnieniu tokenem KSeF.
     * Do czasu zatwierdzenia token nie może być użyty do uwierzytelnienia.
     * Tokeny wygenerowane po uwierzytelnieniu inną metodą lub przez
     * dotychczasowe endpointy nie wymagają zatwierdzenia.
     * <p>
     * Na zatwierdzenie tokena przewidziano 24 godziny od momentu nadania
     * statusu {@code AwaitingApproval}. Po upływie tego czasu token automatycznie
     * przechodzi w status {@code ApprovalExpired} i nie może już zostać
     * zatwierdzony ani użyty do uwierzytelnienia.
     * Uzyskanie nowego tokena wymaga ponownego zainicjowania generowania.
     * <p>
     * Token może zatwierdzić:
     * <ul>
     *     <li>Podmiot posiadający uprawnienia właścicielskie ({@code Owner}).</li>
     *     <li>Podmiot z uprawnieniem {@code CredentialsManage}.</li>
     *     <li>Właściciel tokena, jeśli posiada wszystkie uprawnienia
     *     przewidziane dla tego tokena.</li>
     * </ul>
     * <p>
     * Właścicielem i autorem tokena jest podmiot, który zainicjował jego
     * generowanie, wskazany w {@code authorIdentifier}.
     * Zatwierdzenie tokena przez inny podmiot nie zmienia jego autora.
     * Przy zatwierdzaniu jako właściciel tożsamość zatwierdzającego
     * musi być zgodna z typem i wartością {@code authorIdentifier}.
     * <p>
     * Zatwierdzenie tokena innego podmiotu wymaga uprawnień właścicielskich
     * ({@code Owner}) lub uprawnienia {@code CredentialsManage} w danym kontekście.
     * <p>
     * Zatwierdzenie wymaga uwierzytelnienia za pomocą Węzła Krajowego
     * lub podpisu w formacie XAdES akceptowanego w procesie uwierzytelniania w KSeF.
     * <p>
     * Po zatwierdzeniu token przechodzi ze statusu {@code AwaitingApproval}
     * do {@code Active} albo {@code NotYetActive}, zależnie od tego,
     * czy rozpoczął się jego okres ważności.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka
     * powoduje zwracanie błędów w formacie <b>Problem Details</b>
     * ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /tokens/{referenceNumber}/approve
     *
     * @param referenceNumber Numer referencyjny tokena KSeF. (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void approveKsefToken(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Wygaszenie terminu zatwierdzenia tokena
     * <p>
     * Przenosi wskazany token KSeF w bieżącym kontekście ze statusu
     * {@code AwaitingApproval} do statusu {@code ApprovalExpired},
     * symulując upływ czasu przewidzianego na jego zatwierdzenie.
     * <p>
     * <b>Tylko na środowiskach testowych.</b>
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka
     * powoduje zwracanie błędów w formacie <b>Problem Details</b>
     * ({@code application/problem+json}).
     * <p>
     * Endpoint: POST /testdata/tokens/{referenceNumber}/expire-approval
     *
     * @param referenceNumber Numer referencyjny tokena KSeF. (required)
     * @param accessToken     Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     */
    void expireKsefTokenApproval(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie statusu uwierzytelniania (rev2)
     * <p>
     * Sprawdza bieżący status operacji uwierzytelniania dla podanego tokena.
     * <p>
     * Sposób uwierzytelnienia: {@code AuthenticationToken} otrzymany
     * przy rozpoczęciu operacji uwierzytelniania.
     * Operacja jest dostępna przez 7 dni.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka
     * powoduje zwracanie błędów w formacie <b>Problem Details</b>
     * ({@code application/problem+json}).
     * <p>
     * Endpoint: GET /auth/rev2/{referenceNumber}
     *
     * @param referenceNumber     Numer referencyjny tokena otrzymanego
     *                            przy inicjalizacji operacji uwierzytelniania. (required)
     * @param authenticationToken Token uwierzytelniający otrzymany przy rozpoczęciu
     *                            operacji uwierzytelniania, przekazywany
     *                            w nagłówku Authorization jako Bearer.
     * @return AuthenticationOperationStatusResponseRev2
     */
    AuthenticationOperationStatusResponseRev2 getAuthStatusRev2(String referenceNumber, String authenticationToken) throws ApiException;

    /**
     * Pobranie listy aktywnych sesji (rev2)
     * <p>
     * Zwraca listę aktywnych sesji uwierzytelnienia.
     *
     * <b>Headers:</b>
     * <p>
     * {@code X-Error-Format: problem-details} - ustawienie tego nagłówka
     * powoduje zwracanie błędów w formacie <b>Problem Details</b>
     * ({@code application/problem+json}).
     *
     * <b>Sortowanie:</b>
     * <p>
     * startDate (Desc)
     * <p>
     * Endpoint: GET /auth/sessions/rev2
     *
     * @param pageSize          Rozmiar strony wyników. Minimum: 10, maksimum: 100.
     *                          (optional, default to 10)
     * @param continuationToken Token służący do pobrania kolejnej strony wyników. (optional)
     * @param accessToken       Token dostępowy (JWT) przekazywany w nagłówku Authorization jako Bearer.
     * @return AuthenticationListResponseRev2
     */
    AuthenticationListResponseRev2 getActiveSessionsRev2(Integer pageSize, String continuationToken, String accessToken) throws ApiException;


    /**
     * Pobranie danych do wniosku certyfikacyjnego dla wskazanego kontekstu.
     * Zwraca dane do CSR PKCS#10 na podstawie certyfikatu użytego do uwierzytelnienia.
     * Nieuprawniony kontekst powoduje błąd 25012.
     * <p>
     * Endpoint: GET /certificates/enrollments/data
     *
     * @param accessToken Token dostępowy (JWT).
     * @param contextIdentifierType Typ identyfikatora kontekstu.
     * @param contextIdentifierValue Wartość identyfikatora kontekstu.
     * @return CertificateEnrollmentsInfoResponse
     * @throws ApiException Błąd wywołania API.
     */
    CertificateEnrollmentsInfoResponse getCertificateEnrollmentInfo(String accessToken, CertificateContextIdentifierType contextIdentifierType, String contextIdentifierValue) throws ApiException;


    /**
     * Tworzy identyfikator wewnętrzny dla kontekstu NIP. Wymagane Owner lub SubunitManage.
     * <p>
     * Endpoint: POST /internal-ids
     *
     * @param request Identyfikator i nazwa jednostki.
     * @param accessToken Token dostępowy (JWT).
     * @throws ApiException Błąd wywołania API.
     */
    void createInternalId(CreateInternalIdRequest request, String accessToken) throws ApiException;


    /**
     * Aktualizuje nazwę jednostki identyfikatora wewnętrznego. Wymagane Owner lub SubunitManage.
     * <p>
     * Endpoint: POST /internal-ids/{internalId}
     *
     * @param internalId Identyfikator wewnętrzny.
     * @param request Nowa nazwa jednostki.
     * @param accessToken Token dostępowy (JWT).
     * @throws ApiException Błąd wywołania API.
     */
    void updateInternalId(String internalId, UpdateInternalIdRequest request, String accessToken) throws ApiException;


    /**
     * Zwraca listę identyfikatorów wewnętrznych kontekstu NIP, filtrowaną po id i name.
     * Sortowanie: id (Asc). Wymagane Owner lub SubunitManage.
     * <p>
     * Endpoint: POST /internal-ids/query
     *
     * @param request Kryteria wyszukiwania.
     * @param continuationToken Token kolejnej strony (opcjonalny), nagłówek x-continuation-token.
     * @param pageSize Rozmiar strony (10–100, domyślnie 10).
     * @param accessToken Token dostępowy (JWT).
     * @return QueryInternalIdsResponse
     * @throws ApiException Błąd wywołania API.
     */
    QueryInternalIdsResponse queryInternalIds(QueryInternalIdsRequest request, String continuationToken, Integer pageSize, String accessToken) throws ApiException;


    /**
     * Zwraca limit tokenów i liczbę tokenów, które można jeszcze wygenerować.
     * Do limitu wliczają się Active, NotYetActive, Pending i AwaitingApproval.
     * Wymagane CredentialsManage lub CredentialsRead.
     * <p>
     * Endpoint: GET /tokens/limits
     *
     * @param accessToken Token dostępowy (JWT).
     * @return KsefTokenLimitsResponse
     * @throws ApiException Błąd wywołania API.
     */
    KsefTokenLimitsResponse getKsefTokenLimits(String accessToken) throws ApiException;

}
