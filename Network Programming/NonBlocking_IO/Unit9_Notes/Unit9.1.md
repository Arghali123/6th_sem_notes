
# **Lesson 9.1 — An Example Client and Server**


## **9.1.1 Understanding the architecture**

We'll create a simple echo server.

The client sends:

`Hello Server`

The server responds:

`Echo: Hello Server`

Our implementation will use:

- `ServerSocketChannel`
- `SocketChannel`
- `ByteBuffer`
- Nonblocking mode
- `Selector`

This example introduces the fundamental NIO architecture.

## **9.1.2 Nonblocking Echo Server**

Create a Java file named `NioEchoServer.java`.

### **Server code**

```java

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

public class NioEchoServer {

    public static void main(String[] args) throws IOException {

        Selector selector = Selector.open();

        ServerSocketChannel server =
                ServerSocketChannel.open();

        server.configureBlocking(false);
        server.bind(new InetSocketAddress(5000));

        server.register(selector, SelectionKey.OP_ACCEPT);

        System.out.println("NIO Server running on port 5000");

        while (true) {

            selector.select();

            Iterator<SelectionKey> iterator =
                    selector.selectedKeys().iterator();

            while (iterator.hasNext()) {

                SelectionKey key = iterator.next();
                iterator.remove();

                if (!key.isValid()) {
                    continue;
                }

                if (key.isAcceptable()) {

                    ServerSocketChannel serverChannel =
                            (ServerSocketChannel) key.channel();

                    SocketChannel client =
                            serverChannel.accept();

                    if (client != null) {
                        client.configureBlocking(false);

                        client.register(
                                selector,
                                SelectionKey.OP_READ
                        );

                        System.out.println("Client connected");
                    }
                }

                else if (key.isReadable()) {

                    SocketChannel client =
                            (SocketChannel) key.channel();

                    ByteBuffer buffer =
                            ByteBuffer.allocate(1024);

                    int bytesRead;

                    try {
                        bytesRead = client.read(buffer);
                    } catch (IOException e) {
                        key.cancel();
                        client.close();
                        continue;
                    }

                    if (bytesRead == -1) {
                        key.cancel();
                        client.close();
                        continue;
                    }

                    if (bytesRead == 0) {
                        continue;
                    }

                    buffer.flip();

                    ByteBuffer response =
                            ByteBuffer.allocate(buffer.remaining());

                    response.put(
                            "Echo: ".getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

                    response.put(buffer);
                    response.flip();

                    client.write(response);

                    if (response.hasRemaining()) {
                        key.interestOps(SelectionKey.OP_WRITE);
                        key.attach(response);
                    }
                }

                else if (key.isWritable()) {

                    SocketChannel client =
                            (SocketChannel) key.channel();

                    ByteBuffer response =
                            (ByteBuffer) key.attachment();

                    client.write(response);

                    if (!response.hasRemaining()) {
                        key.attach(null);
                        key.interestOps(SelectionKey.OP_READ);
                    }
                }
            }
        }
    }
}

```

**Note:** For a production server, add robust connection cleanup, bounded buffer allocation, framing, and safeguards against repeatedly allocating buffers. This is a teaching example.

## **9.1.3 Client code**

Create `NioEchoClient.java`.

```java

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class NioEchoClient {

    public static void main(String[] args) throws Exception {

        try (SocketChannel client = SocketChannel.open()) {

            client.connect(
                    new InetSocketAddress("localhost", 5000)
            );

            String message = "Hello Server";

            ByteBuffer buffer =
                    ByteBuffer.wrap(
                            message.getBytes(StandardCharsets.UTF_8)
                    );

            while (buffer.hasRemaining()) {
                client.write(buffer);
            }

            ByteBuffer response = ByteBuffer.allocate(1024);

            int bytesRead = client.read(response);

            if (bytesRead > 0) {
                response.flip();

                System.out.println(
                        StandardCharsets.UTF_8
                                .decode(response)
                );
            }
        }
    }
}

```

This client uses a blocking `SocketChannel` by default, intentionally illustrating that **NIO channels can operate in either blocking or nonblocking mode**.

For this simple example, run the server first, then the client.

Expected output:

```plaintext

NIO Server running on port 5000
Client connected

```

Client:

```plaintext

Echo: Hello Server

```

The server uses nonblocking mode and a selector. The client uses a simple blocking channel for clarity.

## **9.1.4 Understanding the important methods**

| Method                       | Purpose                                     |
| ---------------------------- | ------------------------------------------- |
| `Selector.open()`            | Creates a selector                          |
| `ServerSocketChannel.open()` | Creates a server channel                    |
| `configureBlocking(false)`   | Enables nonblocking mode                    |
| `bind()`                     | Binds server to a port                      |
| `register()`                 | Registers channel with selector             |
| `select()`                   | Waits until registered operations are ready |
| `accept()`                   | Accepts a client connection                 |
| `read()`                     | Reads bytes into a buffer                   |
| `write()`                    | Writes bytes from a buffer                  |

A selector lets one thread monitor multiple registered channels.


## **9.1.5 How the server works**

1. Server opens a selector.
2. Server creates a `ServerSocketChannel`.
3. It configures the channel as nonblocking.
4. Server binds to port 5000.
5. It registers for `OP_ACCEPT`.
6. Selector waits for events.
7. When a client connects, server accepts it.
8. Client channel registers for `OP_READ`.
9. When data arrives, the server reads it.
10. Server sends an echo response.

### **Four important readiness operations**

| Operation    | Meaning                                |
| ------------ | -------------------------------------- |
| `OP_ACCEPT`  | Server is ready to accept connections  |
| `OP_CONNECT` | Client connection is ready to complete |
| `OP_READ`    | Channel is ready for reading           |
| `OP_WRITE`   | Channel is ready for writing           |
