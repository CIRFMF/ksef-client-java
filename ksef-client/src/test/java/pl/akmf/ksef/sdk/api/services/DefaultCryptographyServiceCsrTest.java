package pl.akmf.ksef.sdk.api.services;

import org.bouncycastle.asn1.x500.RDN;
import org.bouncycastle.asn1.x500.style.BCStyle;
import org.bouncycastle.asn1.x500.style.IETFUtils;
import org.bouncycastle.pkcs.PKCS10CertificationRequest;
import org.junit.Before;
import org.junit.Test;
import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentsInfoResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CsrResult;

import java.lang.reflect.Proxy;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class DefaultCryptographyServiceCsrTest {

    private static final String CONTEXT = "nip-5265877635";

    private DefaultCryptographyService cryptographyService;

    @Before
    public void setUp() throws Exception {
        // Generowanie CSR nie wymaga kluczy publicznych KSeF ani połączenia z API.
        KSeFClient client = (KSeFClient) Proxy.newProxyInstance(
                KSeFClient.class.getClassLoader(),
                new Class<?>[]{KSeFClient.class},
                (proxy, method, args) -> {
                    if ("retrievePublicKeyCertificate".equals(method.getName())) {
                        return Collections.emptyList();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        cryptographyService = new DefaultCryptographyService(client);
    }

    @Test
    public void shouldGenerateEcdsaCsrWithOrganizationalUnitName() throws Exception {
        CsrResult result = cryptographyService.generateCsrWithEcdsa(enrollmentInfo(CONTEXT));

        assertOrganizationalUnitName(result, CONTEXT);
    }

    @Test
    public void shouldGenerateRsaCsrWithOrganizationalUnitName() throws Exception {
        CsrResult result = cryptographyService.generateCsrWithRsa(enrollmentInfo(CONTEXT));

        assertOrganizationalUnitName(result, CONTEXT);
    }

    @Test
    public void shouldGenerateCsrWithoutOrganizationalUnitName() throws Exception {
        assertCsrWithoutOrganizationalUnitName(null);
    }

    @Test
    public void shouldGenerateCsrWithoutBlankOrganizationalUnitName() throws Exception {
        assertCsrWithoutOrganizationalUnitName("");
        assertCsrWithoutOrganizationalUnitName(" \t ");
    }

    private void assertCsrWithoutOrganizationalUnitName(String value) throws Exception {
        CertificateEnrollmentsInfoResponse info = enrollmentInfo(value);

        assertEquals(0, organizationalUnits(cryptographyService.generateCsrWithEcdsa(info)).length);
        assertEquals(0, organizationalUnits(cryptographyService.generateCsrWithRsa(info)).length);
    }

    private static void assertOrganizationalUnitName(CsrResult result, String expected) throws Exception {
        RDN[] units = organizationalUnits(result);

        assertEquals(1, units.length);
        assertEquals(1, units[0].getTypesAndValues().length);
        assertEquals(expected, IETFUtils.valueToString(units[0].getFirst().getValue()));
    }

    private static RDN[] organizationalUnits(CsrResult result) throws Exception {
        return new PKCS10CertificationRequest(result.csr()).getSubject().getRDNs(BCStyle.OU);
    }

    private static CertificateEnrollmentsInfoResponse enrollmentInfo(String organizationalUnitName) {
        CertificateEnrollmentsInfoResponse info = new CertificateEnrollmentsInfoResponse();
        info.setCommonName("Certyfikat testowy");
        info.setOrganizationName("Organizacja testowa");
        info.setOrganizationIdentifier("5265877635");
        info.setCountryName("PL");
        info.setOrganizationalUnitName(organizationalUnitName);
        return info;
    }
}
