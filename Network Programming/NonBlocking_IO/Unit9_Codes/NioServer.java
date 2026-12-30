import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class NioServer {

    public static void main(String[] args) throws Exception{
        
        try(ServerSocketChannel server=ServerSocketChannel.open())
        {
            server.bind(new InetSocketAddress(5000));
            System.out.println("Server listening on port 5000");

            while(true)
            {
                //Accept client connection
                try(SocketChannel client=server.accept())
                {
                    System.out.println("Client Connected");

                    ByteBuffer buffer=ByteBuffer.allocate(1024);
                    int bytesRead=client.read(buffer);

                    if(bytesRead > 0)
                    {
                        buffer.flip();

                        String message=StandardCharsets.UTF_8
                        .decode(buffer)
                        .toString();

                        System.out.println("Client: "+message);

                        //Prepare response
                        ByteBuffer response=ByteBuffer.wrap(
                              ("Echo: " + message)
                                .getBytes(StandardCharsets.UTF_8)
                        );

                        while(response.hasRemaining())
                        {
                            client.write(response);
                        }
                    }
                }
            }
        }
    }
    
}
