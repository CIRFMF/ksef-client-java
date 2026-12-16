package pl.akmf.ksef.sdk;

import org.junit.jupiter.api.Test;
import pl.akmf.ksef.sdk.api.builders.internalid.CreateInternalIdRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.internalid.QueryInternalIdsRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.internalid.UpdateInternalIdRequestBuilder;
import pl.akmf.ksef.sdk.configuration.BaseIntegrationTest;
import pl.akmf.ksef.sdk.util.IdentifierGeneratorUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InternalIdIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldCreateUpdateAndQueryInternalId() throws Exception {
        String nip = IdentifierGeneratorUtils.generateRandomNIP();
        String accessToken = authWithCustomNip(nip, nip).accessToken();
        String id = IdentifierGeneratorUtils.generateInternalIdentifier(nip);
        ksefClient.createInternalId(new CreateInternalIdRequestBuilder()
                .withId(id).withName("Jednostka testowa").build(), accessToken);

        var query = new QueryInternalIdsRequestBuilder().withId(id).build();
        var result = ksefClient.queryInternalIds(query, null, 10, accessToken);
        assertEquals(1, result.getInternalIds().size());
        assertEquals(id, result.getInternalIds().get(0).getId());
        assertNotNull(result.getInternalIds().get(0).getDateCreated());

        ksefClient.updateInternalId(id, new UpdateInternalIdRequestBuilder()
                .withName("Nowa nazwa jednostki").build(), accessToken);

        var updated = ksefClient.queryInternalIds(new QueryInternalIdsRequestBuilder()
                .withId(id).withName("Nowa nazwa jednostki").build(), null, 10, accessToken);
        assertEquals(1, updated.getInternalIds().size());
        assertEquals("Nowa nazwa jednostki", updated.getInternalIds().get(0).getName());
        assertTrue(updated.getContinuationToken() == null || updated.getContinuationToken().isEmpty());

        assertNotNull(authWithSealAsInternalId(id, nip).accessToken());
    }
}
