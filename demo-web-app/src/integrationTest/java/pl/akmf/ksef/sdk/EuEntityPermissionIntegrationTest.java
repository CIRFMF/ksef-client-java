package pl.akmf.ksef.sdk;

import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.akmf.ksef.sdk.api.builders.permission.euentity.EuEntityPermissionsQueryRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.permission.euentity.GrantEUEntityPermissionsRequestBuilder;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.permission.OperationResponse;
import pl.akmf.ksef.sdk.client.model.permission.euentity.ContextIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.euentity.EuEntityPermissionsGrantRequest;
import pl.akmf.ksef.sdk.client.model.permission.euentity.PermissionsEuEntityDetails;
import pl.akmf.ksef.sdk.client.model.permission.euentity.PermissionsEuEntityEntityByFp;
import pl.akmf.ksef.sdk.client.model.permission.euentity.PermissionsEuEntitySubjectDetails;
import pl.akmf.ksef.sdk.client.model.permission.euentity.PermissionsEuEntitySubjectDetailsType;
import pl.akmf.ksef.sdk.client.model.permission.euentity.SubjectIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.search.EuEntityPermission;
import pl.akmf.ksef.sdk.client.model.permission.search.EuEntityPermissionsQueryPermissionType;
import pl.akmf.ksef.sdk.client.model.permission.search.EuEntityPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryEuEntityPermissionsResponse;
import pl.akmf.ksef.sdk.configuration.BaseIntegrationTest;
import pl.akmf.ksef.sdk.util.IdentifierGeneratorUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.List;
import java.util.Locale;

import static com.github.dockerjava.zerodep.shaded.org.apache.commons.codec.digest.MessageDigestAlgorithms.SHA_256;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.isOperationFinishedOrFail;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.revokeCommonPermission;

class EuEntityPermissionIntegrationTest extends BaseIntegrationTest {

    @Test
    void euEntityPermissionE2EIntegrationTest() throws JAXBException, IOException, ApiException {
        String nip = IdentifierGeneratorUtils.generateRandomNIP();
        String nipVatUe = IdentifierGeneratorUtils.getRandomNipVatEU(nip, "CZ");
        String accessToken = authWithCustomNip(nip, nip).accessToken();
        String euEntity = toSha256(IdentifierGeneratorUtils.generateRandomNIP());

        // Nadaj uprawnienia jednostce EU
        String grantReferenceNumber = grantEuEntityPermission(euEntity, nipVatUe, accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(50, SECONDS)
                .pollInterval(10, SECONDS)
                .until(() -> isOperationFinishedOrFail(ksefClient, grantReferenceNumber, accessToken));

        List<EuEntityPermission> permissions = checkPermission(euEntity, 5, accessToken);

        Assertions.assertTrue(permissions.stream()
                .anyMatch(e -> e.getPermissionScope() == EuEntityPermissionsQueryPermissionType.COLLECTIVE_IDENTIFIER_MANAGE));

        EuEntityPermission invoiceWritePermission = permissions.stream()
                .filter(e -> e.getPermissionScope() == EuEntityPermissionsQueryPermissionType.INVOICEWRITE)
                .findFirst()
                .orElseThrow();
        String revokeReferenceNumber = revokeCommonPermission(ksefClient, invoiceWritePermission.getId(), accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> isOperationFinishedOrFail(ksefClient, revokeReferenceNumber, accessToken));

        checkPermission(euEntity, 4, accessToken);
    }

    private List<EuEntityPermission> checkPermission(String subjectContext, int expectedNumberOfPermissions, String accessToken) throws ApiException {
        EuEntityPermissionsQueryRequest request = new EuEntityPermissionsQueryRequestBuilder()
                .withAuthorizedFingerprintIdentifier(subjectContext)
                .build();

        QueryEuEntityPermissionsResponse response = ksefClient.searchGrantedEuEntityPermissions(request, 0, 10, accessToken);

        Assertions.assertEquals(expectedNumberOfPermissions, response.getPermissions().size());

        return response.getPermissions();
    }

    private String grantEuEntityPermission(String euEntity, String nipVatUe, String accessToken) throws ApiException {
        EuEntityPermissionsGrantRequest request = new GrantEUEntityPermissionsRequestBuilder()
                .withSubject(new SubjectIdentifier(SubjectIdentifier.IdentifierType.FINGERPRINT, euEntity))
                .withEuEntityName("Sample Subject Name")
                .withContext(new ContextIdentifier(ContextIdentifier.IdentifierType.NIP_VAT_UE, nipVatUe))
                .withDescription("E2E EU Entity Permission Test")
                .withSubjectDetails(
                        new PermissionsEuEntitySubjectDetails(
                                PermissionsEuEntitySubjectDetailsType.EntityByFingerprint,
                                null,
                                null,
                                new PermissionsEuEntityEntityByFp("EU Admin Full Name", "EU Admin Address")
                        )
                )
                .withEuEntityDetails(
                        new PermissionsEuEntityDetails(
                                "Podmiot Testowy 2",
                                "ul. Testowa 2, 00-000 Miasto")
                )
                .build();

        OperationResponse response = ksefClient.grantsPermissionEUEntity(request, accessToken);

        Assertions.assertNotNull(response);

        return response.getReferenceNumber();
    }

    public static String toSha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance(SHA_256);
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString().toUpperCase(Locale.ROOT);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }
}
