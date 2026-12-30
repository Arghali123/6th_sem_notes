import java.net.InetSocketAddress;
import java.nio.channels.AsynchronousSocketChannel;
import java.nio.channels.CompletionHandler;
import java.util.concurrent.CountDownLatch;

public class AsyncClient {
    public static void main(String[] args) throws Exception{

        AsynchronousSocketChannel client=AsynchronousSocketChannel.open();

        CountDownLatch finished=new CountDownLatch(1);

        client.connect(
            new InetSocketAddress("localhost",5000)
            ,null,
            new CompletionHandler<Void,Void>() {
                @Override 
                public void completed(Void result,Void attachment)
                {
                    System.out.println("Connected!");
                    
                }
            };
        )
        
    }
}
