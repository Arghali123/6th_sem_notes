import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSession;

public class SecureClient
{
    public static void main(String[] args) {
        String host="example.com";
        int port=443;

        try{

            //Create SSL socket factory
            SSLSocketFactory factory=(SSLSocketFactory)SSLSocketFactory.getDefault();

            //Step 2: Create SSL socket factory
            try(SSLSocket socket=(SSLSocket)factory.createSocket(host,port)){

                //Step 3:Enable client mode
                socket.setUseClientMode(true);

                //Step 4: Check client mode
                System.out.println("Client mode: "+socket.getUseClientMode());

                //Step 5: Enable hostname verification
                SSLParameters parameters=socket.getSSLParameters();

                parameters.setEndpointIdentificationAlgorithm("HTTPS");

                socket.setSSLParameters(parameters);

                //Step 6: Start TLS handshake
                socket.startHandshake();

                //Step 7: Display session information
                SSLSession session=socket.getSession();

                System.out.println("Secure connection established!");

                System.out.println("Protocal: "+session.getProtocol());
                System.out.println("Cipher Suite: "+session.getCipherSuite());

            }
        }catch(Exception e)
        {
            System.out.println("Connection Failed!");
            e.printStackTrace();
        }
    }
}