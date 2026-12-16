package pl.akmf.ksef.sdk;

import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.akmf.ksef.sdk.api.builders.auth.AuthTokenRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.auth.AuthTokenRequestSerializer;
import pl.akmf.ksef.sdk.api.builders.certificate.CertificateMetadataListRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.certificate.CertificateRevokeRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.certificate.SendCertificateEnrollmentRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.internalid.CreateInternalIdRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.permission.person.GrantPersonPermissionsRequestBuilder;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.auth.SignatureResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateContextIdentifierType;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentStatusResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentsInfoResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateInfo;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateLimitsResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateListRequest;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateListResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateMetadataListResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateRevocationReason;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateRevokeRequest;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateType;
import pl.akmf.ksef.sdk.client.model.certificate.CsrResult;
import pl.akmf.ksef.sdk.client.model.certificate.QueryCertificatesRequest;
import pl.akmf.ksef.sdk.client.model.certificate.SendCertificateEnrollmentRequest;
import pl.akmf.ksef.sdk.client.model.exceptions.BadRequestApiError;
import pl.akmf.ksef.sdk.client.model.exceptions.BadRequestApiException;
import pl.akmf.ksef.sdk.client.model.exceptions.BadRequestProblemDetails;
import pl.akmf.ksef.sdk.client.model.permission.OperationResponse;
import pl.akmf.ksef.sdk.client.model.permission.person.GrantPersonPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionPersonById;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionSubjectDetails;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionSubjectDetailsType;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionType;
import pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionsSubjectIdentifier;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataUpdateCertificateRequest;
import pl.akmf.ksef.sdk.client.model.xml.SubjectIdentifierTypeEnum;
import pl.akmf.ksef.sdk.configuration.BaseIntegrationTest;
import pl.akmf.ksef.sdk.util.IdentifierGeneratorUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static pl.akmf.ksef.sdk.utls.CertificateTestUtils.getEnrolmentInfo;
import static pl.akmf.ksef.sdk.utls.CertificateTestUtils.getEnrolmentStatus;
import static pl.akmf.ksef.sdk.utls.CertificateTestUtils.isEnrolmentStatusReady;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.isOperationFinished;

class CertificateIntegrationTest extends BaseIntegrationTest {

    @Test
    void certificateE2EIntegrationTest() throws JAXBException, IOException, ApiException {
        String ownerNip = IdentifierGeneratorUtils.generateRandomNIP();
        String delegateNip = IdentifierGeneratorUtils.generateRandomNIP();

        //login as owner
        String accessToken = authWithCustomNip(ownerNip, ownerNip).accessToken();

        //grant credential to delegate
        String grantReferenceNumber = grantPermission(delegateNip, accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(15, SECONDS)
                .pollInterval(1, SECONDS)
                .until(() -> isOperationFinished(ksefClient, grantReferenceNumber, accessToken));

        //login as delegate in owner context
        String delegateAccessToken = authWithCustomNip(ownerNip, delegateNip).accessToken();

        //check certificate limit
        getCertificateLimit(delegateAccessToken);

        //get enrollment info
        CertificateEnrollmentsInfoResponse enrollmentInfo = getEnrolmentInfo(ksefClient, delegateAccessToken);

        //generate certificate
        String referenceNumber = sendEnrollment(enrollmentInfo, delegateAccessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> isEnrolmentStatusReady(ksefClient, referenceNumber, delegateAccessToken));

        CertificateEnrollmentStatusResponse enrolmentStatus = getEnrolmentStatus(ksefClient, referenceNumber, delegateAccessToken);

        //retrieve certificate
        getCertificateList(enrolmentStatus.getCertificateSerialNumber(), delegateAccessToken);

        //revoke certificate
        revokeCertificate(enrolmentStatus.getCertificateSerialNumber(), delegateAccessToken);

        //get certificate
        getMedataCertificateList(enrolmentStatus.getCertificateSerialNumber(), delegateAccessToken);
    }


    // Weryfikuje, że PUT /testdata/certificates/{serialNumber} pozwala zaktualizować datę ważności certyfikatu.
    // Kroki:
    // 1) Wystawienie certyfikatu (enrollment)
    // 2) Odczytanie oryginalnej daty ważności z metadanych
    // 3) Aktualizacja daty ważności na wcześniejszą (test-data, tylko środowiska testowe)
    // 4) Weryfikacja, że metadane certyfikatu odzwierciedlają nową datę ważności
    // 5) Sprzątanie: unieważnienie certyfikatu
    @Test
    void updateCertificate_ChangesValidTo() throws JAXBException, IOException, ApiException {
        String ownerNip = IdentifierGeneratorUtils.generateRandomNIP();
        String accessToken = authWithCustomNip(ownerNip, ownerNip).accessToken();

        CertificateEnrollmentsInfoResponse enrollmentInfo = getEnrolmentInfo(ksefClient, accessToken);
        CsrResult csr = cryptographyService.generateCsrWithEcdsa(enrollmentInfo);

        String certificateName = "UpdateCertificate Test" + UUID.randomUUID();

        String referenceNumber = sendEnrollment(certificateName, csr, accessToken);
        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> isEnrolmentStatusReady(ksefClient, referenceNumber, accessToken));

        CertificateEnrollmentStatusResponse enrolmentStatus = getEnrolmentStatus(ksefClient, referenceNumber, accessToken);
        String serialNumber = enrolmentStatus.getCertificateSerialNumber();
        Assertions.assertNotNull(serialNumber);

        QueryCertificatesRequest request = new CertificateMetadataListRequestBuilder()
                .withCertificateSerialNumber(serialNumber)
                .build();
        CertificateMetadataListResponse originalMetadata = ksefClient.getCertificateMetadataList(request, 20, 0, accessToken);
        Assertions.assertNotNull(originalMetadata.getCertificates());
        Optional<CertificateInfo> certificateInfo = originalMetadata.getCertificates().stream()
                .filter(c -> serialNumber.equals(c.getCertificateSerialNumber()))
                .findFirst();
        Assertions.assertTrue(certificateInfo.isPresent());

        OffsetDateTime originalValidTo = certificateInfo.get().getValidTo();
        OffsetDateTime newValidTo = originalValidTo.minusDays(1);

        ksefClient.updateCertificate(
                serialNumber,
                new TestDataUpdateCertificateRequest(newValidTo),
                accessToken);

        CertificateMetadataListResponse updatedMetadata = ksefClient.getCertificateMetadataList(request, 20, 0, accessToken);
        Assertions.assertNotNull(updatedMetadata.getCertificates());
        Optional<CertificateInfo> updatedCertificateInfo = updatedMetadata.getCertificates().stream()
                .filter(c -> serialNumber.equals(c.getCertificateSerialNumber()))
                .findFirst();
        Assertions.assertTrue(updatedCertificateInfo.isPresent());
        Assertions.assertEquals(updatedCertificateInfo.get().getValidTo().toLocalDateTime(), newValidTo.toLocalDateTime());

        revokeCertificate(serialNumber, accessToken);
    }

    @Test
    void shouldEnrollCertificateRestrictedToNip() throws Exception {
        String nip = IdentifierGeneratorUtils.generateRandomNIP();
        String accessToken = authWithCustomNip(nip, nip).accessToken();
        var enrollmentInfo = ksefClient.getCertificateEnrollmentInfo(accessToken,
                CertificateContextIdentifierType.NIP, nip);

        Assertions.assertEquals("nip-" + nip, enrollmentInfo.getOrganizationalUnitName());
        CsrResult csr = cryptographyService.generateCsrWithEcdsa(enrollmentInfo);

        String reference = sendEnrollment("Kontekst " + UUID.randomUUID(), csr, accessToken);
        await().atMost(30, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> isEnrolmentStatusReady(ksefClient, reference, accessToken));

        String serial = getEnrolmentStatus(ksefClient, reference, accessToken).getCertificateSerialNumber();

        try {
            var request = new CertificateMetadataListRequestBuilder()
                    .withCertificateSerialNumber(serial)
                    .withContextIdentifier(CertificateContextIdentifierType.NIP, nip.substring(0, 5))
                    .build();
            var result = ksefClient.getCertificateMetadataList(request, 10, 0, accessToken);

            var certificate = result.getCertificates().stream()
                    .filter(item -> serial.equals(item.getCertificateSerialNumber()))
                    .findFirst()
                    .orElseThrow();
            Assertions.assertNotNull(certificate.getContextIdentifier());
            Assertions.assertEquals(CertificateContextIdentifierType.NIP, certificate.getContextIdentifier().getType());
            Assertions.assertEquals(nip, certificate.getContextIdentifier().getValue());
        } finally {
            revokeCertificate(serial, accessToken);
        }
    }

    @Test
    void shouldEnrollCertificateRestrictedToInternalId() throws Exception {
        String nip = IdentifierGeneratorUtils.generateRandomNIP();
        String access = authWithCustomNip(nip, nip).accessToken();
        String internalId = createInternalId(nip, access);
        verifyRestrictedEnrollment(access, CertificateContextIdentifierType.INTERNAL_ID,
                internalId, "internalid-" + internalId);
    }

    @Test
    void shouldEnrollCertificateRestrictedToPeppolId() throws Exception {
        String peppolId = IdentifierGeneratorUtils.generatePeppolId();
        String access = authAsPeppolProvider(peppolId).accessToken();
        verifyRestrictedEnrollment(access, CertificateContextIdentifierType.PEPPOL_ID,
                peppolId, "peppolid-" + peppolId);
    }

    @Test
    void shouldAuthenticateWithCertificateOnlyInAllowedContext() throws Exception {
        String nip = IdentifierGeneratorUtils.generateRandomNIP();
        String access = authWithCustomNip(nip, nip).accessToken();
        String internalId = createInternalId(nip, access);

        // Pieczęć bez ograniczenia ma dostęp do obu kontekstów tego samego podmiotu.
        String baselineAccess = authWithSealAsInternalId(internalId, nip).accessToken();
        ksefClient.revokeCurrentSession(baselineAccess);

        var info = ksefClient.getCertificateEnrollmentInfo(access, CertificateContextIdentifierType.NIP, nip);
        CsrResult csr = cryptographyService.generateCsrWithEcdsa(info);
        String serial = enrollAndAwait(csr, access);
        try {
            byte[] der = ksefClient.getCertificateList(new CertificateListRequest(List.of(serial)), access)
                    .getCertificates().getFirst().getCertificate();
            X509Certificate certificate = (X509Certificate) CertificateFactory.getInstance("X.509")
                    .generateCertificate(new ByteArrayInputStream(der));

            SignatureResponse allowed = submitRestrictedAuthentication(new AuthTokenRequestBuilder().withContextNip(nip), certificate, csr);
            Assertions.assertEquals(200, awaitAuthenticationStatus(allowed));
            var tokens = ksefClient.redeemToken(allowed.getAuthenticationToken().getToken());
            Assertions.assertNotNull(tokens.getAccessToken().getToken());

            ksefClient.revokeCurrentSession(tokens.getAccessToken().getToken());

            // Ten sam certyfikat i klucz nie mogą zostać użyte w innym kontekście.
            SignatureResponse denied;
            try {
                denied = submitRestrictedAuthentication(new AuthTokenRequestBuilder().withInternalId(internalId), certificate, csr);
            } catch (ApiException exception) {
                assertApiError(exception, 21117);
                return;
            }
            int status = awaitAuthenticationStatus(denied);
            Assertions.assertTrue(status == 415 || status == 460,
                    "Oczekiwano odmowy uwierzytelnienia, otrzymano: " + status);
        } finally {
            revokeCertificate(serial, access);
        }
    }

    @Test
    void shouldRejectEnrollmentDataForUnauthorizedContext() throws Exception {
        String nip = IdentifierGeneratorUtils.generateRandomNIP();
        String access = authWithCustomNip(nip, nip).accessToken();
        String otherNip = differentNip(nip);
        assertApiError(Assertions.assertThrows(ApiException.class,
                () -> ksefClient.getCertificateEnrollmentInfo(access,
                        CertificateContextIdentifierType.NIP, otherNip)), 25012);
    }

    @Test
    void shouldRejectEnrollmentForUnauthorizedContext() throws Exception {
        String nip = IdentifierGeneratorUtils.generateRandomNIP();
        String access = authWithCustomNip(nip, nip).accessToken();
        var info = ksefClient.getCertificateEnrollmentInfo(access);
        // Celowo omijamy pobieranie danych CSR dla niedozwolonego kontekstu.
        info.setOrganizationalUnitName("nip-" + differentNip(nip));
        assertEnrollmentError(info, CertificateType.AUTHENTICATION, access, 25013);
    }

    @Test
    void shouldRejectEnrollmentWithInvalidContextIdentifier() throws Exception {
        String nip = IdentifierGeneratorUtils.generateRandomNIP();
        String access = authWithCustomNip(nip, nip).accessToken();
        var info = ksefClient.getCertificateEnrollmentInfo(access);
        info.setOrganizationalUnitName("nip-invalid");
        assertEnrollmentError(info, CertificateType.AUTHENTICATION, access, 25016);
    }

    @Test
    void shouldRejectOfflineCertificateRestrictedToPeppolId() throws Exception {
        String peppolId = IdentifierGeneratorUtils.generatePeppolId();
        String access = authAsPeppolProvider(peppolId).accessToken();
        var info = ksefClient.getCertificateEnrollmentInfo(access,
                CertificateContextIdentifierType.PEPPOL_ID, peppolId);
        assertEnrollmentError(info, CertificateType.OFFLINE, access, 25014);
    }

    private String createInternalId(String nip, String access) throws ApiException {
        String internalId = IdentifierGeneratorUtils.generateInternalIdentifier(nip);
        ksefClient.createInternalId(new CreateInternalIdRequestBuilder()
                .withId(internalId).withName("Jednostka certyfikatu").build(), access);
        return internalId;
    }

    private void verifyRestrictedEnrollment(String access, CertificateContextIdentifierType type,
                                            String value, String expectedOu) throws Exception {
        var info = ksefClient.getCertificateEnrollmentInfo(access, type, value);
        Assertions.assertEquals(expectedOu, info.getOrganizationalUnitName());
        String serial = enrollAndAwait(cryptographyService.generateCsrWithEcdsa(info), access);
        try {
            var request = new CertificateMetadataListRequestBuilder()
                    .withCertificateSerialNumber(serial)
                    .withContextIdentifier(type, value).build();
            var certificate = ksefClient.getCertificateMetadataList(request, 10, 0, access)
                    .getCertificates().stream()
                    .filter(item -> serial.equals(item.getCertificateSerialNumber()))
                    .findFirst().orElseThrow();
            Assertions.assertNotNull(certificate.getContextIdentifier());
            Assertions.assertEquals(type, certificate.getContextIdentifier().getType());
            Assertions.assertEquals(value, certificate.getContextIdentifier().getValue());
        } finally {
            revokeCertificate(serial, access);
        }
    }

    private String enrollAndAwait(CsrResult csr, String access) throws ApiException {
        String reference = sendEnrollment("Kontekst " + UUID.randomUUID(), csr, access);
        await().atMost(30, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> isEnrolmentStatusReady(ksefClient, reference, access));

        String serial = getEnrolmentStatus(ksefClient, reference, access).getCertificateSerialNumber();
        Assertions.assertNotNull(serial);
        return serial;
    }

    private SignatureResponse submitRestrictedAuthentication(AuthTokenRequestBuilder builder,
                                                             X509Certificate certificate,
                                                             CsrResult csr) throws Exception {
        var request = builder.withChallenge(ksefClient.getAuthChallenge().getChallenge())
                .withSubjectType(SubjectIdentifierTypeEnum.CERTIFICATE_SUBJECT)
                .build();
        String xml = AuthTokenRequestSerializer.authTokenRequestSerializer(request);
        String signed = signatureService.sign(xml.getBytes(StandardCharsets.UTF_8), certificate,
                cryptographyService.parseEcdsaPrivateKeyFromPem(csr.privateKey()));
        return ksefClient.submitAuthTokenRequest(signed, false);
    }

    private int awaitAuthenticationStatus(SignatureResponse response) throws ApiException {
        String reference = response.getReferenceNumber();
        String token = response.getAuthenticationToken().getToken();
        await().atMost(30, SECONDS)
                .pollInterval(1, SECONDS)
                .until(() -> ksefClient.getAuthStatusRev2(reference, token).getStatus().getCode() != 100);
        return ksefClient.getAuthStatusRev2(reference, token).getStatus().getCode();
    }

    private void assertEnrollmentError(CertificateEnrollmentsInfoResponse info, CertificateType type,
                                       String access, int expectedCode) {
        CsrResult csr = cryptographyService.generateCsrWithEcdsa(info);
        var request = new SendCertificateEnrollmentRequestBuilder()
                .withCertificateName("Negatywny " + UUID.randomUUID())
                .withCertificateType(type)
                .withCsr(csr.csr())
                .build();
        assertApiError(Assertions.assertThrows(ApiException.class,
                () -> ksefClient.sendCertificateEnrollment(request, access)), expectedCode);
    }

    private void assertApiError(ApiException exception, int expectedCode) {
        Assertions.assertEquals(400, exception.getCode());

        BadRequestApiException badRequestApiException = (BadRequestApiException) exception;
        Assertions.assertNotNull(badRequestApiException);
        BadRequestProblemDetails badRequestProblemDetails = badRequestApiException.getBadRequestProblemDetails();
        Assertions.assertNotNull(badRequestProblemDetails);
        Assertions.assertEquals("Bad Request", badRequestProblemDetails.getTitle());
        Assertions.assertEquals(400, badRequestProblemDetails.getStatus());
        Assertions.assertEquals("Żądanie jest nieprawidłowe.", badRequestProblemDetails.getDetail());
        Assertions.assertNotNull(badRequestProblemDetails.getInstance());
        Assertions.assertNotNull(badRequestProblemDetails.getTraceId());
        Assertions.assertNotNull(badRequestProblemDetails.getTimestamp());
        List<BadRequestApiError> errors = badRequestProblemDetails.getErrors();
        Assertions.assertEquals(1, errors.size());
        Assertions.assertEquals(expectedCode, errors.get(0).getCode());
    }

    private String differentNip(String nip) {
        String other;
        do {
            other = IdentifierGeneratorUtils.generateRandomNIP();
        } while (nip.equals(other));
        return other;
    }

    private String grantPermission(String nipValue, String accessToken) throws ApiException {
        GrantPersonPermissionsRequest request = new GrantPersonPermissionsRequestBuilder()
                .withSubjectIdentifier(new PersonPermissionsSubjectIdentifier(PersonPermissionsSubjectIdentifier.IdentifierType.NIP, nipValue))
                .withPermissions(List.of(PersonPermissionType.CREDENTIALSMANAGE))
                .withDescription("e2e test")
                .withSubjectDetails(
                        new PersonPermissionSubjectDetails(PersonPermissionSubjectDetailsType.PERSON_BY_IDENTIFIER,
                                new PersonPermissionPersonById("Anna", "Testowa"),
                                null,
                                null
                        )
                )
                .build();

        OperationResponse response = ksefClient.grantsPermissionPerson(request, accessToken);
        Assertions.assertNotNull(response);
        return response.getReferenceNumber();
    }

    private void getMedataCertificateList(String certificateSerialNumber, String accessToken) throws ApiException {
        QueryCertificatesRequest request = new CertificateMetadataListRequestBuilder()
                .build();

        CertificateMetadataListResponse response = ksefClient.getCertificateMetadataList(request, 10, 0, accessToken);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getCertificates().getFirst().getCertificateSerialNumber(), certificateSerialNumber);
    }

    private void revokeCertificate(String serialNumber, String accessToken) throws ApiException {
        CertificateRevokeRequest request = new CertificateRevokeRequestBuilder()
                .withRevocationReason(CertificateRevocationReason.KEYCOMPROMISE)
                .build();

        ksefClient.revokeCertificate(request, serialNumber, accessToken);
    }

    private void getCertificateList(String certificateSerialNumber, String accessToken) throws ApiException {
        CertificateListResponse certificateResponse =
                ksefClient.getCertificateList(new CertificateListRequest(List.of(certificateSerialNumber)), accessToken);

        Assertions.assertNotNull(certificateResponse);
        Assertions.assertEquals(1, certificateResponse.getCertificates().size());
    }

    private String sendEnrollment(CertificateEnrollmentsInfoResponse enrollmentInfo, String accessToken) throws ApiException {
        CsrResult csr = cryptographyService.generateCsrWithRsa(enrollmentInfo);
        return sendEnrollment("certificate", csr, accessToken);
    }

    private String sendEnrollment(String certificateName, CsrResult csr, String accessToken) throws ApiException {
        SendCertificateEnrollmentRequest request = new SendCertificateEnrollmentRequestBuilder()
                .withValidFrom(OffsetDateTime.now().toString())
                .withCsr(csr.csr())
                .withCertificateName(certificateName)
                .withCertificateType(CertificateType.AUTHENTICATION)
                .build();

        CertificateEnrollmentResponse response = ksefClient.sendCertificateEnrollment(request, accessToken);
        Assertions.assertNotNull(response);

        return response.getReferenceNumber();
    }

    private void getCertificateLimit(String accessToken) throws ApiException {
        CertificateLimitsResponse response = ksefClient.getCertificateLimits(accessToken);

        Assertions.assertNotNull(response);
        Assertions.assertTrue(response.getCanRequest());
    }
}
