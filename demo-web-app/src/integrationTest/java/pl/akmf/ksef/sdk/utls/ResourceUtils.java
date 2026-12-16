package pl.akmf.ksef.sdk.utls;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

/**
 * Odczyt zasobów (szablonów faktur itp.) z classpath w testach integracyjnych.
 */
public final class ResourceUtils {

    private ResourceUtils() {
    }

    /**
     * Wczytuje zasób z classpath jako tablicę bajtów.
     *
     * @param path bezwzględna ścieżka zasobu, np. {@code /xml/invoices/sample/invoice-template.xml}
     * @return zawartość zasobu
     * @throws FileNotFoundException gdy zasób nie istnieje
     */
    public static byte[] readBytesFromPath(String path) throws IOException {
        try (InputStream inputStream = ResourceUtils.class.getResourceAsStream(path)) {
            if (inputStream == null) {
                throw new FileNotFoundException(path);
            }
            return inputStream.readAllBytes();
        }
    }
}
