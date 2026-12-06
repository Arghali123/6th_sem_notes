# **Lesson 8.2: Creating Secure Client Sockets**

## **1. What is a Secure Client Socket?**

A **Secure Client Socket** is a client-side network socket that uses TLS (Transport Layer Security) to establish an encrypted connection with a server.

In ordinary socket programming, we use:

```
Socket socket = new Socket("example.com", 80);
```

In secure socket programming, we use:

```
SSLSocket socket =
    (SSLSocket) SSLSocketFactory
        .getDefault()
        .createSocket("example.com", 443);
```

The main difference is that `SSLSocket` provides TLS encryption, while an ordinary `Socket` does not provide TLS by itself.

## **2. Why do we need secure client sockets?**

Imagine that you are developing a Java banking application.

Your application needs to send:

- Username
- Password
- Account information
- Transaction details

If you use an ordinary unencrypted socket, someone who intercepts the network traffic may be able to read the transmitted information.

Using a secure client socket provides:

1. **Encryption:** Protects transmitted data.
2. **Authentication:** Helps verify the server's identity.
3. **Integrity:** Helps detect unauthorized modifications to transmitted data.


The secure connection follows this general process:

1. Java client creates an `SSLSocket`.
2. Client connects to the server.
3. TLS handshake begins.
4. Server presents its certificate.
5. Client verifies the server's identity and certificate trust.
6. Secure communication begins.

## **3. Important Java classes**

Before writing programs, let's understand the main classes.

| Class              | Purpose                                                                |
| ------------------ | ---------------------------------------------------------------------- |
| `SSLSocket`        | Represents the secure client connection.                               |
| `SSLSocketFactory` | Creates secure client sockets.                                         |
| `SSLContext`       | Configures the TLS environment.                                        |
| `SSLSession`       | Represents the negotiated TLS session.                                 |
| `SSLParameters`    | Configures TLS options, including protocols and hostname verification. |

The most important classes for today's lesson are `SSLSocket` and `SSLSocketFactory`.

## **4. How does SSLSocketFactory work?**

`SSLSocketFactory` is responsible for creating secure client sockets.

Think of it as a socket manufacturing machine.

**SSLSocketFactory**
Factory responsible for creating secure sockets

**SSLSocket**
Secure client connection

**Remote TLS Server**
Encrypted communication

There are two important methods:

**Method 1:&#x20;**`getDefault()`

```
SSLSocketFactory factory =
    (SSLSocketFactory) SSLSocketFactory.getDefault();
```

Obtains the default SSL socket factory.

**Method 2:&#x20;**`createSocket()`

```
SSLSocket socket =
    (SSLSocket) factory.createSocket("example.com", 443);
```

Creates a secure socket and connects it to the specified host and port.

Port `443` is the standard HTTPS port.

According to Java documentation, `SSLSocketFactory` creates `SSLSocket` instances and can use the default `SSLContext` configuration.


## **5. Creating your first secure client socket**

Let's build a complete practical application.

**Project:** `SecureClientSocket`

**File:** `SecureClient.java`

Our application will:

1. Create a secure socket factory.
2. Create an `SSLSocket`.
3. Configure hostname verification.
4. Establish a TLS handshake.
5. Display TLS session information.
6. Send an HTTP request.
7. Read the server response.
8. Close the connection.

### **Complete Java program**

```

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;

public class SecureClient {

    public static void main(String[] args) {

        String host = "example.com";
        int port = 443;

        try {
            // Step 1: Get the default SSL socket factory
            SSLSocketFactory factory =
                (SSLSocketFactory) SSLSocketFactory.getDefault();

            // Step 2: Create a secure client socket
            try (SSLSocket socket =
                     (SSLSocket) factory.createSocket(host, port)) {

                // Step 3: Configure hostname verification
                SSLParameters parameters = socket.getSSLParameters();

                parameters.setEndpointIdentificationAlgorithm("HTTPS");

                socket.setSSLParameters(parameters);

                // Step 4: Set connection read timeout
                socket.setSoTimeout(10000);

                // Step 5: Start TLS handshake
                socket.startHandshake();

                System.out.println("Secure connection established!");

                // Step 6: Get TLS session information
                SSLSession session = socket.getSession();

                System.out.println("TLS Protocol: "
                    + session.getProtocol());

                System.out.println("Cipher Suite: "
                    + session.getCipherSuite());

                System.out.println("Server: " + host);

                // Step 7: Send HTTP request
                PrintWriter writer = new PrintWriter(
                    socket.getOutputStream(), true
                );

                writer.println("GET / HTTP/1.1");
                writer.println("Host: " + host);
                writer.println("Connection: close");
                writer.println();

                // Step 8: Read server response
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );

                String line;

                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }

            } // Socket automatically closes here

        } catch (IOException e) {

            System.out.println("Secure connection failed!");
            e.printStackTrace();
        }
    }
}

```

### **6. Understanding the program step by step**

**Step 1: Import SSL classes**

```
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
```

These classes provide the functionality needed to establish and manage secure connections.

**Step 2: Create the factory**

```
SSLSocketFactory factory =
    (SSLSocketFactory) SSLSocketFactory.getDefault();
```

We obtain the default factory configured by Java.

**Step 3: Create the secure socket**

```
SSLSocket socket =
    (SSLSocket) factory.createSocket(host, port);
```

This creates the socket and connects it to the remote server.

**Step 4: Configure hostname verification**

```
SSLParameters parameters = socket.getSSLParameters();

parameters.setEndpointIdentificationAlgorithm("HTTPS");

socket.setSSLParameters(parameters);
```

This is an important security step.

It ensures that the hostname we intended to contact matches the identity in the server's certificate.

Without hostname verification, a certificate might be trusted but belong to a different hostname.

**Step 5: Start the handshake**

```
socket.startHandshake();
```

This initiates TLS negotiation.

The method completes the initial handshake synchronously or throws an exception if the handshake fails.

**Step 6: Retrieve session information**

```
SSLSession session = socket.getSession();
```

An `SSLSession` provides information about the established TLS session.

For example:

```
session.getProtocol();
session.getCipherSuite();
```

These methods tell us which TLS protocol and cipher suite were negotiated.

**Step 7: Send and receive data**

```
PrintWriter writer =
    new PrintWriter(socket.getOutputStream(), true);
```

We use the socket's output stream to send an HTTP request.

```
BufferedReader reader =
    new BufferedReader(
        new InputStreamReader(socket.getInputStream())
    );
```

We use the input stream to read the server's response.

Remember: TLS protects the data travelling through the socket. It does not automatically create HTTP requests.

## **7. Understanding the output**

If the connection succeeds, the output may look like this:

```
Secure connection established!

TLS Protocol: TLSv1.3
Cipher Suite: TLS_AES_128_GCM_SHA256
Server: example.com

HTTP/1.1 200 OK
Content-Type: text/html
Connection: close
...
```

Your actual output can differ depending on the server and Java environment.

Important practical knowledge

If you receive an error such as:

```
SSLHandshakeException
```

Possible reasons include:

- The server certificate is not trusted.
- The certificate has expired.
- Hostname verification failed.
- No compatible TLS protocol or cipher suite could be negotiated.
- The server requires client authentication.

Do not solve certificate errors by disabling certificate verification or installing a trust-all `TrustManager`. Fix the actual trust or configuration problem.

## **8. Important methods of SSLSocket**

These are methods you should remember for practical programming and examinations.

| Method                     | Purpose                           |
| -------------------------- | --------------------------------- |
| `startHandshake()`         | Starts TLS handshake.             |
| `getSession()`             | Returns the TLS session.          |
| `getInputStream()`         | Reads incoming data.              |
| `getOutputStream()`        | Sends outgoing data.              |
| `getEnabledProtocols()`    | Returns enabled TLS protocols.    |
| `setEnabledProtocols()`    | Configures enabled TLS protocols. |
| `getEnabledCipherSuites()` | Returns enabled cipher suites.    |
| `setEnabledCipherSuites()` | Configures enabled cipher suites. |
| `close()`                  | Closes the socket.                |
