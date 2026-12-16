package pl.akmf.ksef.sdk;

import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.akmf.ksef.sdk.api.builders.permission.person.PersonPermissionsQueryRequestBuilder;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.permission.search.PersonPermission;
import pl.akmf.ksef.sdk.client.model.permission.search.PersonPermissionQueryType;
import pl.akmf.ksef.sdk.client.model.permission.search.PersonPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryPersonPermissionsResponse;
import pl.akmf.ksef.sdk.configuration.BaseIntegrationTest;
import pl.akmf.ksef.sdk.util.IdentifierGeneratorUtils;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.grantEntityInvoicePermissions;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.isOperationFinished;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.revokeCommonPermission;

class EntityPermissionIntegrationTest extends BaseIntegrationTest {

    private static final String DESCRIPTION = "E2E test grant";

    @Test
    void entityPermissionE2EIntegrationTest() throws JAXBException, IOException, ApiException {
        String contextNip = IdentifierGeneratorUtils.generateRandomNIP();
        String subjectNip = IdentifierGeneratorUtils.generateRandomNIP();
        String accessToken = authWithCustomNip(contextNip, contextNip).accessToken();

        String grantReferenceNumber = grantEntityInvoicePermissions(ksefClient, DESCRIPTION, subjectNip, accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> isOperationFinished(ksefClient, grantReferenceNumber, accessToken));

        List<String> permission = searchPermission(2, accessToken);

        permission.forEach(e -> {
            String revokeReferenceNumber = revokeCommonPermission(ksefClient, e, accessToken);

            await().pollDelay(Duration.ZERO)
                    .atMost(30, SECONDS)
                    .pollInterval(2, SECONDS)
                    .until(() -> isOperationFinished(ksefClient, revokeReferenceNumber, accessToken));
        });

        searchPermission(0, accessToken);
    }

    private List<String> searchPermission(int expectedRolesAmount, String accessToken) throws ApiException {
        PersonPermissionsQueryRequest request = new PersonPermissionsQueryRequestBuilder()
                .withQueryType(PersonPermissionQueryType.PERMISSION_GRANTED_IN_CURRENT_CONTEXT)
                .build();

        QueryPersonPermissionsResponse response = ksefClient.searchGrantedPersonPermissions(request, 0, 10, accessToken);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(expectedRolesAmount, response.getPermissions().size());

        return response.getPermissions()
                .stream()
                .map(PersonPermission::getId)
                .toList();
    }

}
