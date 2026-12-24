# Lesson 8.5: Client Mode
## 1. What is Client Mode in SSL/TLS?
In SSL/TLS socket programming, **Client Mode** determines whether a secure socket behaves as a TLS client or a TLS server during the TLS handshake.

In simple words, it determines:
- Who initiates the TLS handshake.
- Which handshake messages the socket sends.
- Whether the socket behaves as a client or server during secure communication.

Java provides the following method:
```
setUseClientMode(boolean mode);
```

This method is available in both:
1. `SSLSocket`
2. `SSLServerSocket`

The parameter has two possible values:
|Value	|Meaning|
|-------|-------|
|true	|Client mode|
|false	|Server mode|

**Important:** Client mode is a TLS communication role, not the same thing as whether a Java program is listening for TCP connections or initiating them.

## 2. Why do we need Client Mode?
Imagine two computers communicating securely:
docs.fortinet.com


- Computer A wants to initiate secure communication.
- Computer B is waiting to receive the connection.
Computer A should operate in TLS client mode, while Computer B should operate in TLS server mode.

Why?

Because TLS requires two different roles during the handshake.

If both sides operate in client mode, both may attempt to initiate the handshake.

If both sides operate in server mode, both may wait for the other to initiate it.

Consequently, the handshake will not progress properly.

**Therefore, every TLS connection needs one client and one server role.**

## 3. The setUseClientMode() method
Let's understand its syntax.
```
socket.setUseClientMode(true);
```

This configures the socket to use client mode.

Alternatively:
```
socket.setUseClientMode(false);
```

This configures the socket to use server mode.

You can check the current setting using:
```
boolean mode = socket.getUseClientMode();

System.out.println(mode);
```

The method returns:
- `true` if the socket uses client mode.
- `false` if the socket uses server mode.

**Very important rule:** You must configure the mode before the initial TLS handshake begins. Once the handshake has started, the mode cannot be changed for that socket.

Trying to change it after the handshake begins results in `IllegalArgumentException.`

## 4. Client Mode in SSLSocket
Let's first understand how client mode works with `SSLSocket`.

An `SSLSocket` created by a client-side `SSLSocketFactory` is normally used in client mode.

However, Java allows us to configure the role explicitly.

**Example**
```
SSLSocketFactory factory =
    (SSLSocketFactory) SSLSocketFactory.getDefault();

SSLSocket socket =
    (SSLSocket) factory.createSocket("example.com", 443);

// Enable client mode
socket.setUseClientMode(true);

// Check client mode
System.out.println(socket.getUseClientMode());

// Start TLS handshake
socket.startHandshake();
```

Output:
```
true
```

**Explanation**

1. We create an `SSLSocketFactory`.
2. We create an `SSLSocket`.
3. We enable client mode.
4. We verify the mode.
5. We start the TLS handshake.

Here, our socket behaves as a TLS client.

## 5. Client Mode in SSLServerSocket
Now comes an interesting part!

You might think:

"Why would a server socket ever need client mode?"

Normally, an SSLServerSocket operates in server mode.

However, Java also allows an `SSLServerSocket` to configure the accepted connections to use client mode.

Consider this unusual situation:

A computer opens a listening socket and waits for another computer to connect, but it needs to behave as the TLS client once the TCP connection is accepted.

This is useful in special reverse-connection scenarios, such as certain FTP data connections.



Java provides:
```
serverSocket.setUseClientMode(true);
```

This configures newly accepted secure sockets to use client mode.

**Example**
```
SSLServerSocket serverSocket =
    (SSLServerSocket) serverFactory.createServerSocket(8443);

// Configure accepted sockets to use client mode
serverSocket.setUseClientMode(true);

System.out.println(serverSocket.getUseClientMode());
```

Output:
```
true
```

Notice that we are not saying the listening socket itself initiates a TCP connection.

Instead, its accepted SSLSocket connections will use the TLS client role.

**Important:** The sockets returned by `accept()` inherit the configured mode.


## 6. Difference between SSLSocket and SSLServerSocket Client Mode
This is an important examination topic.
|SSLSocket	|SSLServerSocket|
|-----------|---------------|
|Represents a secure connection.|	Listens for incoming secure connections.|
|setUseClientMode() configures its own TLS role.|	Configures the TLS role of newly accepted sockets.|
|Can operate in client or server mode.|	Can configure accepted sockets in client or server mode.|
|Client mode initiates the TLS handshake.|	Client mode makes accepted sockets initiate the TLS handshake.|

Let's remember:
- `SSLSocket.setUseClientMode(true)` → This socket behaves as a TLS client.
- `SSLServerSocket.setUseClientMode(true)` → Newly accepted sockets behave as TLS clients.

## 7. Complete practical example: Normal Client Mode
Let's create a practical Java application.

Project: `ClientModeDemo`

File: `SecureClient.java`

Our application will:
1. Create an SSL socket factory.
2. Create a secure socket.
3. Enable client mode.
4. Verify the mode.
5. Start the TLS handshake.
6. Display session information.

```
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;

public class SecureClient {

    public static void main(String[] args) {

        String host = "example.com";
        int port = 443;

        try {

            // Step 1: Create SSL socket factory
            SSLSocketFactory factory =
                (SSLSocketFactory) SSLSocketFactory.getDefault();

            // Step 2: Create secure socket
            try (SSLSocket socket =
                    (SSLSocket) factory.createSocket(host, port)) {

                // Step 3: Enable client mode
                socket.setUseClientMode(true);

                // Step 4: Check client mode
                System.out.println(
                    "Client Mode: " + socket.getUseClientMode()
                );

                // Step 5: Enable hostname verification
                SSLParameters parameters =
                    socket.getSSLParameters();

                parameters.setEndpointIdentificationAlgorithm("HTTPS");

                socket.setSSLParameters(parameters);

                // Step 6: Start TLS handshake
                socket.startHandshake();

                // Step 7: Display session information
                SSLSession session = socket.getSession();

                System.out.println("Secure Connection Established!");

                System.out.println(
                    "Protocol: " + session.getProtocol()
                );

                System.out.println(
                    "Cipher Suite: " + session.getCipherSuite()
                );
            }

        } catch (Exception e) {

            System.out.println("Connection Failed!");
            e.printStackTrace();
        }
    }
}
```


**Expected output**
```
Client Mode: true

Secure Connection Established!

Protocol: TLSv1.3

Cipher Suite: TLS_AES_128_GCM_SHA256
```

The actual protocol and cipher suite depend on the server and Java configuration.

## 8. What happens if we change the mode after handshake?
Consider:
```
socket.startHandshake();

// Attempt to change the mode
socket.setUseClientMode(false);
```

This is incorrect.

Once the initial handshake has begun, the socket's TLS role cannot be changed.

Java throws:
```
IllegalArgumentException
```

Therefore, always configure the mode before calling `startHandshake()`.

## 9. Client Mode vs Client Authentication
There is one more important concept that students sometimes confuse.

**Client Mode is NOT the same as Client Authentication.**

Let's understand the difference.

**Client Mode**

Determines whether the socket behaves as a TLS client or TLS server.
```
socket.setUseClientMode(true);
```

**Client Authentication**

Determines whether the TLS server requests or requires the client to present a certificate.

For example:
```
serverSocket.setNeedClientAuth(true);
```

This requires client certificate authentication on accepted connections operating in server mode.

|Client Mode	|Client Authentication|
|---------------|---------------------|
|Determines TLS role.|	Verifies client identity using a certificate.|
|Uses `setUseClientMode()`|	Uses `setNeedClientAuth()` or `setWantClientAuth()`|
|Controls handshake behavior.|	Controls client certificate requirements.|

Remember this distinction for your examination.

## 10. Quick revision
|Method	|Purpose|
|-------|-------|
|`setUseClientMode(true)`|	Enables client mode.|
|`setUseClientMode(false)`|	Enables server mode.|
|`getUseClientMode()`|	Checks the current mode.|
|`startHandshake()`|	Starts TLS negotiation.|
|`setNeedClientAuth(true)`|	Requires client certificate authentication on a server-mode socket.|
|`setWantClientAuth(true)`|	Requests client certificate authentication without requiring it.|

**Three important rules:**

1. Every TLS connection needs one client role and one server role.
2. Configure client/server mode before the handshake begins.
3. An SSLServerSocket can configure accepted connections to use client mode in special reverse-connection scenarios.

