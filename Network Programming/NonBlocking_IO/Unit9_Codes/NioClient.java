import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class NioClient
{
    public static void main(String[] args) throws Exception{
        
        try(SocketChannel channel=SocketChannel.open())
        {
            channel.connect(new InetSocketAddress("localhost",5000));
            System.out.println("Connected to the server!");

            String message="Hello from SocketChannel";

            ByteBuffer buffer=ByteBuffer.wrap(message.getBytes(StandardCharsets.UTF_8));

            while(buffer.hasRemaining())
            {
                channel.write(buffer);
            }

            ByteBuffer response=ByteBuffer.allocate(1024);
            int bytesRead=channel.read(response);

            if(bytesRead > 0)
            {
                response.flip();

                String received=StandardCharsets.UTF_8
                .decode(response)
                .toString();

                System.out.println("Server: "+received);
            }

        }
    }
}