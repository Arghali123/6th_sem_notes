import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;

public class CacheExample {
    public static void main(String[] args) {
        try {
            URL url = new URL("https://example.com");

            URLConnection connection = url.openConnection();

            connection.setUseCaches(true);

            try (InputStream input = connection.getInputStream()) {
                byte[] buffer = new byte[1024];

                int bytesRead;

                while ((bytesRead = input.read(buffer)) != -1) {
                    System.out.println("Received bytes: " + bytesRead);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
