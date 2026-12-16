package pl.akmf.ksef.sdk;

import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryPersonalGrantRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryPersonalGrantResponse;
import pl.akmf.ksef.sdk.configuration.BaseIntegrationTest;
import pl.akmf.ksef.sdk.util.IdentifierGeneratorUtils;

import java.io.IOException;
import java.time.Duration;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.grantEntityInvoicePermissions;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.isOperationFinished;

class EntityPermissionAccountingIntegrationTest extends BaseIntegrationTest {

    private static final String DESCRIPTION = "E2E test grant";

    @Test
    void shouldReturnPermissionsSearchedBySubjectInEntityContext() throws JAXBException, IOException, ApiException {
        String jdgNip = IdentifierGeneratorUtils.generateRandomNIP(); //jdg
        String otherJdgNip = IdentifierGeneratorUtils.generateRandomNIP();  //inna jdg
        String brNip = IdentifierGeneratorUtils.generateRandomNIP();   // biuro rachunkowe
        String kdpNip = IdentifierGeneratorUtils.generateRandomNIP();  // kancelaria doradztwa podatkowego

        //uwierzytelnie jdg w własnym zakresie
        String accessTokenJdg = authWithCustomNip(jdgNip, jdgNip).accessToken();

        //nadanie uprawnień biuru rachunkowego
        String brGrantInJdg = grantEntityInvoicePermissions(ksefClient, DESCRIPTION, brNip, accessTokenJdg);

        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> isOperationFinished(ksefClient, brGrantInJdg, accessTokenJdg));

        // nadanie uprawnień kancelarii doradztwa podatkowego
        String kdpGrantInJdg = grantEntityInvoicePermissions(ksefClient, DESCRIPTION, kdpNip, accessTokenJdg);

        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> isOperationFinished(ksefClient, kdpGrantInJdg, accessTokenJdg));

        // uwierzytelnienie otherJdg we własnym kontekście
        String accessTokenOtherJdg = authWithCustomNip(otherJdgNip, otherJdgNip).accessToken();

        // nadanie uprawnień biuru rachunkowemu
        String brGRantInOtherJdg = grantEntityInvoicePermissions(ksefClient, DESCRIPTION, brNip, accessTokenOtherJdg);

        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> isOperationFinished(ksefClient, brGRantInOtherJdg, accessTokenOtherJdg));

        // nadanie uprawnień kancelarii doradztwa podatkowego
        String kdpGrantInOtherJdg = grantEntityInvoicePermissions(ksefClient, DESCRIPTION, kdpNip, accessTokenOtherJdg);

        await().pollDelay(Duration.ZERO)
                .atMost(30, SECONDS)
                .pollInterval(2, SECONDS)
                .until(() -> isOperationFinished(ksefClient, kdpGrantInOtherJdg, accessTokenOtherJdg));

        // w tym momencie:
        // biuro rachunkowe ma uprawnienia w kontekście jdg i otherJdg (razem 4 uprawnienia)
        // kancelaria doradztwa podatkowego ma uprawnienia w kontekście jdg i otherJdg (razem 4 uprawnienia)

        // uwierzytelnienie: biuro rachunkowe w kontekście jdg
        String accessTokenBr = authWithCustomNip(jdgNip, brNip).accessToken();

        // uprawnienia biura rachunkowego w kontekście jdg

        QueryPersonalGrantRequest request = new QueryPersonalGrantRequest();
        QueryPersonalGrantResponse response = ksefClient.searchPersonalGrantPermission(request, 0, 10, accessTokenBr);

        Assertions.assertFalse(response.getPermissions().isEmpty());
        Assertions.assertEquals(2, response.getPermissions().size());
    }
}

