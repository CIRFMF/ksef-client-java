package pl.akmf.ksef.sdk;

import org.junit.jupiter.api.Test;
import pl.akmf.ksef.sdk.api.builders.auth.AuthKsefTokenRequestBuilder;
import pl.akmf.ksef.sdk.api.builders.tokens.KsefTokenRequestRev2Builder;
import pl.akmf.ksef.sdk.client.model.auth.ContextIdentifier;
import pl.akmf.ksef.sdk.client.model.auth.TokenPermissionType;
import pl.akmf.ksef.sdk.client.model.rev2.TokenStatusFilterRev2;
import pl.akmf.ksef.sdk.client.model.rev2.TokenStatusRev2Code;
import pl.akmf.ksef.sdk.client.model.util.RegexPatterns;
import pl.akmf.ksef.sdk.configuration.BaseIntegrationTest;
import pl.akmf.ksef.sdk.util.IdentifierGeneratorUtils;
import pl.akmf.ksef.sdk.utls.TokenRev2TestUtils;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.List;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KsefTokenRev2IntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldGenerateAuthenticateListAndRevokeToken() throws Exception {
        String nip = IdentifierGeneratorUtils.generateRandomNIP();
        String access = authWithCustomNip(nip, nip).accessToken();
        var request = new KsefTokenRequestRev2Builder()
                .withDescription("Test tokena rev2")
                .withPermissions(List.of(TokenPermissionType.INVOICE_READ, TokenPermissionType.CREDENTIALS_MANAGE))
                .withValidTo(OffsetDateTime.now().plusDays(2))
                .build();

        var token = ksefClient.generateKsefTokenRev2(request, access);
        assertNotNull(token.getToken());
        assertTrue(token.getToken().length() <= 160);
        assertTrue(RegexPatterns.TokenPattern.isMatch(token.getToken()));
        String tokenReference = token.getReferenceNumber();

        await().atMost(Duration.ofSeconds(60))
                .pollInterval(Duration.ofSeconds(2))
                .until(() -> TokenRev2TestUtils.hasStatus(ksefClient, tokenReference, access, TokenStatusRev2Code.ACTIVE));

        try {
            var tokenStatus = ksefClient.getKsefTokenRev2(tokenReference, access);
            assertNotNull(tokenStatus.getValidFrom());
            assertNotNull(tokenStatus.getValidTo());
            assertEquals(request.getValidTo().toInstant().getEpochSecond(), tokenStatus.getValidTo().toInstant().getEpochSecond());

            var list = ksefClient.queryKsefTokensRev2(List.of(TokenStatusFilterRev2.ACTIVE, TokenStatusFilterRev2.PENDING),
                    "Test tokena rev2", null, null, null, null, null, 10, access);
            assertTrue(list.getTokens()
                    .stream()
                    .anyMatch(item -> tokenReference.equals(item.getReferenceNumber()))
            );

            var challenge = ksefClient.getAuthChallenge();
            byte[] encrypted = cryptographyService.encryptKsefTokenUsingPublicKey(token.getToken(), challenge.getTimestamp());

            var authRequest = new AuthKsefTokenRequestBuilder()
                    .withChallenge(challenge.getChallenge())
                    .withContextIdentifier(new ContextIdentifier(ContextIdentifier.IdentifierType.NIP, nip))
                    .withEncryptedToken(Base64.getEncoder().encodeToString(encrypted))
                    .withPublicKeyId(cryptographyService.getKsefToken().getPublicKeyId())
                    .build();
            var tokenAuth = ksefClient.authenticateByKSeFToken(authRequest);

            String temporaryToken = tokenAuth.getAuthenticationToken().getToken();
            await().atMost(Duration.ofSeconds(60))
                    .pollInterval(Duration.ofSeconds(2))
                    .until(() -> ksefClient.getAuthStatusRev2(tokenAuth.getReferenceNumber(), temporaryToken).getStatus().getCode() == 200);
            assertNotNull(ksefClient.getAuthStatusRev2(tokenAuth.getReferenceNumber(), temporaryToken).getAuthenticationMethodInfo());

            var redeemed = ksefClient.redeemToken(temporaryToken);
            assertNotNull(redeemed.getAccessToken());
            String tokenAccess = redeemed.getAccessToken().getToken();
            var childRequest = new KsefTokenRequestRev2Builder()
                    .withDescription("Token do zatwierdzenia")
                    .withPermissions(List.of(TokenPermissionType.INVOICE_READ))
                    .build();
            var child = ksefClient.generateKsefTokenRev2(childRequest, tokenAccess);
            awaitStatus(child.getReferenceNumber(), access, TokenStatusRev2Code.AWAITING_APPROVAL);

            ksefClient.approveKsefToken(child.getReferenceNumber(), access);
            awaitStatus(child.getReferenceNumber(), access, TokenStatusRev2Code.ACTIVE);

            ksefClient.revokeKsefToken(child.getReferenceNumber(), access);
            awaitStatus(child.getReferenceNumber(), access, TokenStatusRev2Code.REVOKED);

            var expired = ksefClient.generateKsefTokenRev2(childRequest, tokenAccess);
            awaitStatus(expired.getReferenceNumber(), access, TokenStatusRev2Code.AWAITING_APPROVAL);

            ksefClient.expireKsefTokenApproval(expired.getReferenceNumber(), access);
            awaitStatus(expired.getReferenceNumber(), access, TokenStatusRev2Code.APPROVAL_EXPIRED);

            var sessions = ksefClient.getActiveSessionsRev2(10, null, access);
            assertNotNull(sessions.getItems());
            assertFalse(sessions.getItems().isEmpty());
            assertNotNull(ksefClient.getContextSessionLimit(access).getTokens());
        } finally {
            ksefClient.revokeKsefToken(tokenReference, access);
        }
        await().atMost(Duration.ofSeconds(60))
                .pollInterval(Duration.ofSeconds(2))
                .until(() -> TokenRev2TestUtils.hasStatus(ksefClient, tokenReference, access, TokenStatusRev2Code.REVOKED));
    }

    @Test
    void shouldGetTokenLimits() throws Exception {
        String nip = IdentifierGeneratorUtils.generateRandomNIP();
        String accessToken = authWithCustomNip(nip, nip).accessToken();
        var limits = ksefClient.getKsefTokenLimits(accessToken);
        assertNotNull(limits);
        assertTrue(limits.getLimit() >= 0);
        assertTrue(limits.getRemaining() >= 0);
        assertTrue(limits.getRemaining() <= limits.getLimit());

        var request = new KsefTokenRequestRev2Builder()
                .withDescription("Test limitu tokenów")
                .withPermissions(List.of(TokenPermissionType.INVOICE_READ))
                .build();
        var token = ksefClient.generateKsefTokenRev2(request, accessToken);

        try {
            await().atMost(Duration.ofSeconds(60))
                    .pollInterval(Duration.ofSeconds(2))
                    .until(() -> ksefClient.getKsefTokenLimits(accessToken).getRemaining() == limits.getRemaining() - 1);
        } finally {
            ksefClient.revokeKsefToken(token.getReferenceNumber(), accessToken);
        }
        await().atMost(Duration.ofSeconds(60))
                .pollInterval(Duration.ofSeconds(2))
                .until(() -> ksefClient.getKsefTokenLimits(accessToken).getRemaining() == limits.getRemaining());
    }

    private void awaitStatus(String reference, String access, TokenStatusRev2Code expected) {
        await().atMost(Duration.ofSeconds(60))
                .pollInterval(Duration.ofSeconds(2))
                .until(() -> TokenRev2TestUtils.hasStatus(ksefClient, reference, access, expected));
    }
}
