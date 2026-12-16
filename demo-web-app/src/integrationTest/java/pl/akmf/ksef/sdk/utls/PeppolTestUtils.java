package pl.akmf.ksef.sdk.utls;

import org.junit.jupiter.api.Assertions;
import pl.akmf.ksef.sdk.api.builders.permission.proxy.GrantAuthorizationPermissionsRequestBuilder;
import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.permission.OperationResponse;
import pl.akmf.ksef.sdk.client.model.permission.proxy.GrantAuthorizationPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.proxy.SubjectIdentifier;
import pl.akmf.ksef.sdk.client.model.permission.search.InvoicePermissionType;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataAttachmentRequest;
import pl.akmf.ksef.sdk.client.peppol.PeppolProvider;
import pl.akmf.ksef.sdk.client.peppol.PeppolProvidersListResponse;
import java.time.Duration;
import java.util.List;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static pl.akmf.ksef.sdk.utls.PermissionTestUtils.isOperationFinished;

/**
 * Metody pomocnicze testów integracyjnych dotyczące dostawców usług Peppol.
 */
public final class PeppolTestUtils {

    private PeppolTestUtils() {
    }

    /**
     * Sprawdza (przeglądając kolejne strony), że wskazany dostawca Peppol znajduje się na liście dostawców.
     */
    public static void checkPeppolProviderList(KSeFClient ksefClient, String peppolProvider) throws ApiException {
        int pageSize = 100;
        int pageOffset = 0;

        while (true) {
            PeppolProvidersListResponse response = ksefClient.getPeppolProvidersList(pageOffset, pageSize);

            Assertions.assertNotNull(response);
            Assertions.assertFalse(response.getPeppolProviders().isEmpty());

            List<String> peppolIds = response.getPeppolProviders()
                    .stream()
                    .map(PeppolProvider::getId)
                    .toList();

            if (peppolIds.contains(peppolProvider)) {
                break;
            }

            pageOffset += 1;
        }
    }

    /**
     * Nadaje dostawcy Peppol uprawnienie PefInvoicing i czeka na zakończenie operacji.
     */
    public static void grantPefInvoicingToProvider(KSeFClient ksefClient, String peppolProvider, String accessToken) throws ApiException {
        GrantAuthorizationPermissionsRequest.PermissionsAuthorizationSubjectDetails subjectDetails =
                new GrantAuthorizationPermissionsRequest.PermissionsAuthorizationSubjectDetails();
        subjectDetails.setFullName("fullName");
        GrantAuthorizationPermissionsRequest request = new GrantAuthorizationPermissionsRequestBuilder()
                .withSubjectIdentifier(new SubjectIdentifier(SubjectIdentifier.IdentifierType.PEPPOL_ID, peppolProvider))
                .withPermission(InvoicePermissionType.PEF_INVOICING)
                .withDescription("pef grant")
                .withSubjectDetails(subjectDetails)
                .build();

        OperationResponse response = ksefClient.grantsPermissionsProxyEntity(request, accessToken);
        Assertions.assertNotNull(response);

        await().pollDelay(Duration.ZERO)
                .atMost(10, SECONDS)
                .pollInterval(5, SECONDS)
                .until(() -> isOperationFinished(ksefClient, response.getReferenceNumber(), accessToken));
    }

    /**
     * Nadaje uprawnienie do dołączania załączników (attachment credential).
     */
    public static void grantAttachmentCredential(KSeFClient ksefClient, String contextNip) throws ApiException {
        TestDataAttachmentRequest testDataAttachmentRequest = new TestDataAttachmentRequest();
        testDataAttachmentRequest.setNip(contextNip);

        ksefClient.addAttachmentPermissionTest(testDataAttachmentRequest);
    }
}
