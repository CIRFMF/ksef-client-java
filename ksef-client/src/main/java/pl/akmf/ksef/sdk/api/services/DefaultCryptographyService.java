package pl.akmf.ksef.sdk.api.services;

import org.bouncycastle.asn1.ASN1Encoding;
import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.InputDecryptorProvider;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.bouncycastle.pkcs.PKCS10CertificationRequest;
import org.bouncycastle.pkcs.PKCS10CertificationRequestBuilder;
import org.bouncycastle.pkcs.PKCS8EncryptedPrivateKeyInfo;
import org.bouncycastle.pkcs.PKCSException;
import org.bouncycastle.pkcs.jcajce.JcaPKCS10CertificationRequestBuilder;
import org.bouncycastle.pkcs.jcajce.JcePKCSPBEInputDecryptorProviderBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.akmf.ksef.sdk.api.builders.certificate.CertificateBuilders;
import pl.akmf.ksef.sdk.client.interfaces.CryptographyService;
import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.auth.EncryptionMethod;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentsInfoResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CsrResult;
import pl.akmf.ksef.sdk.client.model.certificate.publickey.PublicKeyCertificate;
import pl.akmf.ksef.sdk.client.model.certificate.publickey.PublicKeyCertificateUsage;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.EncryptionInfo;
import pl.akmf.ksef.sdk.client.model.session.FileMetadata;
import pl.akmf.ksef.sdk.system.CryptographyException;
import pl.akmf.ksef.sdk.system.KsefIntegrationMode;
import pl.akmf.ksef.sdk.system.SystemKSeFSDKException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyAgreement;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Security;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class DefaultCryptographyService implements CryptographyService {
    private static final String AES_CBC_PKCS_5_PADDING = "AES/CBC/PKCS5Padding";
    private static final String AES_GCM_NO_PADDING = "AES/GCM/NoPadding";
    private static final String RSA_ECB_OAEPPADDING = "RSA/ECB/OAEPPadding";
    private static final String AES = "AES";
    private static final String RSA = "RSA";
    private static final String SHA_256_WITH_RSA = "SHA256withRSA";
    private static final String SHA_256_WITH_ECDSA = "SHA256withECDSA";
    private static final String SHA_256 = "SHA-256";
    private static final String ECDH = "ECDH";
    private static final String MGF_1 = "MGF1";
    private static final String EC = "EC";
    private static final String BC = "BC";
    private static final String SECP_256_R_1 = "secp256r1";
    private static final int GCM_TAG_LENGTH = 128;
    private static final int GCM_NONCE_LENGTH = 12;
    private static final String BEGIN_CERTIFICATE = "-----BEGIN CERTIFICATE-----";
    private static final String END_CERTIFICATE = "-----END CERTIFICATE-----";
    private static final String END_LINE = "\n";
    private static final String X_509 = "X.509";
    private static final Logger log = LoggerFactory.getLogger(DefaultCryptographyService.class);
    private String symmetricKeyEncryptionPem;
    private PublicKeyCertificate symmetricKeyEncryption;
    private String ksefTokenPem;
    private PublicKeyCertificate ksefToken;
    private final KSeFClient ksefClient;
    private String secureRandomAlgorithm = null;
    private KsefIntegrationMode ksefIntegrationMode = KsefIntegrationMode.OFFLINE;
    private Exception offlineModeCause = null;

    public DefaultCryptographyService(KSeFClient ksefClient) throws SystemKSeFSDKException {
        this.ksefClient = ksefClient;
        initCryptographyService();
    }

    public DefaultCryptographyService(KSeFClient ksefClient, String secureRandomAlgorithm) throws SystemKSeFSDKException {
        this.ksefClient = ksefClient;
        this.secureRandomAlgorithm = secureRandomAlgorithm;
        initCryptographyService();
    }

    /**
     * Generuje nowe dane szyfrowania (losowy klucz AES-256 i wektor IV), szyfrując klucz AES
     * kluczem publicznym do szyfrowania symetrycznego pobranym z API KSeF.
     *
     * @return Nowo wygenerowane dane szyfrowania (klucz AES, IV, zaszyfrowany klucz oraz metadane szyfrowania).
     * @throws SystemKSeFSDKException gdy serwis nie został poprawnie zainicjowany lub wystąpi błąd kryptograficzny.
     */
    @Override
    public EncryptionData getEncryptionData() throws SystemKSeFSDKException {
        validateServiceConfiguration();
        try {
            PublicKey publicKey = parsePublicKeyFromCertificatePem(this.symmetricKeyEncryptionPem);

            byte[] key = generateRandom256BitsKey();

            byte[] iv = generateRandom16BytesIv();

            byte[] encryptedKey = encryptWithRSAUsingPublicKey(key, publicKey);
            String encodedEncryptedKey = Base64.getEncoder().encodeToString(encryptedKey);
            String initializationVector = Base64.getEncoder().encodeToString(iv);

            EncryptionInfo encryptionInfo = new EncryptionInfo();
            encryptionInfo.setEncryptedSymmetricKey(encodedEncryptedKey);
            encryptionInfo.setInitializationVector(initializationVector);
            encryptionInfo.setPublicKeyId(this.symmetricKeyEncryption.getPublicKeyId());

            return new EncryptionData(key, iv, encodedEncryptedKey, encryptionInfo);
        } catch (NoSuchAlgorithmException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Szyfruje dowolną tablicę bajtów, automatycznie dobierając algorytm szyfrowania (RSA albo ECIES)
     * na podstawie typu klucza publicznego pobranego z API KSeF.
     *
     * @param content Dane do zaszyfrowania.
     * @return Zaszyfrowane dane.
     */
    @Override
    public byte[] encryptUsingPublicKey(byte[] content) throws SystemKSeFSDKException {
        validateServiceConfiguration();

        PublicKey publicKey = parsePublicKeyFromCertificatePem(this.ksefTokenPem);

        switch (EncryptionMethod.valueOf(publicKey.getAlgorithm())) {
            case RSA:
                return encryptWithRSAUsingPublicKey(content, publicKey);
            case ECDSA:
                return encryptWithECDsaUsingPublicKey(content, publicKey);
            default:
                throw new SystemKSeFSDKException("Unsupported key algorithm: " + publicKey.getAlgorithm());
        }
    }

    /**
     * Zwraca zaszyfrowany token KSeF (połączony ze znacznikiem czasu), automatycznie dobierając
     * algorytm szyfrowania (RSA albo ECIES) na podstawie typu klucza publicznego pobranego z API KSeF.
     *
     * @param ksefToken          Token KSeF do zaszyfrowania.
     * @param challengeTimestamp Znacznik czasu challenge'u, dołączany do tokenu przed zaszyfrowaniem.
     * @return Zaszyfrowany token KSeF.
     */
    @Override
    public byte[] encryptKsefTokenUsingPublicKey(String ksefToken, Instant challengeTimestamp) throws SystemKSeFSDKException {
        validateServiceConfiguration();
        byte[] tokenWithTimestamp = (ksefToken + "|" + challengeTimestamp.toEpochMilli())
                .getBytes(StandardCharsets.UTF_8);

        PublicKey publicKey = parsePublicKeyFromCertificatePem(this.ksefTokenPem);
        switch (EncryptionMethod.valueOf(publicKey.getAlgorithm())) {
            case RSA:
                return encryptWithRSAUsingPublicKey(tokenWithTimestamp, publicKey);
            case ECDSA:
                return encryptWithECDsaUsingPublicKey(tokenWithTimestamp, publicKey);
            default:
                throw new SystemKSeFSDKException("Unsupported key algorithm: " + publicKey.getAlgorithm());
        }
    }

    /**
     * Deszyfrowanie danych przy użyciu AES-256 w trybie CBC z PKCS7.
     *
     * @param encryptedPackagePart Zaszyfrowany plik w formie tablicy bajtów.
     * @param cipherKey            Klucz symetryczny.
     * @param cipherIv             Wektor inicjalizujący (IV) klucza symetrycznego.
     * @return Odszyfrowany plik w formie tablicy bajtów.
     */
    @Override
    public byte[] decryptBytesWithAes256(byte[] encryptedPackagePart, byte[] cipherKey, byte[] cipherIv) {
        validateServiceConfiguration();

        try {
            Cipher cipher = Cipher.getInstance(AES_CBC_PKCS_5_PADDING);
            SecretKeySpec secretKeySpec = new SecretKeySpec(cipherKey, AES);
            IvParameterSpec ivSpec = new IvParameterSpec(cipherIv);
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivSpec);

            try (InputStream inputStream = new ByteArrayInputStream(encryptedPackagePart);
                 ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    byte[] decrypted = cipher.update(buffer, 0, bytesRead);
                    if (decrypted != null) {
                        outputStream.write(decrypted);
                    }
                }

                byte[] finalBlock = cipher.doFinal();
                if (finalBlock != null) {
                    outputStream.write(finalBlock);
                }

                return outputStream.toByteArray();
            } catch (IOException | BadPaddingException | IllegalBlockSizeException e) {
                throw new SystemKSeFSDKException(e.getMessage(), e);
            }
        } catch (NoSuchPaddingException | NoSuchAlgorithmException | InvalidKeyException |
                 InvalidAlgorithmParameterException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Deszyfrowanie danych przy użyciu AES-256 w trybie CBC z PKCS7.
     *
     * @param encryptedPackagePart Input stream - zaszyfrowany.
     * @param output               Output stream - odszyfrowany.
     * @param cipherKey            Klucz symetryczny.
     * @param cipherIv             Wektor inicjalizujący (IV) klucza symetrycznego.
     */
    @Override
    public void decryptStreamBytesWithAes256(InputStream encryptedPackagePart, OutputStream output, byte[] cipherKey, byte[] cipherIv) {
        validateServiceConfiguration();

        try {
            Cipher cipher = Cipher.getInstance(AES_CBC_PKCS_5_PADDING);
            SecretKeySpec secretKey = new SecretKeySpec(cipherKey, AES);
            IvParameterSpec ivSpec = new IvParameterSpec(cipherIv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);

            decryptWithAes256(encryptedPackagePart, output, cipher);
        } catch (NoSuchPaddingException | NoSuchAlgorithmException | InvalidKeyException |
                 InvalidAlgorithmParameterException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Szyfrowanie danych przy użyciu AES-256 w trybie CBC z PKCS7 paddingiem.
     *
     * @param content Plik w formie byte array.
     * @param key     Klucz symetryczny.
     * @param iv      Wektor IV klucza symetrycznego.
     * @return Zaszyfrowany plik w formie byte array.
     */
    @Override
    public byte[] encryptBytesWithAES256(byte[] content, byte[] key, byte[] iv) throws SystemKSeFSDKException {
        validateServiceConfiguration();

        try {
            Cipher cipher = Cipher.getInstance(AES_CBC_PKCS_5_PADDING);

            SecretKeySpec secretKey = new SecretKeySpec(key, AES);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);

            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            return cipher.doFinal(content);
        } catch (NoSuchPaddingException | NoSuchAlgorithmException | InvalidKeyException |
                 InvalidAlgorithmParameterException | IllegalBlockSizeException | BadPaddingException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Szyfrowanie strumienia danych przy użyciu AES-256 w trybie CBC z PKCS7 paddingiem,
     * bez buforowania całej zawartości w pamięci.
     *
     * @param input  Strumień wejściowy niezaszyfrowany.
     * @param output Strumień wyjściowy zaszyfrowany.
     * @param key    Klucz symetryczny.
     * @param iv     Wektor IV klucza symetrycznego.
     */
    @Override
    public void encryptStreamWithAES256(InputStream input, OutputStream output, byte[] key, byte[] iv) throws SystemKSeFSDKException {
        validateServiceConfiguration();

        SecretKeySpec secretKeySpec = new SecretKeySpec(key, AES);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        try {
            Cipher cipher = Cipher.getInstance(AES_CBC_PKCS_5_PADDING);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivSpec);
            try (CipherOutputStream cipherOut = new CipherOutputStream(output, cipher)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = input.read(buffer)) != -1) {
                    cipherOut.write(buffer, 0, bytesRead);
                }
                cipherOut.flush();
            } catch (IOException e) {
                throw new SystemKSeFSDKException(e.getMessage(), e);
            }
        } catch (NoSuchPaddingException | NoSuchAlgorithmException | InvalidKeyException |
                 InvalidAlgorithmParameterException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Generuje żądanie podpisania certyfikatu (CSR) kluczem RSA (2048 bitów) na podstawie przekazanych informacji o certyfikacie.
     *
     * @param certificateInfo Dane podmiotu i informacje wymagane do zbudowania żądania (CSR).
     * @return CSR oraz klucz prywatny, oba zakodowane w formacie Base64.
     */
    @Override
    public CsrResult generateCsrWithRsa(CertificateEnrollmentsInfoResponse certificateInfo) throws SystemKSeFSDKException {
        validateServiceConfiguration();

        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(RSA);

            keyPairGenerator.initialize(2048);
            KeyPair keyPair = keyPairGenerator.generateKeyPair();

            X500Name subject = getX500Name(certificateInfo).getX500Name();

            PKCS10CertificationRequestBuilder requestBuilder =
                    new JcaPKCS10CertificationRequestBuilder(subject, keyPair.getPublic());

            ContentSigner signer = new JcaContentSignerBuilder(SHA_256_WITH_RSA)
                    .build(keyPair.getPrivate());

            PKCS10CertificationRequest csr = requestBuilder.build(signer);

            byte[] csrDer = csr.toASN1Structure().getEncoded(ASN1Encoding.DER);

            return new CsrResult(csrDer, keyPair.getPrivate().getEncoded());
        } catch (IOException | OperatorCreationException | NoSuchAlgorithmException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Generuje żądanie podpisania certyfikatu (CSR) z użyciem krzywej eliptycznej (EC) na podstawie przekazanych informacji o certyfikacie.
     *
     * @param certificateInfo Dane podmiotu i informacje wymagane do zbudowania żądania (CSR).
     * @return CSR oraz klucz prywatny, oba zakodowane w Base64 w formacie DER.
     */
    @Override
    public CsrResult generateCsrWithEcdsa(CertificateEnrollmentsInfoResponse certificateInfo) throws SystemKSeFSDKException {
        validateServiceConfiguration();

        try {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance(EC);
            kpg.initialize(new ECGenParameterSpec(SECP_256_R_1));
            KeyPair keyPair = kpg.generateKeyPair();

            X500Name subject = getX500Name(certificateInfo).getX500Name();

            JcaPKCS10CertificationRequestBuilder csrBuilder = new JcaPKCS10CertificationRequestBuilder(subject, keyPair.getPublic());

            ContentSigner signer = new JcaContentSignerBuilder(SHA_256_WITH_ECDSA)
                    .build(keyPair.getPrivate());

            PKCS10CertificationRequest csr = csrBuilder.build(signer);

            byte[] csrDer = csr.toASN1Structure().getEncoded(ASN1Encoding.DER);

            return new CsrResult(csrDer, keyPair.getPrivate().getEncoded());
        } catch (IOException | OperatorCreationException | InvalidAlgorithmParameterException |
                 NoSuchAlgorithmException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Zwraca metadane pliku: rozmiar i hash SHA-256.
     *
     * @param file Plik w formie byte array.
     * @return Metadane pliku (rozmiar i skrót SHA-256).
     */
    @Override
    public FileMetadata getMetaData(byte[] file) throws SystemKSeFSDKException {
        try {
            MessageDigest sha256 = MessageDigest.getInstance(SHA_256);
            byte[] hash = sha256.digest(file);
            String base64Hash = Base64.getEncoder().encodeToString(hash);

            int fileSize = file.length;

            FileMetadata fileMetadata = new FileMetadata();
            fileMetadata.setFileSize((long) fileSize);
            fileMetadata.setHashSHA(base64Hash);

            return fileMetadata;
        } catch (NoSuchAlgorithmException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Zwraca metadane pliku: rozmiar i hash SHA-256, dla strumienia bez buforowania całej zawartości w pamięci.
     *
     * @param inputStream Strumień pliku.
     * @return Metadane pliku (rozmiar i skrót SHA-256).
     */
    @Override
    public FileMetadata getMetaData(InputStream inputStream) throws SystemKSeFSDKException {
        if (inputStream == null) {
            throw new IllegalArgumentException("Input stream cannot be null");
        }

        try {
            MessageDigest sha256 = MessageDigest.getInstance(SHA_256);
            byte[] buffer = new byte[8192];
            int bytesRead;
            int fileSize = 0;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                sha256.update(buffer, 0, bytesRead);
                fileSize += bytesRead;
            }

            byte[] digest = sha256.digest();
            String base64Hash = Base64.getEncoder().encodeToString(digest);

            return new FileMetadata(fileSize, base64Hash);
        } catch (NoSuchAlgorithmException | IOException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Zwraca klucz publiczny w formacie PublicKey na podstawie certyfikatu w formacie PEM.
     *
     * @param certificatePem Certyfikat w formacie PEM (tekstowym).
     * @return Klucz publiczny odczytany z certyfikatu.
     */
    @Override
    public PublicKey parsePublicKeyFromCertificatePem(String certificatePem) throws SystemKSeFSDKException {
        validateServiceConfiguration();

        try (ByteArrayInputStream input = new ByteArrayInputStream(certificatePem.getBytes(StandardCharsets.UTF_8))) {
            CertificateFactory factory = CertificateFactory.getInstance(X_509);
            X509Certificate certificate = (X509Certificate) factory.generateCertificate(input);
            return certificate.getPublicKey();
        } catch (CertificateException | IOException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Zwraca klucz prywatny w formacie PrivateKey na podstawie klucza RSA zakodowanego w formacie PKCS#8 (DER).
     *
     * @param privateKey Klucz prywatny RSA zakodowany w formacie PKCS#8 (DER).
     * @return Klucz prywatny w formacie PrivateKey.
     */
    @Override
    public PrivateKey parseRsaPrivateKeyFromPem(byte[] privateKey) throws SystemKSeFSDKException {
        validateServiceConfiguration();

        try {
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKey);

            KeyFactory keyFactory = KeyFactory.getInstance(RSA);

            return keyFactory.generatePrivate(keySpec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Zwraca klucz prywatny w formacie PrivateKey na podstawie klucza ECDSA zakodowanego w formacie PKCS#8 (DER).
     *
     * @param privateKey Klucz prywatny ECDSA zakodowany w formacie PKCS#8 (DER).
     * @return Klucz prywatny w formacie PrivateKey.
     */
    @Override
    public PrivateKey parseEcdsaPrivateKeyFromPem(byte[] privateKey) throws SystemKSeFSDKException {
        validateServiceConfiguration();
        try {
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKey);

            KeyFactory keyFactory = KeyFactory.getInstance(EC);

            return keyFactory.generatePrivate(keySpec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Odszyfrowuje i zwraca klucz prywatny ECDSA zaszyfrowany hasłem, zapisany w formacie PEM
     * (nagłówek {@code BEGIN ENCRYPTED PRIVATE KEY}).
     *
     * @param pemBytes Zaszyfrowany klucz prywatny ECDSA w formacie PEM.
     * @param password Hasło szyfrujące klucz prywatny.
     * @return Odszyfrowany klucz prywatny.
     */
    @Override
    public PrivateKey parseEncryptedEcdsaPrivateKeyFromPem(byte[] pemBytes, char[] password) {
        try (PEMParser parser = new PEMParser(
                new InputStreamReader(new ByteArrayInputStream(pemBytes)))
        ) {
            Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());

            Object object = parser.readObject();

            if (!(object instanceof PKCS8EncryptedPrivateKeyInfo)) {
                throw new IllegalArgumentException("Provided PEM is not an encrypted private key (BEGIN ENCRYPTED PRIVATE KEY)");
            }
            PKCS8EncryptedPrivateKeyInfo encryptedKeyPair = (PKCS8EncryptedPrivateKeyInfo) object;

            InputDecryptorProvider decryptProvider = new JcePKCSPBEInputDecryptorProviderBuilder()
                    .setProvider(BC)
                    .build(password);

            PrivateKeyInfo privateKeyInfo = encryptedKeyPair.decryptPrivateKeyInfo(decryptProvider);

            return new JcaPEMKeyConverter()
                    .setProvider(BC)
                    .getPrivateKey(privateKeyInfo);
        } catch (IOException | PKCSException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Zwraca certyfikat w formacie X509Certificate na podstawie tablicy bajtów zawierającej certyfikat (DER).
     *
     * @param certBytes Certyfikat X.509 w postaci zakodowanych bajtów (DER).
     * @return Certyfikat w formacie X509Certificate.
     */
    @Override
    public X509Certificate parseCertificateFromBytes(byte[] certBytes) throws CertificateException {
        CertificateFactory certFactory = CertificateFactory.getInstance(X_509);
        ByteArrayInputStream inputStream = new ByteArrayInputStream(certBytes);
        return (X509Certificate) certFactory.generateCertificate(inputStream);
    }

    /**
     * Zwraca certyfikat w formacie X509Certificate na podstawie certyfikatu w formacie PEM.
     *
     * @param pem Certyfikat X.509 w formacie PEM (tekstowym, z nagłówkami BEGIN/END CERTIFICATE).
     * @return Certyfikat w formacie X509Certificate.
     */
    @Override
    public X509Certificate parseCertificate(String pem) throws CertificateException {
        String cleaned = pem
                .replace(BEGIN_CERTIFICATE, "")
                .replace(END_CERTIFICATE, "")
                .replaceAll("\\s", "");

        byte[] decoded = Base64.getDecoder().decode(cleaned);

        CertificateFactory factory = CertificateFactory.getInstance(X_509);
        return (X509Certificate) factory.generateCertificate(
                new ByteArrayInputStream(decoded)
        );
    }

    /**
     * Inicjuje (lub ponownie inicjuje) serwis kryptograficzny, pobierając z API KSeF aktualne
     * certyfikaty publiczne używane do szyfrowania klucza symetrycznego oraz tokenu KSeF.
     * W razie niepowodzenia serwis przechodzi w tryb {@code OFFLINE} (patrz {@link #getKsefIntegrationMode()}).
     */
    @Override
    public void initCryptographyService() {
        try {
            List<PublicKeyCertificate> publicKeyCertificates = ksefClient.retrievePublicKeyCertificate();
            OffsetDateTime now = OffsetDateTime.now();

            this.symmetricKeyEncryption = publicKeyCertificates.stream()
                    .filter(c -> c.getUsage().contains(PublicKeyCertificateUsage.SYMMETRICKEYENCRYPTION))
                    .filter(c -> (c.getValidFrom().isBefore(now) || c.getValidFrom().isEqual(now)) && now.isBefore(c.getValidTo()))
                    .max(Comparator.comparing(PublicKeyCertificate::getValidFrom))
                    .orElse(null);
            this.symmetricKeyEncryptionPem = Optional.ofNullable(this.symmetricKeyEncryption)
                    .map(PublicKeyCertificate::getCertificate)
                    .map(c -> BEGIN_CERTIFICATE + END_LINE + c + END_LINE + END_CERTIFICATE)
                    .orElse(null);

            this.ksefToken = publicKeyCertificates.stream()
                    .filter(c -> c.getUsage().contains(PublicKeyCertificateUsage.KSEFTOKENENCRYPTION))
                    .filter(c -> (c.getValidFrom().isBefore(now) || c.getValidFrom().isEqual(now)) && now.isBefore(c.getValidTo()))
                    .max(Comparator.comparing(PublicKeyCertificate::getValidFrom))
                    .orElse(null);
            this.ksefTokenPem = Optional.ofNullable(this.ksefToken)
                    .map(PublicKeyCertificate::getCertificate)
                    .map(c -> BEGIN_CERTIFICATE + END_LINE + c + END_LINE + END_CERTIFICATE)
                    .orElse(null);

            ksefIntegrationMode = KsefIntegrationMode.ONLINE;
            offlineModeCause = null;
        } catch (ApiException | SystemKSeFSDKException e) {
            ksefIntegrationMode = KsefIntegrationMode.OFFLINE;
            offlineModeCause = e;
            log.error("Error with connection to KSeF Api: {}", e.getMessage() + ". Library works in offline mode");
        }
    }

    /**
     * Certyfikat używany do szyfrowania klucza symetrycznego w formacie PEM.
     *
     * @return Certyfikat w formacie PEM albo {@code null}, jeśli serwis działa w trybie OFFLINE.
     */
    @Override
    public String getSymmetricKeyEncryptionPem() {
        return symmetricKeyEncryptionPem;
    }

    /**
     * Certyfikat używany do szyfrowania tokenu KSeF w formacie PEM.
     *
     * @return Certyfikat w formacie PEM albo {@code null}, jeśli serwis działa w trybie OFFLINE.
     */
    @Override
    public String getKsefTokenPem() {
        return ksefTokenPem;
    }

    /**
     * Certyfikat używany do szyfrowania klucza symetrycznego w formie PublicKeyCertificate.
     *
     * @return Certyfikat wraz z metadanymi albo {@code null}, jeśli serwis działa w trybie OFFLINE.
     */
    @Override
    public PublicKeyCertificate getSymmetricKeyEncryption() {
        return symmetricKeyEncryption;
    }

    /**
     * Certyfikat używany do szyfrowania tokenu KSeF w formie PublicKeyCertificate.
     *
     * @return Certyfikat wraz z metadanymi albo {@code null}, jeśli serwis działa w trybie OFFLINE.
     */
    @Override
    public PublicKeyCertificate getKsefToken() {
        return ksefToken;
    }

    /**
     * Certyfikat używany do szyfrowania symetrycznego klucza AES.
     *
     * @return Certyfikat w formacie X509Certificate albo {@code null}, jeśli serwis działa w trybie OFFLINE.
     */
    @Override
    public X509Certificate getSymmetricKeyCertificate() throws CertificateException {
        if (symmetricKeyEncryption == null || symmetricKeyEncryption.getCertificate() == null) {
            return null;
        }
        return parseCertificate(symmetricKeyEncryption.getCertificate());
    }

    /**
     * Certyfikat używany do szyfrowania tokena KSeF.
     *
     * @return Certyfikat w formacie X509Certificate albo {@code null}, jeśli serwis działa w trybie OFFLINE.
     */
    @Override
    public X509Certificate getKsefTokenCertificate() throws CertificateException {
        if (ksefToken == null || ksefToken.getCertificate() == null) {
            return null;
        }
        return parseCertificate(ksefToken.getCertificate());
    }

    /**
     * Zwraca status serwisu (w razie nieudanego pobrania certyfikatów podczas inicjowania serwisu jest ustawiony na OFFLINE).
     *
     * @return Aktualny tryb pracy serwisu ({@code ONLINE} albo {@code OFFLINE}).
     */
    @Override
    public KsefIntegrationMode getKsefIntegrationMode() {
        return ksefIntegrationMode;
    }

    /**
     * Zwraca powód przejścia w tryb OFFLINE.
     *
     * @return Wyjątek, który spowodował przejście w tryb OFFLINE, albo {@code null}, jeśli serwis działa poprawnie.
     */
    @Override
    public Exception getOfflineModeCause() {
        return offlineModeCause;
    }

    private byte[] encryptWithRSAUsingPublicKey(byte[] content, PublicKey publicKey) throws SystemKSeFSDKException {
        try {
            OAEPParameterSpec oaepParams = new OAEPParameterSpec(
                    SHA_256,
                    MGF_1,
                    MGF1ParameterSpec.SHA256,
                    PSource.PSpecified.DEFAULT
            );

            Cipher cipher = Cipher.getInstance(RSA_ECB_OAEPPADDING);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey, oaepParams);

            return cipher.doFinal(content);
        } catch (InvalidAlgorithmParameterException | NoSuchAlgorithmException | NoSuchPaddingException |
                 InvalidKeyException | IllegalBlockSizeException | BadPaddingException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    private byte[] encryptWithECDsaUsingPublicKey(byte[] content, PublicKey publicKey) throws SystemKSeFSDKException {
        validateServiceConfiguration();

        try {
            ECPublicKey ecPublicKey = (ECPublicKey) publicKey;

            KeyPairGenerator kpg = KeyPairGenerator.getInstance(EC);
            kpg.initialize(new ECGenParameterSpec(SECP_256_R_1));
            KeyPair ephemeralKeyPair = kpg.generateKeyPair();

            KeyAgreement keyAgreement = KeyAgreement.getInstance(ECDH);
            keyAgreement.init(ephemeralKeyPair.getPrivate());
            keyAgreement.doPhase(ecPublicKey, true);
            byte[] sharedSecret = keyAgreement.generateSecret();

            SecretKey aesKey = new SecretKeySpec(sharedSecret, 0, 32, AES);

            byte[] nonce = new byte[GCM_NONCE_LENGTH];
            SecureRandom random = new SecureRandom();
            random.nextBytes(nonce);

            Cipher cipher = Cipher.getInstance(AES_GCM_NO_PADDING);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, nonce);
            cipher.init(Cipher.ENCRYPT_MODE, aesKey, gcmSpec);
            byte[] ciphertextWithTag = cipher.doFinal(content);

            byte[] ephemeralPubEncoded = ephemeralKeyPair.getPublic().getEncoded();

            ByteBuffer buffer = ByteBuffer.allocate(ephemeralPubEncoded.length + nonce.length + ciphertextWithTag.length);
            buffer.put(ephemeralPubEncoded);
            buffer.put(nonce);
            buffer.put(ciphertextWithTag);

            return buffer.array();
        } catch (InvalidAlgorithmParameterException | NoSuchAlgorithmException | InvalidKeyException |
                 NoSuchPaddingException | IllegalBlockSizeException | BadPaddingException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Zwraca zaszyfrowany content przy użyciu algorytmu RSA z publicznym kluczem.
     *
     * @param content Dane do zaszyfrowania.
     * @return Zaszyfrowane dane (RSA).
     * @deprecated użyj {@link #encryptUsingPublicKey(byte[])}, który sam dobiera algorytm klucza.
     */
    @Override
    @Deprecated
    public byte[] encryptWithRSAUsingPublicKey(byte[] content) throws SystemKSeFSDKException {
        validateServiceConfiguration();
        PublicKey publicKey = parsePublicKeyFromCertificatePem(this.ksefTokenPem);

        return encryptWithRSAUsingPublicKey(content, publicKey);
    }

    /**
     * Zwraca zaszyfrowany content przy użyciu algorytmu ECIes z publicznym kluczem.
     *
     * @param content Dane do zaszyfrowania.
     * @return Zaszyfrowane dane (ECIES).
     * @deprecated użyj {@link #encryptUsingPublicKey(byte[])}, który sam dobiera algorytm klucza.
     */
    @Override
    @Deprecated
    public byte[] encryptWithECDsaUsingPublicKey(byte[] content) throws SystemKSeFSDKException {
        validateServiceConfiguration();

        try {
            ECPublicKey publicKey = (ECPublicKey) parsePublicKeyFromCertificatePem(this.ksefTokenPem);

            KeyPairGenerator kpg = KeyPairGenerator.getInstance(EC);
            kpg.initialize(new ECGenParameterSpec(SECP_256_R_1));
            KeyPair ephemeralKeyPair = kpg.generateKeyPair();

            KeyAgreement keyAgreement = KeyAgreement.getInstance(ECDH);
            keyAgreement.init(ephemeralKeyPair.getPrivate());
            keyAgreement.doPhase(publicKey, true);
            byte[] sharedSecret = keyAgreement.generateSecret();

            SecretKey aesKey = new SecretKeySpec(sharedSecret, 0, 32, AES);

            byte[] nonce = new byte[GCM_NONCE_LENGTH];
            SecureRandom random = new SecureRandom();
            random.nextBytes(nonce);

            Cipher cipher = Cipher.getInstance(AES_GCM_NO_PADDING);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, nonce);
            cipher.init(Cipher.ENCRYPT_MODE, aesKey, gcmSpec);
            byte[] ciphertextWithTag = cipher.doFinal(content);

            byte[] ephemeralPubEncoded = ephemeralKeyPair.getPublic().getEncoded();

            ByteBuffer buffer = ByteBuffer.allocate(ephemeralPubEncoded.length + nonce.length + ciphertextWithTag.length);
            buffer.put(ephemeralPubEncoded);
            buffer.put(nonce);
            buffer.put(ciphertextWithTag);

            return buffer.array();
        } catch (InvalidAlgorithmParameterException | NoSuchAlgorithmException | InvalidKeyException |
                 NoSuchPaddingException | IllegalBlockSizeException | BadPaddingException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }

    /**
     * Zwraca zaszyfrowany token KSeF (połączony ze znacznikiem czasu) przy użyciu algorytmu RSA
     * z kluczem publicznym pobranym z API KSeF.
     *
     * @param ksefToken          Token KSeF do zaszyfrowania.
     * @param challengeTimestamp Znacznik czasu challenge'u, dołączany do tokenu przed zaszyfrowaniem.
     * @return Zaszyfrowany token KSeF (RSA).
     * @deprecated użyj {@link #encryptKsefTokenUsingPublicKey(String, Instant)}, który sam dobiera algorytm klucza.
     */
    @Override
    @Deprecated
    public byte[] encryptKsefTokenWithRSAUsingPublicKey(String ksefToken, Instant challengeTimestamp) throws SystemKSeFSDKException {
        validateServiceConfiguration();
        byte[] tokenWithTimestamp = (ksefToken + "|" + challengeTimestamp.toEpochMilli())
                .getBytes(StandardCharsets.UTF_8);

        return encryptWithRSAUsingPublicKey(tokenWithTimestamp);
    }

    /**
     * Zwraca zaszyfrowany token KSeF (połączony ze znacznikiem czasu) przy użyciu algorytmu ECIES
     * (ECDH + AES-GCM) z kluczem publicznym pobranym z API KSeF.
     *
     * @param ksefToken          Token KSeF do zaszyfrowania.
     * @param challengeTimestamp Znacznik czasu challenge'u, dołączany do tokenu przed zaszyfrowaniem.
     * @return Zaszyfrowany token KSeF (ECIES).
     * @deprecated użyj {@link #encryptKsefTokenUsingPublicKey(String, Instant)}, który sam dobiera algorytm klucza.
     */
    @Override
    @Deprecated
    public byte[] encryptKsefTokenWithECDsaUsingPublicKey(String ksefToken, Instant challengeTimestamp) {
        validateServiceConfiguration();
        byte[] tokenWithTimestamp = (ksefToken + "|" + challengeTimestamp.toEpochMilli())
                .getBytes(StandardCharsets.UTF_8);

        return encryptWithECDsaUsingPublicKey(tokenWithTimestamp);
    }

    private static CertificateBuilders.X500NameHolder getX500Name(CertificateEnrollmentsInfoResponse certificateInfo) {
        return new CertificateBuilders()
                .withCommonName(certificateInfo.getCommonName())
                .withSurname(certificateInfo.getSurname())
                .withOrganizationName(certificateInfo.getOrganizationName())
                .withOrganizationalUnitName(certificateInfo.getOrganizationalUnitName())
                .withOrganizationIdentifier(certificateInfo.getOrganizationIdentifier())
                .withCountryCode(certificateInfo.getCountryName())
                .withSerialNumber(certificateInfo.getSerialNumber())
                .withUniqueIdentifier(certificateInfo.getUniqueIdentifier())
                .withGivenName(certificateInfo.getGivenName())
                .build();
    }

    private byte[] generateRandom256BitsKey() throws NoSuchAlgorithmException {
        byte[] key = new byte[256 / 8];
        if (secureRandomAlgorithm == null) {
            new SecureRandom().nextBytes(key);
        } else {
            SecureRandom.getInstance(secureRandomAlgorithm).nextBytes(key);
        }
        return key;
    }

    private byte[] generateRandom16BytesIv() throws NoSuchAlgorithmException {
        byte[] iv = new byte[16];
        if (secureRandomAlgorithm == null) {
            new SecureRandom().nextBytes(iv);
        } else {
            SecureRandom.getInstance(secureRandomAlgorithm).nextBytes(iv);
        }
        return iv;
    }

    private void validateServiceConfiguration() {
        if (ksefIntegrationMode.equals(KsefIntegrationMode.OFFLINE)) {
            throw new CryptographyException("Service has not been initialized correctly");
        }
    }

    private static void decryptWithAes256(InputStream encryptedPackagePart, OutputStream output, Cipher cipher) {
        try (CipherInputStream cipherInputStream = new CipherInputStream(encryptedPackagePart, cipher)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = cipherInputStream.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
            output.flush();
        } catch (IOException e) {
            throw new SystemKSeFSDKException(e.getMessage(), e);
        }
    }
}