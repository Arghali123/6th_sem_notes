# Lesson 9.4 — Readiness Selection
In this lesson, we will understand how Java can manage **multiple network connections using a single thread** with the help of `Selector` and `SelectionKey`.

## 1. What is Readiness Selection?
Imagine a teacher supervising 30 students.
- Student A raises a hand because they need help.
- Student B raises a hand because they have a question.
- Student C is ready to submit their work.

The teacher does not need 30 assistants. One teacher can check which students need attention and respond to them.

Java's **Selector** works similarly. It monitors multiple channels and tells a program which channels are ready for an I/O operation.

For example, a server may have 100 connected clients:
- Client 1 has sent data and is ready to be read.
- Client 2 is ready to receive data.
- Client 3 has just connected.
- Other clients are currently idle.

Instead of creating one thread for every client, a single thread can use a Selector to monitor these channels.

**Purpose**: Readiness selection helps build scalable network servers that handle many connections efficiently without requiring one thread per connection.

## 2. The three important classes
![Unit9.4 Fig1](../Unit9_Images/Unit9.4_Fig1.svg)

#### A. Selector
`Selector` is a multiplexer that monitors multiple selectable channels.

Create one using:
```
Selector selector = Selector.open();
```

Important methods:
|Method	|Purpose|
|-------|-------|
|`open()`|	Creates a selector|
|`select()`|	Waits until channels become ready|
|`select(long timeout)`|	Waits up to the specified milliseconds|
|`selectNow()`|	Checks readiness without waiting|
|`selectedKeys()`|	Returns keys for channels selected as ready|
|`keys()`	|Returns all registered keys|
|`wakeup()`|	Wakes a thread blocked in selection|
|`close()`|	Closes the selector|

**Important**: `select()` is a blocking method. It waits for readiness, but it does not block the entire application permanently: it returns when a channel is ready, the selector is woken up, or the thread is interrupted. 


#### B. SelectionKey
A `SelectionKey` represents the registration of a channel with a selector.

For example:
```
SelectionKey key =
    socketChannel.register(selector, SelectionKey.OP_READ);
```

Here:
- `socketChannel` is the channel being monitored.
- `selector` is the selector monitoring it.
- `OP_READ` tells Java that we are interested in reading from it.

Think of a `SelectionKey` as a registration card that tells the selector:

1. Which channel should be monitored?
2. Which operation are we interested in?
3. Which operations are currently ready?

Important methods:
|Method	|Purpose|
|-------|-------|
|`channel()`|	Gets the associated channel|
|`selector()`|	Gets the associated selector|
|`interestOps()`|	Gets or changes operations of interest|
|`readyOps()`|	Gets operations currently ready|
|`isReadable()`|	Checks whether reading is ready|
|`isWritable()`|	Checks whether writing is ready|
|`isAcceptable()`|	Checks whether accepting is ready|
|`isConnectable()`|	Checks whether connecting is ready|
|`attach()`|	Attaches application data|
|`attachment()`|	Retrieves attached data|
|`cancel()`|	Cancels registration|

#### C. The four readiness operations
These are the four most important constants of `SelectionKey`.
|Constant	|Meaning	|Used with|
|-----------|-----------|---------|
|`OP_ACCEPT	`|Ready to accept a new connection|	`ServerSocketChannel`|
|`OP_CONNECT`|	Ready to finish connecting	|`SocketChannel`|
|`OP_READ`	|Ready to read incoming data|	`SocketChannel`|
|`OP_WRITE`	|Ready to write outgoing data	|`SocketChannel`|

Let's understand them with a practical example.

Suppose your server is running on port `5000`.

1. A client tries to connect. The server's  `ServerSocketChannel` becomes ready for `OP_ACCEPT`.
2. The server accepts the client. The resulting `SocketChannel` can be registered for `OP_READ`.
3. The client sends a message. The channel becomes ready for `OP_READ`.
4. The server has data to send. When its socket can accept outgoing data, it becomes ready for `OP_WRITE`.

Remember: readiness means an operation can make progress without waiting for the socket to become ready. It does not guarantee that an entire message can be read or written in one operation. 


## 3. How readiness selection works
Here is the overall process:

![Unit9.4 Fig2](../Unit9_Images/Unit9.4_Fig2.svg)

**Important rule**: A channel must be in nonblocking mode before it can be registered with a selector. Otherwise, registration throws `IllegalBlockingModeException`.

## 4. Complete example: Nonblocking Echo Server
Now let's implement a real example.

Our server will:
- Listen on port `5000`.
- Accept multiple clients.
- Use one selector to monitor all clients.
- Read messages when clients send them.
- Send the same messages back to clients.

**File 1**: `NioSelectorServer.java`

```
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Iterator;
import java.util.Set;

public class NioSelectorServer {

    public static void main(String[] args) throws IOException {

        // 1. Create a selector
        try (Selector selector = Selector.open();
             ServerSocketChannel server =
                     ServerSocketChannel.open()) {

            // 2. Configure the server channel as nonblocking
            server.configureBlocking(false);

            // 3. Bind the server to port 5000
            server.bind(new InetSocketAddress(5000));

            // 4. Register the server for accepting connections
            server.register(selector, SelectionKey.OP_ACCEPT);

            System.out.println("Server started on port 5000...");

            // 5. Continuously monitor registered channels
            while (true) {

                // Wait until at least one channel is ready
                selector.select();

                // Get the selected keys
                Set<SelectionKey> selectedKeys =
                        selector.selectedKeys();

                Iterator<SelectionKey> iterator =
                        selectedKeys.iterator();

                while (iterator.hasNext()) {

                    SelectionKey key = iterator.next();

                    // Remove this key so it is not processed again
                    iterator.remove();

                    try {

                        // Is a new client ready to connect?
                        if (key.isAcceptable()) {

                            ServerSocketChannel serverChannel =
                                    (ServerSocketChannel) key.channel();

                            SocketChannel client =
                                    serverChannel.accept();

                            // Nonblocking accept can return null
                            if (client != null) {

                                client.configureBlocking(false);

                                // Register client for reading
                                client.register(
                                        selector,
                                        SelectionKey.OP_READ,
                                        ByteBuffer.allocate(1024)
                                );

                                System.out.println(
                                        "Client connected: " +
                                        client.getRemoteAddress()
                                );
                            }
                        }

                        // Is a client ready to send data?
                        else if (key.isReadable()) {

                            SocketChannel client =
                                    (SocketChannel) key.channel();

                            ByteBuffer buffer =
                                    (ByteBuffer) key.attachment();

                            int bytesRead = client.read(buffer);

                            if (bytesRead == -1) {
                                System.out.println("Client disconnected.");
                                key.cancel();
                                client.close();
                                continue;
                            }

                            if (bytesRead > 0) {

                                // Switch buffer from writing to reading
                                buffer.flip();

                                // Echo all bytes that can be written now
                                client.write(buffer);

                                if (buffer.hasRemaining()) {

                                    // Some bytes remain: wait for write readiness
                                    key.interestOps(SelectionKey.OP_WRITE);

                                } else {

                                    // All bytes sent: prepare for next read
                                    buffer.clear();
                                }
                            }
                        }

                        // Is a client ready to receive outgoing data?
                        else if (key.isWritable()) {

                            SocketChannel client =
                                    (SocketChannel) key.channel();

                            ByteBuffer buffer =
                                    (ByteBuffer) key.attachment();

                            client.write(buffer);

                            if (!buffer.hasRemaining()) {

                                // Finished writing; listen for more input
                                buffer.clear();

                                key.interestOps(SelectionKey.OP_READ);
                            }
                        }

                    } catch (IOException e) {

                        System.out.println("Connection error: " +
                                           e.getMessage());

                        key.cancel();
                        key.channel().close();
                    }
                }
            }
        }
    }
}
```


**File 2**: `NioSelectorClient.java`
Use this client to test the server. You can run multiple copies of the client to test multiple connections.
```
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class NioSelectorClient {

    public static void main(String[] args) throws IOException {

        try (SocketChannel client = SocketChannel.open(
                new InetSocketAddress("localhost", 5000))) {

            System.out.println("Connected to server.");

            ByteBuffer buffer = ByteBuffer.allocate(1024);

            String message = "Hello from NIO Client!";

            // Convert message into bytes and send it
            buffer.put(message.getBytes(StandardCharsets.UTF_8));
            buffer.flip();

            while (buffer.hasRemaining()) {
                client.write(buffer);
            }

            // Prepare buffer for receiving the echo
            buffer.clear();

            int bytesRead = client.read(buffer);

            if (bytesRead > 0) {
                buffer.flip();

                String response = StandardCharsets.UTF_8
                        .decode(buffer).toString();

                System.out.println("Server response: " + response);
            }
        }
    }
}
```

**How to run the example**

1. Create both Java files in your IDE.
2. Run `NioSelectorServer.java` first.
3. Run `NioSelectorClient.java`.
4. Run the client again in another terminal to test another connection.

**Expected output:**

#### Server console
```
Server started on port 5000...
Client connected: /127.0.0.1:...
Client connected: /127.0.0.1:...
```

#### Client console
```
Connected to server.
Server response: Hello from NIO Client!
```

**A note about this teaching example**: It demonstrates selector-based connections, reading and writing, and handling partial writes. It uses a simple one-buffer-per-client design. Production servers also need message framing, buffer-overflow handling, and more robust connection lifecycle management.

## 5. Understand the important parts of the server code
Let's connect the code to the concepts.
#### Step 1: Create the Selector
```
Selector selector = Selector.open();
```

Creates the monitoring system that will watch all registered channels.

#### Step 2: Configure nonblocking mode
```
server.configureBlocking(false);
```

This is essential because selectable channels must be in nonblocking mode when registered with a selector.

#### Step 3: Register the server channel
```
server.register(selector, SelectionKey.OP_ACCEPT);
```

This tells the selector:

"When a new client is ready to connect, notify me."

#### Step 4: Wait for readiness
```
selector.select();
```

The thread waits until at least one registered channel is ready for an operation, unless it is woken up or interrupted.

#### Step 5: Retrieve selected keys
```
Set<SelectionKey> selectedKeys =
        selector.selectedKeys();
```

This gives us the keys representing channels that have been selected as ready.

#### Step 6: Remove processed keys
```
iterator.remove();
```

This is extremely important!

The selected-key set retains keys until you remove them. If you process a key but do not remove it, it may be processed again during a later iteration.

#### Step 7: Check readiness
```
if (key.isAcceptable()) {
    // Accept a client
}
else if (key.isReadable()) {
    // Read client data
}
else if (key.isWritable()) {
    // Write data to client
}
```

These methods help us identify which operation is ready.

## 6. Interest operations vs. Ready operations
This is one of the most important concepts in readiness selection.

**Interest operations** (`interestOps`) are the operations that your application wants the selector to monitor.

**Ready operations** (`readyOps`) are the operations the selector has detected as ready.

For example:
```
key.interestOps(SelectionKey.OP_READ);
```

This means:

"Please monitor this channel for reading."

Later, if the channel is ready to read:
```
if (key.isReadable()) {
    // Read data
}
```

The selector has detected that reading can make progress.

**Simple analogy**

- Interest operation: You tell a restaurant, "Notify me when my food is ready."
- Ready operation: The restaurant notifies you, "Your food is ready!"
You express interest first; readiness is detected later.

You can change the operations being monitored:
```
key.interestOps(SelectionKey.OP_WRITE);
```

This changes the interest from reading to writing.

## 7. Important Selector methods
|Method	|Explanation|
|-------|-----------|
|`select()`	|Waits until a channel becomes ready|
|`select(5000)`|	Waits for up to 5 seconds|
|`selectNow()`|	Checks immediately and does not wait|
|`wakeup()`|	Wakes up a thread blocked in `select()`|
|`selectedKeys()`|	Gets the selected-key set|
|`keys()`	|Gets all currently registered keys|

One important distinction:
- `select()` waits.
- `selectNow()` returns immediately.
- `select(5000)` waits for at most 5,000 milliseconds.

A return value of zero is possible, so your program should not assume that every selection call returns a ready channel. 

## 8. Readiness Selection vs. Asynchronous I/O
You studied asynchronous channels in Lesson 9.3. Let's compare them.
|Readiness Selection|	Asynchronous I/O|
|-------------------|-------------------|
|Uses `Selector`	|Uses asynchronous channels|
|Uses `SelectionKey`|	Uses `Future` or `CompletionHandler`|
|Notifies when an operation is ready|	Notifies when an operation completes|
|Application performs the I/O operation|	Completion is reported after the I/O operation|
|Example: `SocketChannel`|	Example: `AsynchronousSocketChannel`|

**Remember this distinction:**
- Readiness selection: "You can read now."
- Asynchronous I/O: "Your read operation has completed."

