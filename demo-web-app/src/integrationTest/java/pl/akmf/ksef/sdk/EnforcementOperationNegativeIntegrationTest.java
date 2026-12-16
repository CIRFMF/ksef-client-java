package pl.akmf.ksef.sdk;

import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.permission.PermissionStatusInfo;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryPersonPermissionsResponse;
import pl.akmf.ksef.sdk.configuration.BaseIntegrationTest;
import pl.akmf.ksef.sdk.util.IdentifierGeneratorUtils;

import java.io.IOException;
import java.time.Duration;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.grantEnforcementOperationsPermission;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.searchGrantedPermission;

class EnforcementOperationNegativeIntegrationTest extends BaseIntegrationTest {

    @Test
    void grantEnforcementOperationAsCourtBailiffE2E() throws JAXBException, IOException, ApiException {
        //zwykły kontekst NIP (brak roli EnforcementAuthority lub CourtBailiff)
        String contextNip = IdentifierGeneratorUtils.generateRandomNIP();
        String authorizedNip = IdentifierGeneratorUtils.generateRandomNIP();

        String accessToken = authWithCustomNip(contextNip, contextNip).accessToken();

        //próba nadania uprawnienia EnforcementOperations
        String operationNumber = grantEnforcementOperationsPermission(ksefClient, authorizedNip, accessToken);

        // Odczytywanie statusu operacji aż będzie różny od 200 (niepowodzenie)
        await().pollDelay(Duration.ZERO)
                .atMost(50, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isGrantProcessPermissionFinish(operationNumber, accessToken));

        // Potwierdzenie, że uprawnienie nie zostało nadane (nie występuje w wyszukiwaniu)
        QueryPersonPermissionsResponse queryRevokeResponse = searchGrantedPermission(ksefClient, authorizedNip, accessToken);
        Assertions.assertTrue(queryRevokeResponse.getPermissions().isEmpty());
    }

    private Boolean isGrantProcessPermissionFinish(String grantReferenceNumber, String accessToken) throws ApiException {
        PermissionStatusInfo status = ksefClient.permissionOperationStatus(grantReferenceNumber, accessToken);
        return status.getStatus().getCode() == 430;
    }

}
