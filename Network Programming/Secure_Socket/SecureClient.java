import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.security.KeyStore;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManagerFactory;

public class SecureClient {
    public static void main(String[] args) throws Exception{
        //1. Load the client's truststore
        KeyStore trustStore=KeyStore.getInstance("PKCS12");

        try(FileInputStream fis=new FileInputStream("client-truststore.p12"))
        {
            trustStore.load(fis, "changeit".toCharArray());
        }

        //2. Create TrustManagerFactory
        TrustManagerFactory tmf=TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());

        tmf.init(trustStore);

        //3. Initialize SSLContext with trusted certificates
        SSLContext sslContext=SSLContext.getInstance("TLS");

        sslContext.init(null, tmf.getTrustManagers(), null);

        //4. Create secure client socket
        SSLSocketFactory factory=sslContext.getSocketFactory();

        try(SSLSocket socket=(SSLSocket)factory.createSocket("localhost",8443))
        {
            //Verify that the server certificate matches localhost
            SSLParameters parameters=socket.getSSLParameters();
            parameters.setEndpointIdentificationAlgorithm("HTTPS");
            socket.setSSLParameters(parameters);

            //5. Start TLS handshake
            socket.startHandshake();

            //6. Send message to server
            PrintWriter output=new PrintWriter(socket.getOutputStream(),true);
            output.println("Hello Server!");

            //7. Read server response
            BufferedReader input=new BufferedReader(new InputStreamReader(socket.getInputStream()));

            System.out.println("Server: "+input.readLine());

        }
    }
}
