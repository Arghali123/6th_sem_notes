# Lesson 9.3 — Channels

## 1. What is a Channel?
Before understanding channels, let's recall what we learned in Lesson 9.2.

A **Buffer** is a temporary container that stores data.

But how does data actually travel between a Java application and a network connection?

That's where **Channels** come in.

A Channel is an abstraction representing a connection to an entity capable of performing I/O operations, such as a file or network socket.

In simple words:
- **Channel**: Transfers data.
- **Buffer**: Holds the data being transferred.

**Simple analogy**

Imagine transporting water from one tank to another.
- Pipe = Channel
- Water = Data
- Bucket = Buffer

The pipe provides the path through which water travels, while the bucket temporarily holds the water.

Similarly, a Java Channel transfers data, while a Buffer temporarily stores it.

## 2. Why do we need Channels?
In traditional Java I/O, we commonly use streams:
```
InputStream input = socket.getInputStream();

OutputStream output = socket.getOutputStream();
```

With Java NIO, we use channels:
```
SocketChannel channel = SocketChannel.open();

ByteBuffer buffer = ByteBuffer.allocate(1024);

channel.read(buffer);

channel.write(buffer);
```

Channels are important because they:

1. Support reading and writing through buffers.
2. Can operate in blocking or nonblocking mode, depending on the channel.
3. Work with selectors for managing multiple network connections.
4. Provide an abstraction for network and file I/O.

## 3. Types of Channels
Java provides several channel implementations.

|Channel	|Purpose|
|-----------|-------|
|`FileChannel`|	Reads and writes files|
|SocketChannel|	Communicates through TCP client connections|
|`ServerSocketChannel`|Accepts TCP client connections|
|`DatagramChannel`|Sends and receives UDP datagrams|
|`AsynchronousSocketChannel`|Performs asynchronous TCP communication|
|`AsynchronousServerSocketChannel`|Accepts TCP connections asynchronously|

## 4. SocketChannel

### What is SocketChannel?
A `SocketChannel` represents a selectable channel for a stream-oriented connecting socket.

In simple words:

**SocketChannel is used to establish TCP communication between a client and a server.**

Remember our previous chapters?

In Chapter 6, we studied the `Socket` class.

Now, in Java NIO, we use `SocketChannel` to perform TCP communication using buffers.

**Socket vs SocketChannel**
|Socket	|SocketChannel|
|-------|-------------|
|Traditional Java networking|	Java NIO networking|
|Uses input/output streams|	Uses buffers|
|Blocking I/O|	Supports blocking and nonblocking modes|
|Cannot register with Selector|	Can register with Selector|

#### A. Creating a SocketChannel
```
SocketChannel channel = SocketChannel.open();
```

This creates a SocketChannel.

To connect to a server:
```
channel.connect(
    new InetSocketAddress("localhost", 5000)
);
```

By default, a SocketChannel is created in blocking mode.

To enable nonblocking mode:
```
channel.configureBlocking(false);
```

#### B. Important SocketChannel methods
|Method|	Purpose|
|------|-----------|
|open()|	Creates a SocketChannel|
|connect()	|Connects to a server|
|finishConnect()|	Completes a pending nonblocking connection|
|read()|	Reads data into a buffer|
|write()|	Writes data from a buffer|
|isConnected()|	Checks whether connected|
|isConnectionPending()|	Checks whether connection is pending|
|shutdownInput()|	Disables further input|
|shutdownOutput()|	Disables further output|
|close()	|Closes the channel|

#### C. Complete SocketChannel Client Example
Let's create a TCP client using SocketChannel.

File: `NioClient.java`
```
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class NioClient {

    public static void main(String[] args) throws Exception {

        try (SocketChannel channel = SocketChannel.open()) {

            channel.connect(
                new InetSocketAddress("localhost", 5000)
            );

            System.out.println("Connected to server!");

            String message = "Hello from SocketChannel";

            ByteBuffer buffer = ByteBuffer.wrap(
                message.getBytes(StandardCharsets.UTF_8)
            );

            while (buffer.hasRemaining()) {
                channel.write(buffer);
            }

            ByteBuffer response = ByteBuffer.allocate(1024);

            int bytesRead = channel.read(response);

            if (bytesRead > 0) {
                response.flip();

                String received = StandardCharsets.UTF_8
                    .decode(response)
                    .toString();

                System.out.println("Server: " + received);
            }
        }
    }
}
```


This example uses blocking mode, which is the default. We will explore nonblocking connection handling in Lesson 9.4.

## 5. ServerSocketChannel
Topic 9.3.2

**What is ServerSocketChannel?**

A `ServerSocketChannel` is used to create a TCP server that listens for incoming client connections.

Remember Chapter 7, where we studied `ServerSocket`?

In Java NIO, `ServerSocketChannel` provides similar functionality but also supports nonblocking mode and selector-based connection management.

**ServerSocket vs ServerSocketChannel**
|ServerSocket	|ServerSocketChannel|
|---------------|-------------------|
|Traditional Java I/O|	Java NIO|
|Blocking accept|	Blocking and nonblocking accept|
|Uses Socket for accepted connections|	Returns SocketChannel|
|Cannot register with Selector	|Can register with Selector|

#### A. Creating ServerSocketChannel
```
ServerSocketChannel server =
        ServerSocketChannel.open();
```

This creates a server channel.

#### B. Binding to a port
```
server.bind(
    new InetSocketAddress(5000)
);
```

Now the server listens on port 5000.

#### C. Accepting client connections
```
SocketChannel client = server.accept();
```

This accepts an incoming client connection.

An important point:
- In blocking mode, `accept()` waits until a client connects.
- In nonblocking mode, `accept()` returns immediately with either a connected `SocketChannel` or `null` if no connection is waiting.

#### D. Complete Server Example
Create `NioServer.java`.
```
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class NioServer {

    public static void main(String[] args) throws Exception {

        try (ServerSocketChannel server =
                 ServerSocketChannel.open()) {

            server.bind(new InetSocketAddress(5000));

            System.out.println("Server listening on port 5000");

            while (true) {

                // Accept client connection
                try (SocketChannel client = server.accept()) {

                    System.out.println("Client connected!");

                    ByteBuffer buffer = ByteBuffer.allocate(1024);

                    int bytesRead = client.read(buffer);

                    if (bytesRead > 0) {

                        buffer.flip();

                        String message = StandardCharsets.UTF_8
                            .decode(buffer)
                            .toString();

                        System.out.println("Client: " + message);

                        // Prepare response
                        ByteBuffer response = ByteBuffer.wrap(
                            ("Echo: " + message)
                                .getBytes(StandardCharsets.UTF_8)
                        );

                        while (response.hasRemaining()) {
                            client.write(response);
                        }
                    }
                }
            }
        }
    }
}
```


This is a simple blocking server for learning. It handles one client at a time and closes that connection before accepting another.

**How SocketChannel and ServerSocketChannel work together**

1. Server creates `ServerSocketChannel`.
2. Server binds to port 5000.
3. Client creates `SocketChannel`.
4. Client connects to the server.
5. Server calls `accept()`.
6. Server receives a connected SocketChannel.
7. Both sides exchange data using ByteBuffers.

**Important distinction**: `ServerSocketChannel` listens for new connections; SocketChannel communicates with an already accepted or established client connection.


## 6. The Channels Class
Topic 9.3.3

**What is the Channels class?**

So far, we have studied:
- Traditional I/O using Streams.
- NIO using Channels.

But what if we want to use a traditional stream with a channel?

Java provides a utility class called `Channels.`

**The `Channels` class provides utility methods for connecting streams and channels.**

In simple words, it acts as a bridge between traditional Java I/O and Java NIO.
courses.cs.umbc.edu


#### A. Why do we need it?
Suppose you have an existing application that uses `InputStream`, but now you want to work with a channel.

Instead of rewriting all your code, you can use the `Channels` class to adapt one interface to another.

#### B. Important methods
|Method	|Purpose|
|-------|-------|
|`newInputStream(channel)`|	Creates InputStream from a readable channel|
|`newOutputStream(channel)`|	Creates OutputStream from a writable channel|
|`newChannel(inputStream)`|	Creates a readable channel from InputStream|
|`newChannel(outputStream)`|	Creates a writable channel from OutputStream|
|`newReader(channel, charset)`|	Creates a Reader from a readable channel|
|`newWriter(channel, charset)`|	Creates a Writer from a writable channel|

#### C. Example: Channel to InputStream
```
import java.io.InputStream;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.Channels;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.channels.FileChannel;

public class ChannelAdapterDemo {

    public static void main(String[] args) throws Exception {

        try (FileChannel channel = FileChannel.open(
                Path.of("message.txt"),
                StandardOpenOption.READ)) {

            InputStream input =
                Channels.newInputStream(channel);

            byte[] data = input.readAllBytes();

            System.out.println(
                new String(data, StandardCharsets.UTF_8)
            );
        }
    }
}
```

Suppose `message.txt` contains:
```
Welcome to Java NIO!
```

Output:
```
Welcome to Java NIO!
```

Here:
1. `FileChannel` reads data from the file.
2. `Channels.newInputStream()` adapts the channel into an InputStream.
3. We use the traditional `readAllBytes()` method to read the data.

The stream adapter is backed by the channel; they are not two independent copies of the file connection.

**Note**: The example's `InputStream` is used inside the lifetime of the channel. Closing the channel also closes the associated stream.


## 7. Asynchronous Channels
Topic 9.3.4

This is an important concept, and I want you to understand the difference between nonblocking I/O and asynchronous I/O.

#### A. What is Asynchronous I/O?
Asynchronous I/O is a technique in which a program initiates an I/O operation and receives notification when that operation completes.

In simple words:

You ask Java to perform an operation, continue doing other work, and Java notifies you when the operation is finished.

**Simple analogy**

Imagine ordering food from a restaurant.

**Blocking approach:**

You place an order and stand at the counter waiting until your food is ready.

**Asynchronous approach:**

You place your order, receive an order number, go and do other things, and the restaurant notifies you when your food is ready.

That's the basic idea of asynchronous I/O.

#### B. Nonblocking vs Asynchronous I/O
|Nonblocking I/O	|Asynchronous I/O|
|-------------------|----------------|
|Operation returns without waiting for readiness|	Operation is initiated and completion is reported later|
|You may check readiness using Selector|	Completion is reported through Future or CompletionHandler|
|Uses `SocketChannel`	|Uses `AsynchronousSocketChannel`|
|Uses `ServerSocketChannel`|	Uses `AsynchronousServerSocketChannel`|
|Commonly readiness-based|	Completion-based|

**Important distinction:**

With nonblocking `SocketChannel`, you might call `read()` and get `0` because no data is available.

With `AsynchronousSocketChannel`, you initiate `read()` and provide a completion mechanism. The completion handler is called when the read finishes or fails.

#### C. Types of Asynchronous Channels
|Class	|Purpose|
|-------|-------|
|`AsynchronousSocketChannel`|	Asynchronous TCP client communication|
|`AsynchronousServerSocketChannel`|	Asynchronous TCP server communication|
|`AsynchronousFileChannel`|	Asynchronous file operations|

#### D. Important supporting classes
Two important concepts are:

**1. Future**

A `Future` represents the result of an operation that may not have completed yet.

For example:
```
Future<Integer> result = channel.read(buffer);
```

You can check:
```
result.isDone();
```

Or retrieve the result:
```
int bytesRead = result.get();
```

Be careful: `get()` can block until the operation completes.

**2. CompletionHandler**

A `CompletionHandler` receives notification when an asynchronous operation completes successfully or fails.

It has two important methods:
```
completed()
failed()
```

- `completed()` runs when the operation succeeds.
- `failed()` runs when the operation fails.

#### E. Complete Asynchronous Client Example
Let's see how `AsynchronousSocketChannel` works in practice.

Create `AsyncClient.java`.
```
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
```


This example requires a compatible TCP echo server running on port 5000.

**Understanding the execution**

1. `AsynchronousSocketChannel.open()` creates the channel.
2. `connect()` initiates a connection.
3. The program does not wait inside the `connect()` call for the connection to finish.
4. `completed()` is called when connection succeeds.
5. The client initiates an asynchronous write.
6. When writing finishes, it initiates an asynchronous read.
7. The read completion handler receives the server response.

Notice this statement:
```
System.out.println("Connection operation initiated.");
```

It can execute while the connection operation is still in progress.

That demonstrates asynchronous execution.

**Important**: `finished.await()` blocks the main thread in this demonstration so that the program doesn't terminate prematurely. It does not make the channel's connect, write, or read operations blocking.

## 8. Socket Options
Topic 9.3.5

Now let's study the final topic of this lesson.

**What are Socket Options?**

Socket options are configuration settings that control how a network socket behaves.

For example, you may want to:
- Control the size of the sending buffer.
- Control the size of the receiving buffer.
- Enable TCP keepalive.
- Disable Nagle's algorithm.
- Allow address reuse.

These settings are called **Socket Options**.

**Simple analogy**

Imagine owning a car.

You can configure:
- Maximum speed.
- Air conditioning.
- Fuel-saving mode.
- Driving assistance.

Similarly, a network socket has configuration options that influence its behavior.

#### A. Important Socket Options
Java provides the StandardSocketOptions class.
|Option	|Purpose|
|-------|-------|
|`SO_RCVBUF`	|Configures the socket receive-buffer size|
|`SO_SNDBUF`	|Configures the socket send-buffer size|
|`SO_KEEPALIVE`	|Enables TCP keepalive|
|`SO_REUSEADDR`	|Controls local address reuse|
|`SO_LINGER`	|Controls closing behavior when data remains to be sent|
|`TCP_NODELAY`|	Disables Nagle's algorithm|

Let's understand the important ones.

**1. SO_RCVBUF**

Controls the size of the socket's receiving buffer.
```
channel.setOption(
    StandardSocketOptions.SO_RCVBUF,
    8192
);
```

Here, we request a receive-buffer size of 8192 bytes.

**2. SO_SNDBUF**

Controls the size of the socket's sending buffer.
```
channel.setOption(
    StandardSocketOptions.SO_SNDBUF,
    8192
);
```

This requests an 8192-byte send buffer.

**3. SO_KEEPALIVE**

Enables TCP keepalive.
```
channel.setOption(
    StandardSocketOptions.SO_KEEPALIVE,
    true
);
```

**Purpose**: Helps detect certain situations where a TCP connection may have become unreachable or inactive.

Remember: Keepalive probes are controlled by operating-system settings. Enabling this option does not guarantee immediate detection of a failed connection.

**4. TCP_NODELAY**

Normally, TCP may use Nagle's algorithm to combine small outgoing data segments.

To disable it:
```
channel.setOption(
    StandardSocketOptions.TCP_NODELAY,
    true
);
```

**Why use it?**

It can reduce latency for applications that send many small messages.

However, disabling Nagle's algorithm can increase network traffic.

**5. SO_REUSEADDR**

Allows a socket to reuse a local address according to the operating system's socket semantics.
```
channel.setOption(
    StandardSocketOptions.SO_REUSEADDR,
    true
);
```

This is commonly useful when restarting a server that needs to bind to the same address.

**6. SO_LINGER**

Controls what happens when a socket is closed while data is still waiting to be sent.
```
channel.setOption(
    StandardSocketOptions.SO_LINGER,
    10
);
```

Here, `10 `requests a linger period of 10 seconds.
- `-1`: Disables linger.
- `0`: Enables linger with zero timeout, typically causing an immediate reset-style close.
- Positive value: Specifies the linger timeout in seconds.
Note: For `SocketChannel`, `SO_LINGER` is supported in blocking mode only.

#### B. Getting and Setting Socket Options
Java provides two important methods:
```
setOption()
```

Sets a socket option.
```
getOption()
```

Retrieves the current value.

Example:
```
SocketChannel channel = SocketChannel.open();

channel.setOption(
    StandardSocketOptions.TCP_NODELAY,
    true
);

boolean value = channel.getOption(
    StandardSocketOptions.TCP_NODELAY
);

System.out.println(value);

channel.close();
```

Output:
```
true
```

You can also inspect supported options:
```
System.out.println(channel.supportedOptions());
```

**Important**: Not every channel supports every socket option. Supported options depend on the channel type and operating-system implementation.

For example, `TCP_NODELAY` applies to TCP socket channels, not listening `ServerSocketChannel` objects.

#### C. AsynchronousServerSocketChannel
Just as `AsynchronousSocketChannel` is used for asynchronous client communication, Java provides `AsynchronousServerSocketChannel` for asynchronous server communication.

Example:
```
AsynchronousServerSocketChannel server =
    AsynchronousServerSocketChannel.open();

server.bind(new InetSocketAddress(5000));

server.accept(null,
    new CompletionHandler<AsynchronousSocketChannel, Void>() {

        @Override
        public void completed(
                AsynchronousSocketChannel client, Void attachment) {

            System.out.println("Client connected!");

            // Accept another client
            server.accept(null, this);
        }

        @Override
        public void failed(Throwable error, Void attachment) {
            error.printStackTrace();
        }
    });
```

This demonstrates asynchronous connection acceptance. A real server must also keep its lifecycle alive and implement reading, writing, and connection cleanup.

**Important**: An asynchronous server can initiate an accept operation and receive notification when a client connects, rather than continuously polling for incoming connections.

## 9. Difference Between All Channel Types
This comparison is particularly important for examinations.
|Channel	|Communication	|I/O model|
|-----------|---------------|---------|
|`SocketChannel`	|TCP client	|Blocking / Nonblocking|
|`ServerSocketChannel`|	TCP server|	Blocking / Nonblocking|
|`AsynchronousSocketChannel`	|TCP client|	Asynchronous|
|`AsynchronousServerSocketChannel`|	TCP server	|Asynchronous|
|`DatagramChannel`|	UDP communication	|Blocking / Nonblocking|
|`FileChannel`|	File operations|	Blocking|

**Remember these two distinctions:**

- `SocketChannel` + `Selector` = readiness-based nonblocking I/O.
- `AsynchronousSocketChannel` + C`ompletionHandler` = completion-based asynchronous I/O.

Also, asynchronous channels support only one outstanding read and one outstanding write operation per channel at a time.

## 10. Complete Lesson 9.3 Revision
Let's summarize the entire lesson.
|Topic	|Main concept|
|-------|------------|
|`Channels`|	Transfer data between a program and an I/O entity|
|`SocketChannel`|	TCP client communication|
|`ServerSocketChannel`|	Accepts TCP connections|
|`Channels class`|	Connects streams and channels|
|`AsynchronousSocketChannel`|	Asynchronous TCP client|
|`AsynchronousServerSocketChannel`|	Asynchronous TCP server|
|`Socket Options`|	Configure socket behavior|

**Important Java classes to remember**
```
java.nio.channels.SocketChannel

java.nio.channels.ServerSocketChannel

java.nio.channels.Channels

java.nio.channels.AsynchronousSocketChannel

java.nio.channels.AsynchronousServerSocketChannel

java.net.StandardSocketOptions
```
### Use of CountDownLatch()
`CountDownLatch finished = new CountDownLatch(1);`

Creates a one-use synchronization latch:

- **`count = 1`** — the latch starts with one remaining count.
- **`finished.await()`** — blocks the calling thread until the count reaches zero.
- **`finished.countDown()`** — decreases the count to zero, unblocking all waiting threads.
- It is commonly used to wait for an asynchronous operation to complete.

Example:

```java
CountDownLatch finished = new CountDownLatch(1);

// In a background thread or completion handler
finished.countDown();

finished.await(); // waits until countDown() is called
```

The same latch cannot be reset or reused after its count reaches zero.
