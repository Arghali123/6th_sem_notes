
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.HandshakeCompletedListener;
import javax.net.ssl.HandshakeCompletedEvent;
import javax.net.ssl.SSLSession;

import java.io.IOException;

public class SecureClient {

    public static void main(String[] args) {

        String host = "example.com";
        int port = 443;

        try {
            // Step 1: Create socket factory
            SSLSocketFactory factory =
                (SSLSocketFactory) SSLSocketFactory.getDefault();

            // Step 2: Create secure socket
            try (SSLSocket socket =
                     (SSLSocket) factory.createSocket(host, port)) {

                // Step 3: Enable hostname verification
                SSLParameters parameters = socket.getSSLParameters();

                parameters.setEndpointIdentificationAlgorithm("HTTPS");

                socket.setSSLParameters(parameters);

                // Step 4: Create event listener
                HandshakeCompletedListener listener =
                    new HandshakeCompletedListener() {

                    @Override
                    public void handshakeCompleted(
                            HandshakeCompletedEvent event) {

                        System.out.println(
                            "\nTLS Handshake Completed!"
                        );

                        // Get the negotiated session
                        SSLSession session = event.getSession();

                        System.out.println(
                            "Protocol: " + session.getProtocol()
                        );

                        System.out.println(
                            "Cipher Suite: " +
                            session.getCipherSuite()
                        );

                        System.out.println(
                            "Peer: " + event.getSocket().getInetAddress()
                        );
                    }
                };

                // Step 5: Register the event listener
                socket.addHandshakeCompletedListener(listener);

                System.out.println("Connecting to server...");

                // Step 6: Start TLS handshake
                socket.startHandshake();

                System.out.println(
                    "\nSecure communication is ready!"
                );

                // Step 7: Remove listener when no longer needed
                socket.removeHandshakeCompletedListener(listener);
            }

        } catch (IOException e) {

            System.out.println("Connection failed!");
            e.printStackTrace();
        }
    }
}
