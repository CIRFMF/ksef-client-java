package pl.akmf.ksef.sdk;

import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.permission.search.PersonPermission;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryPersonPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.testdata.SubjectTypeTestData;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataPersonCreateRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataPersonRemoveRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataSubjectCreateRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataSubjectRemoveRequest;
import pl.akmf.ksef.sdk.configuration.BaseIntegrationTest;
import pl.akmf.ksef.sdk.util.IdentifierGeneratorUtils;

import java.io.IOException;
import java.time.Duration;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static pl.akmf.ksef.sdk.client.model.permission.person.PersonPermissionType.ENFORCEMENTOPERATIONS;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.grantEnforcementOperationsPermission;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.isOperationFinished;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.revokeCommonPermission;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.searchGrantedPermission;

class EnforcementOperationIntegrationTest extends BaseIntegrationTest {

    @Test
    void grantEnforcementOperationAsEnforcementAuthorityE2E() throws JAXBException, IOException, ApiException {
        //Utworzenie kontekstu EnforcementAuthority oraz uwierzytelnienie
        String enforcementAuthorityNip = IdentifierGeneratorUtils.generateRandomNIP();
        String authorizedNip = IdentifierGeneratorUtils.generateRandomNIP();

        createEnforcementSubject(enforcementAuthorityNip);

        String accessToken = authWithCustomNip(enforcementAuthorityNip, enforcementAuthorityNip).accessToken();

        //Nadawanie uprawnienia EnforcementOperations dla osoby uwierzytelniającej się nipem `authorizedNip`
        String operationNumber = grantEnforcementOperationsPermission(ksefClient, authorizedNip, accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(50, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isOperationFinished(ksefClient, operationNumber, accessToken));

        // Wyszukanie i weryfikacja, że uprawnienie jest widoczne i zawiera oczekiwany zakres
        QueryPersonPermissionsResponse queryGrantedResponse = searchGrantedPermission(ksefClient, authorizedNip, accessToken);
        Assertions.assertEquals(1, queryGrantedResponse.getPermissions().size());
        PersonPermission grantedPermission = queryGrantedResponse.getPermissions().getFirst();

        Assertions.assertEquals(ENFORCEMENTOPERATIONS, grantedPermission.getPermissionScope());

        // Wycofanie wszystkich znalezionych uprawnień
        String revokeOperationNumber = revokeCommonPermission(ksefClient, grantedPermission.getId(), accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(50, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isOperationFinished(ksefClient, revokeOperationNumber, accessToken));

        // Ponowne wyszukiwanie - upewnienie się, że uprawnienie zniknęło
        QueryPersonPermissionsResponse queryRevokeResponse = searchGrantedPermission(ksefClient, authorizedNip, accessToken);
        Assertions.assertTrue(queryRevokeResponse.getPermissions().isEmpty());

        //usunięcie stworzonego podmiotu
        removeSubject(enforcementAuthorityNip);
    }

    @Test
    void grantEnforcementOperationAsCourtBailiffE2E() throws JAXBException, IOException, ApiException {
        //Utworzenie kontekstu EnforcementAuthority oraz uwierzytelnienie
        String courtBailiffNip = IdentifierGeneratorUtils.generateRandomNIP();
        String courtBailiffPesel = IdentifierGeneratorUtils.getRandomPesel();
        String authorizedNip = IdentifierGeneratorUtils.generateRandomNIP();

        createCourtBailiff(courtBailiffNip, courtBailiffPesel);

        String accessToken = authWithCustomNip(courtBailiffNip, courtBailiffNip).accessToken();

        //Nadawanie uprawnienia EnforcementOperations dla osoby uwierzytelniającej się nipem `authorizedNip`
        String operationNumber = grantEnforcementOperationsPermission(ksefClient, authorizedNip, accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(50, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isOperationFinished(ksefClient, operationNumber, accessToken));

        // Wyszukanie i weryfikacja, że uprawnienie jest widoczne i zawiera oczekiwany zakres
        QueryPersonPermissionsResponse queryGrantedResponse = searchGrantedPermission(ksefClient, authorizedNip, accessToken);
        Assertions.assertEquals(1, queryGrantedResponse.getPermissions().size());
        PersonPermission grantedPermission = queryGrantedResponse.getPermissions().getFirst();

        Assertions.assertEquals(ENFORCEMENTOPERATIONS, grantedPermission.getPermissionScope());

        // Wycofanie wszystkich znalezionych uprawnień
        String revokeOperationNumber = revokeCommonPermission(ksefClient, grantedPermission.getId(), accessToken);

        await().pollDelay(Duration.ZERO)
                .atMost(50, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isOperationFinished(ksefClient, revokeOperationNumber, accessToken));

        // Ponowne wyszukiwanie - upewnienie się, że uprawnienie zniknęło
        QueryPersonPermissionsResponse queryRevokeResponse = searchGrantedPermission(ksefClient, authorizedNip, accessToken);
        Assertions.assertTrue(queryRevokeResponse.getPermissions().isEmpty());

        //usunięcie stworzonego podmiotu
        removePerson(courtBailiffNip);
    }

    private void createEnforcementSubject(String nip) throws ApiException {
        TestDataSubjectCreateRequest request = new TestDataSubjectCreateRequest();
        request.setSubjectNip(nip);
        request.setSubjectType(SubjectTypeTestData.ENFORCEMENT_AUTHORITY);
        request.setDescription("e2e court bailiff test");

        ksefClient.createTestSubject(request);
    }

    private void removeSubject(String nip) throws ApiException {
        TestDataSubjectRemoveRequest request = new TestDataSubjectRemoveRequest();
        request.setSubjectNip(nip);

        ksefClient.removeTestSubject(request);
    }

    private void createCourtBailiff(String nip, String pesel) throws ApiException {
        TestDataPersonCreateRequest request = new TestDataPersonCreateRequest();
        request.setNip(nip);
        request.setPesel(pesel);
        request.setDescription("Court Bailif");
        request.setIsBailiff(true);
        request.setIsDeceased(false);
        ksefClient.createTestPerson(request);
    }

    private void removePerson(String nip) throws ApiException {
        TestDataPersonRemoveRequest request = new TestDataPersonRemoveRequest(nip);

        ksefClient.removeTestPerson(request);
    }
}

