import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.security.KeyStore;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocket;

public class SecureServer {
    public static void main(String[] args) throws Exception{
        //1. Load the server's keystore
        KeyStore keyStore=KeyStore.getInstance("PKCS12");

        try(FileInputStream fis=new FileInputStream("server.p12"))
        {
            keyStore.load(fis, "changeit".toCharArray());
        }

        //2. Create and initialize KeyManagerFactory
        KeyManagerFactory kmf=KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());

        kmf.init(keyStore, "changeit".toCharArray());

        //3. Create and initialize SSLContext
        SSLContext sslContext=SSLContext.getInstance("TLS");

        sslContext.init(kmf.getKeyManagers(), null, null);

        //4. Obtain SSLServerSocketFactory
        SSLServerSocketFactory factory=sslContext.getServerSocketFactory();


        //5. Create SSLServerSocket
        try(SSLServerSocket serverSocket=(SSLServerSocket)factory.createServerSocket(8443))
        {
            System.out.println("Secure Socket listening on port 8443");

            //6.Accept a client connection
            try(SSLSocket clienSocket=(SSLSocket)serverSocket.accept()){
                //7. Start TLS handshake
                clienSocket.startHandshake();

                System.out.println("Secure Connection established!");

                //8. Read client's message
                BufferedReader input=new BufferedReader(new InputStreamReader(clienSocket.getInputStream()));

                //9. Send response to client
                PrintWriter output=new PrintWriter(clienSocket.getOutputStream(),true);

                String message=input.readLine();

                System.out.println("Client: "+message);

                output.println("Hello client! Your connection is secure.");
            }
        }


    }
}
