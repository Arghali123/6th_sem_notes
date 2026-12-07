import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSessionContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

public class SessionManagentClient
{
    public static void main(String[] args) {
        String host="example.com";
        int port=443;

        try{
            //1. Obtain the default SSLContext
            SSLContext context=SSLContext.getDefault();

            //2. Get the client side session context
            SSLSessionContext sessionContext=context.getClientSessionContext();

            //3.Configure session cache policies
            sessionContext.setSessionTimeout(1800);
            sessionContext.setSessionCacheSize(500);

            System.out.println("Session timeout: "+sessionContext.getSessionTimeout());
            System.out.println("Session cache size: "+sessionContext.getSessionCacheSize());

            SSLSocketFactory factory=context.getSocketFactory();

            //5. Create secure client socket
            try(SSLSocket socket=(SSLSocket)factory.createSocket(host,port))
            {
                //6. Enable hostname verification
                SSLParameters parameters=socket.getSSLParameters();
                parameters.setEndpointIdentificationAlgorithm("HTTPS");

                socket.setSSLParameters(parameters);

                //7. Start TLS handshake
                socket.startHandshake();

                //8. Obtain session
                SSLSession session=socket.getSession();

                System.out.println("\n Session Information");
                System.out.println("Protocal: "+session.getProtocol());
                System.out.println("Cipher Suite: "+session.getCipherSuite());
                System.out.println("Peer Host: "+session.getPeerHost());
                System.out.println("Session valid: "+session.isValid());
                System.out.println("Creation time: "+session.getCreationTime());
                System.out.println("Last accessed: "+session.getLastAccessedTime());
                
            }
        }catch(Exception e)
        {
            System.out.println("TLS session error!");
            e.printStackTrace();
        }
    }
}