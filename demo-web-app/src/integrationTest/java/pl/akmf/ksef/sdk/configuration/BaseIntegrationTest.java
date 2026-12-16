package pl.akmf.ksef.sdk.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.junit.jupiter.Testcontainers;
import pl.akmf.ksef.sdk.TestClientApplication;
import pl.akmf.ksef.sdk.api.DefaultKsefClient;
import pl.akmf.ksef.sdk.api.builders.auth.AuthTokenRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.auth.AuthTokenRequestSerializer;
import pl.akmf.ksef.sdk.client.interfaces.CertificateService;
import pl.akmf.ksef.sdk.client.interfaces.CryptographyService;
import pl.akmf.ksef.sdk.client.interfaces.QrCodeService;
import pl.akmf.ksef.sdk.client.interfaces.SignatureService;
import pl.akmf.ksef.sdk.client.interfaces.VerificationLinkService;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.auth.AuthOperationStatusResponse;
import pl.akmf.ksef.sdk.client.model.auth.EncryptionMethod;
import pl.akmf.ksef.sdk.client.model.auth.SignatureResponse;
import pl.akmf.ksef.sdk.client.model.certificate.SelfSignedCertificate;
import pl.akmf.ksef.sdk.client.model.xml.AuthTokenRequest;
import pl.akmf.ksef.sdk.client.model.xml.SubjectIdentifierTypeEnum;
import pl.akmf.ksef.sdk.util.ExampleApiProperties;

import pl.akmf.ksef.sdk.utls.ResourceUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static pl.akmf.ksef.sdk.utls.AuthTestUtils.isAuthProcessReady;

@Testcontainers
@SpringBootTest(
        classes = {TestClientApplication.class, IntegrationConfig.class},
        webEnvironment = RANDOM_PORT
)
@ContextConfiguration(classes = IntegrationConfig.class)
@EnableAutoConfiguration
public abstract class BaseIntegrationTest {

    // Maksymalny czas oczekiwania na zakończenie procesu uwierzytelnienia (wspólny dla wszystkich metod auth*)
    private static final int AUTH_TIMEOUT_SECONDS = 30;

    @LocalServerPort
    protected int port;

    @Autowired
    protected CryptographyService cryptographyService;

    @Autowired
    protected WireMockServer wireMock;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected ExampleApiProperties exampleApiProperties;

    @Autowired
    protected CertificateService certificateService;

    @Autowired
    protected QrCodeService qrCodeService;

    @Autowired
    protected SignatureService signatureService;

    @Autowired
    protected VerificationLinkService verificationLinkService;

    @Autowired
    protected DefaultKsefClient ksefClient;

    @BeforeEach
    public void prepare() {
        wireMock.start();
    }

    @AfterEach
    void clear() {
        wireMock.stop();
    }

    protected AuthTokensPair authWithCustomNip(String context, String subject) throws ApiException, JAXBException, IOException {
        return authWithCustomNip(context, subject, EncryptionMethod.RSA);
    }

    protected AuthTokensPair authWithCustomPesel(String context, String pesel) throws ApiException, JAXBException, IOException {
        return authWithCustomPesel(context, pesel, EncryptionMethod.RSA);
    }

    protected AuthTokensPair authWithCustomNip(String context, String subject, EncryptionMethod encryptionMethod) throws ApiException, JAXBException, IOException {
        AuthTokenRequest authTokenRequest = new AuthTokenRequestBuilder()
                .withChallenge(newAuthChallenge())
                .withContextNip(context)
                .withSubjectType(SubjectIdentifierTypeEnum.CERTIFICATE_SUBJECT)
                .build();

        SelfSignedCertificate cert = certificateService.getCompanySeal("Kowalski sp. z o.o", "VATPL-" + subject,
                "Kowalski", encryptionMethod);

        return authenticate(authTokenRequest, cert);
    }

    protected AuthTokensPair authWithCustomNip(AuthTokenRequestBuilder authTokenRequestBuilder, SelfSignedCertificate cert) throws ApiException, JAXBException, IOException {
        AuthTokenRequest authTokenRequest = authTokenRequestBuilder
                .withChallenge(newAuthChallenge())
                .build();

        return authenticate(authTokenRequest, cert);
    }

    protected AuthTokensPair authWithCustomPesel(String context, String pesel, EncryptionMethod encryptionMethod) throws ApiException, JAXBException, IOException {
        AuthTokenRequest authTokenRequest = new AuthTokenRequestBuilder()
                .withChallenge(newAuthChallenge())
                .withContextNip(context)
                .withSubjectType(SubjectIdentifierTypeEnum.CERTIFICATE_SUBJECT)
                .build();

        SelfSignedCertificate cert = certificateService.getPersonalCertificate("M", "B", "PNOPL", pesel, "M B", encryptionMethod);

        return authenticate(authTokenRequest, cert);
    }

    protected AuthTokensPair authAsPeppolProvider(String peppolId) throws ApiException, JAXBException,
            IOException {
        AuthTokenRequest authTokenRequest = new AuthTokenRequestBuilder()
                .withChallenge(newAuthChallenge())
                .withPeppolId(peppolId)
                .withSubjectType(SubjectIdentifierTypeEnum.CERTIFICATE_SUBJECT)
                .build();

        SelfSignedCertificate cert = certificateService.getCompanySeal("Kowalski sp. z o.o", peppolId, peppolId);

        return authenticate(authTokenRequest, cert);
    }

    protected AuthTokensPair authAsInternalId(String internalId, String identifierValue) throws ApiException, JAXBException,
            IOException {
        AuthTokenRequest authTokenRequest = new AuthTokenRequestBuilder()
                .withChallenge(newAuthChallenge())
                .withInternalId(internalId)
                .withSubjectType(SubjectIdentifierTypeEnum.CERTIFICATE_SUBJECT)
                .build();

        SelfSignedCertificate cert = certificateService.getPersonalCertificate("A", "R", identifierValue.length() == 11 ? "PNOPL" : "TINPL", identifierValue, "A R");

        return authenticate(authTokenRequest, cert);
    }

    protected AuthTokensPair authWithSealAsInternalId(String internalId, String nip)
            throws ApiException, JAXBException, IOException {
        AuthTokenRequest request = new AuthTokenRequestBuilder()
                .withChallenge(newAuthChallenge())
                .withInternalId(internalId)
                .withSubjectType(SubjectIdentifierTypeEnum.CERTIFICATE_SUBJECT)
                .build();
        SelfSignedCertificate cert = certificateService.getCompanySeal("Kowalski sp. z o.o",
                "VATPL-" + nip, "Kowalski", EncryptionMethod.RSA);
        return authenticate(request, cert);
    }

    private String newAuthChallenge() throws ApiException {
        return ksefClient.getAuthChallenge().getChallenge();
    }

    /**
     * Wspólna część uwierzytelnienia: serializuje i podpisuje żądanie, wysyła je, czeka na zakończenie procesu
     * i wymienia token uwierzytelniający na parę tokenów dostępowych.
     */
    private AuthTokensPair authenticate(AuthTokenRequest authTokenRequest, SelfSignedCertificate cert) throws ApiException, JAXBException, IOException {
        String xml = AuthTokenRequestSerializer.authTokenRequestSerializer(authTokenRequest);

        String signedXml = signatureService.sign(xml.getBytes(StandardCharsets.UTF_8), cert.certificate(), cert.getPrivateKey());

        SignatureResponse submitAuthTokenResponse = ksefClient.submitAuthTokenRequest(signedXml, false);

        //Czekanie na zakończenie procesu
        await().pollDelay(Duration.ZERO)
                .atMost(AUTH_TIMEOUT_SECONDS, SECONDS)
                .pollInterval(1, SECONDS)
                .until(() -> isAuthProcessReady(ksefClient, submitAuthTokenResponse.getReferenceNumber(), submitAuthTokenResponse.getAuthenticationToken().getToken()));

        AuthOperationStatusResponse tokenResponse = ksefClient.redeemToken(submitAuthTokenResponse.getAuthenticationToken().getToken());

        return new AuthTokensPair(tokenResponse.getAccessToken().getToken(), tokenResponse.getRefreshToken().getToken());
    }

    protected byte[] readBytesFromPath(String path) throws IOException {
        return ResourceUtils.readBytesFromPath(path);
    }

    public record AuthTokensPair(String accessToken, String refreshToken) {

    }
}
