# **1. What is I/O?**

**I/O stands for Input/Output.**

It simply means transferring data into or out of a program.

- **Input:** Receiving data.
- **Output:** Sending data.

Think about a simple messaging application.

Suppose you send a message from your computer to a server.

1. Your computer sends a message to the server.
2. The server receives that message.
3. The server processes it.
4. The server sends a response back.

These data-transfer activities are called I/O operations.

# **2. What are I/O operations in Java networking?**

In Java networking, I/O operations mainly involve reading and writing data through a network connection.

Let's understand the two most important operations.

## **A. Read operation (Input)**

Suppose a client sends:

`Hello Server`

The server needs to receive that message.

```java
int bytesRead = socket.getInputStream().read(buffer);
```

Here, `read()` performs an input operation.

It receives data from the network connection into the program.

## **B. Write operation (Output)**

Now suppose the server wants to respond:

`Hello Client`

It needs to send data back.

```java
socket.getOutputStream().write(data);
```

Here, `write()` performs an output operation.

It sends data from the program through the network connection.

**Simple communication example**

![CommunicationExample](../Unit9_Images/communication-example.svg)

# **3. Now, what is Blocking I/O?**

Imagine you are waiting for a friend to send you a message.

You keep staring at your phone and do absolutely nothing else until the message arrives.

That's similar to **Blocking I/O**.

In Java:

```java
int data = inputStream.read();
```

Suppose no data has arrived yet.

The `read()` method waits until data becomes available, the connection closes, or an error occurs.

During this waiting period, the current thread cannot continue past that method call.

# **4. What is Nonblocking I/O?**

Now imagine a different situation.

You ask your friend to send you a message, but instead of waiting, you continue doing other work.

Whenever the message becomes available, you come back and read it.

That's similar to **Nonblocking I/O**.

In Java NIO:

```java
SocketChannel channel = SocketChannel.open();

channel.configureBlocking(false);

ByteBuffer buffer = ByteBuffer.allocate(1024);

int bytesRead = channel.read(buffer);
```

What happens?

- If data is available, Java reads it.
- If no data is available, `read()` returns `0`.
- Your thread can continue doing other work.

**This is the key difference!**

# **5. Blocking vs Nonblocking — Practical comparison**

Imagine a server handling three clients.

**Blocking I/O**

Waiting

1. **Client A**

   Server waits for A's data.
2. **Client B**

   Server cannot use that same thread to process B while it is blocked waiting for A.
3. **Client C**

   Must wait for the thread to become available.

**Nonblocking I/O**

Can continue working

1. Check Client A. No data? Move on.
2. Check Client B. Data available? Read it.
3. Check Client C. Data available? Read it.
4. Continue monitoring all clients.

This is why Java NIO uses a `Selector`: it helps one thread monitor multiple channels and identify which ones are ready for I/O.
