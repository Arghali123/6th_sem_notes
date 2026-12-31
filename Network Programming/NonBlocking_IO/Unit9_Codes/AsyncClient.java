
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.AsynchronousSocketChannel;
import java.nio.channels.CompletionHandler;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;

public class AsyncClient {

    public static void main(String[] args) throws Exception {

        AsynchronousSocketChannel client =
                AsynchronousSocketChannel.open();

        CountDownLatch finished = new CountDownLatch(1);

        client.connect(
            new InetSocketAddress("localhost", 5000),
            null,
            new CompletionHandler<Void, Void>() {

                @Override
                public void completed(Void result, Void attachment) {

                    System.out.println("Connected!");

                    ByteBuffer message = ByteBuffer.wrap(
                        "Hello Async Server".getBytes(
                            StandardCharsets.UTF_8
                        )
                    );

                    client.write(message, null,
                        new CompletionHandler<Integer, Void>() {

                            @Override
                            public void completed(
                                    Integer bytesWritten, Void att) {

                                ByteBuffer response =
                                        ByteBuffer.allocate(1024);

                                client.read(response, null,
                                    new CompletionHandler<Integer, Void>() {

                                        @Override
                                        public void completed(
                                                Integer bytesRead,
                                                Void att) {

                                            if (bytesRead > 0) {
                                                response.flip();

                                                System.out.println(
                                                    StandardCharsets.UTF_8
                                                        .decode(response)
                                                );
                                            }

                                            try {
                                                client.close();
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }

                                            finished.countDown();
                                        }

                                        @Override
                                        public void failed(
                                                Throwable error,
                                                Void att) {
                                            error.printStackTrace();
                                            finished.countDown();
                                        }
                                    });
                            }

                            @Override
                            public void failed(
                                    Throwable error, Void att) {
                                error.printStackTrace();
                                finished.countDown();
                            }
                        });
                }

                @Override
                public void failed(Throwable error, Void attachment) {
                    error.printStackTrace();
                    finished.countDown();
                }
            }
        );

        System.out.println("Connection operation initiated.");

        // Keep the main program alive until the callback finishes.
        finished.await();
    }
}

