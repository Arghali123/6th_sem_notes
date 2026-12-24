# Lesson 8.6 — Creating Secure Server Socket
In this lesson, we'll learn how a Java application creates a **TLS/SSL** server that securely accepts connections from clients.

By the end, you should be able to create an SSLServerSocket, configure the server's certificate and private key, accept secure client connections, and exchange data over TLS.

## 1. What is an SSLServerSocket?
In ordinary TCP programming, we use:
```
ServerSocket server = new ServerSocket(5000);
Socket client = server.accept();
```

This creates a normal TCP server. Data travels between the client and server without TLS encryption.

For secure communication, Java provides:
```
SSLServerSocket
```

An `SSLServerSocket` is a secure server socket that accepts incoming connections and creates an `SSLSocket` for each accepted client. The TLS handshake then establishes the secure connection.

Oracle's Java 17 documentation describes `SSLServerSocket` as a subclass of `ServerSocket` that supports SSL/TLS protocols. 


## Ordinary server vs secure server
![Unit8.6 Fig1](../Unit8_Images/Unit8.6_Fig1.svg)

**Why do we need it?**

Imagine building an online banking application. A user sends a password to your server. With ordinary TCP, the application itself does not get TLS protection for that data. With TLS, the connection provides encryption, integrity protection and server authentication, helping protect sensitive information from interception and tampering.

##2. Important classes used to create a secure server
Before writing code, understand how these classes work together:
|Class	|Purpose|
|-------|-------|
|`KeyStore`	|Holds the server's private key and certificate|
|`KeyManagerFactory`|	Creates key managers from the server's key material|
|`SSLContext`	|Configures the TLS environment|
|`SSLServerSocketFactory`|	Creates secure server sockets|
|`SSLServerSocket`|	Listens for secure client connections|
|`SSLSocket`|	Represents an accepted secure client connection|

The relationship is:

![Unit8.6 Fig2](../Unit8_Images/Unit8.6_Fig2.svg)


The important point: the server needs its own certificate and corresponding private key so that it can authenticate itself during the TLS handshake. The KeyManager makes that key material available to the TLS implementation. 


## 3. Practical example — Build a secure Java server
Let's build a small application:
- The server listens on port `8443`.
- The client connects to the server.
- The server proves its identity using a certificate.
- The client verifies the server certificate.
- Both sides establish a TLS connection.
- The client sends a message, and the server responds.
We'll use Java 17+ and the built-in `keytool` utility.

### Step 1: Generate the server's certificate and private key
Open the IntelliJ terminal or command prompt and run:
```
keytool -genkeypair \
  -alias myserver \
  -keyalg RSA \
  -keysize 2048 \
  -validity 365 \
  -storetype PKCS12 \
  -keystore server.p12 \
  -dname "CN=localhost" \
  -ext "SAN=dns:localhost"
```

When prompted, enter a password, for example `changeit`.

This creates `server.p12`, containing:
- The server's private key.
- Its certificate, including its public key.
- The certificate's identity information.

The `SAN=dns:localhost` extension allows the client to verify that the certificate is valid for the hostname `localhost`.

**Important**

 Keep the private key and its password secret. Never distribute the server's private key to clients.

### Step 2: Export the server certificate
The client needs a trusted copy of the server's certificate to verify the server.

Run:
```
keytool -exportcert \
  -alias myserver \
  -keystore server.p12 \
  -rfc \
  -file server.crt
```

Enter the password you used when creating `server.p12`.

### Step 3: Create the client's truststore
Import the exported certificate into a separate truststore:
```
keytool -importcert \
  -alias myserver \
  -file server.crt \
  -keystore client-truststore.p12 \
  -storetype PKCS12
```

Enter a password, such as `changeit`, and confirm that you trust the certificate.

Our project now has:
```
SecureSocketProject/
│
├── server.p12
├── server.crt
├── client-truststore.p12
│
├── SecureServer.java
└── SecureClient.java
```

**Understand the difference:**
|File	|Used by|	Contains|
|-------|-------|-----------|
|`server.p12`|	Server|	Private key and certificate|
|`server.crt`|	Used to distribute certificate|	Public certificate|
|`client-truststore.p12`|	Client|	Trusted server certificate|

This is a local learning setup using a self-signed certificate. In production, use a certificate issued by a trusted certificate authority and protect your key material appropriately.

### Step 4: Write the secure server program
Create `SecureServer.java`:

```
import javax.net.ssl.*;
import java.io.*;
import java.security.KeyStore;

public class SecureServer {

    public static void main(String[] args) throws Exception {

        // 1. Load the server's keystore
        KeyStore keyStore = KeyStore.getInstance("PKCS12");

        try (FileInputStream fis =
                     new FileInputStream("server.p12")) {
            keyStore.load(fis, "changeit".toCharArray());
        }

        // 2. Create and initialize KeyManagerFactory
        KeyManagerFactory kmf =
                KeyManagerFactory.getInstance(
                        KeyManagerFactory.getDefaultAlgorithm());

        kmf.init(keyStore, "changeit".toCharArray());

        // 3. Create and initialize SSLContext
        SSLContext sslContext = SSLContext.getInstance("TLS");

        sslContext.init(
                kmf.getKeyManagers(),
                null,
                null
        );

        // 4. Obtain SSLServerSocketFactory
        SSLServerSocketFactory factory =
                sslContext.getServerSocketFactory();

        // 5. Create SSLServerSocket
        try (SSLServerSocket serverSocket =
                     (SSLServerSocket)
                     factory.createServerSocket(8443)) {

            System.out.println(
                    "Secure server listening on port 8443");

            // 6. Accept a client connection
            try (SSLSocket clientSocket =
                         (SSLSocket) serverSocket.accept()) {

                // 7. Start TLS handshake
                clientSocket.startHandshake();

                System.out.println(
                        "Secure connection established!");

                // 8. Read client's message
                BufferedReader input =
                        new BufferedReader(
                                new InputStreamReader(
                                        clientSocket.getInputStream()));

                // 9. Send response to client
                PrintWriter output =
                        new PrintWriter(
                                clientSocket.getOutputStream(), true);

                String message = input.readLine();

                System.out.println("Client: " + message);

                output.println(
                        "Hello Client! Your connection is secure.");

            }
        }
    }
}
```


### Step 5: Understand the server code
Let's understand the most important lines.

#### A. Loading the KeyStore
```
KeyStore keyStore = KeyStore.getInstance("PKCS12");
keyStore.load(fis, "changeit".toCharArray());
```

This loads the server's certificate and private key into Java.

#### B. Creating the KeyManagerFactory
```
KeyManagerFactory kmf =
    KeyManagerFactory.getInstance(
        KeyManagerFactory.getDefaultAlgorithm());

kmf.init(keyStore, "changeit".toCharArray());
```

The `KeyManagerFactory` uses the keystore to create key managers. These managers help TLS select the server's authentication credentials.

#### C. Initializing SSLContext
```
SSLContext sslContext = SSLContext.getInstance("TLS");

sslContext.init(
    kmf.getKeyManagers(),
    null,
    null
);
```

Here:
- First argument: server's key managers.
- Second argument: trust managers. `null` asks the provider to use its default trust-manager behavior.
- Third argument: secure random source. `null` asks the provider to use its default.

For this example, the server is not requesting client certificates, so we don't need to configure client authentication.

#### D. Creating SSLServerSocket
```
SSLServerSocketFactory factory =
    sslContext.getServerSocketFactory();

SSLServerSocket serverSocket =
    (SSLServerSocket) factory.createServerSocket(8443);
```

The factory creates the secure listening socket on port `8443`.

#### E. Accepting a client
```
SSLSocket clientSocket =
    (SSLSocket) serverSocket.accept();
```

This waits for an incoming TCP connection and returns an `SSLSocket` configured for TLS server mode.

#### F. Starting the handshake
```
clientSocket.startHandshake();
```

This explicitly starts the TLS handshake. The client and server negotiate security parameters, and the server presents its certificate for verification.

The handshake must complete successfully before the application exchanges its message.

## 4. Write the secure client program
Now create `SecureClient.java`:
```
import javax.net.ssl.*;
import java.io.*;
import java.security.KeyStore;

public class SecureClient {

    public static void main(String[] args) throws Exception {

        // 1. Load the client's truststore
        KeyStore trustStore =
                KeyStore.getInstance("PKCS12");

        try (FileInputStream fis =
                     new FileInputStream("client-truststore.p12")) {
            trustStore.load(fis, "changeit".toCharArray());
        }

        // 2. Create TrustManagerFactory
        TrustManagerFactory tmf =
                TrustManagerFactory.getInstance(
                        TrustManagerFactory.getDefaultAlgorithm());

        tmf.init(trustStore);

        // 3. Initialize SSLContext with trusted certificates
        SSLContext sslContext =
                SSLContext.getInstance("TLS");

        sslContext.init(
                null,
                tmf.getTrustManagers(),
                null
        );

        // 4. Create secure client socket
        SSLSocketFactory factory =
                sslContext.getSocketFactory();

        try (SSLSocket socket =
                     (SSLSocket) factory.createSocket(
                             "localhost", 8443)) {

            // Verify that the server certificate matches localhost
            SSLParameters parameters = socket.getSSLParameters();
            parameters.setEndpointIdentificationAlgorithm("HTTPS");
            socket.setSSLParameters(parameters);

            // 5. Start TLS handshake
            socket.startHandshake();

            // 6. Send message to server
            PrintWriter output =
                    new PrintWriter(
                            socket.getOutputStream(), true);

            output.println("Hello Server!");

            // 7. Read server response
            BufferedReader input =
                    new BufferedReader(
                            new InputStreamReader(
                                    socket.getInputStream()));

            System.out.println("Server: " + input.readLine());
        }
    }
}
```


**Why does the client use a TrustManagerFactory?**

Notice the difference between the server and client:
- The server uses a `KeyManagerFactory` to provide its own authentication credentials.
- The client uses a `TrustManagerFactory` to verify the server's certificate against certificates it trusts.

The client must not blindly trust every certificate. The trust manager performs certificate validation during the TLS handshake.

Also notice:
```
parameters.setEndpointIdentificationAlgorithm("HTTPS");
```

This checks that the certificate's identity matches the `hostname` localhost. Trusting a certificate alone is not enough; the identity must match the server the client intended to contact.


## 5. Run the application
Run the programs in this order:
1. Start `SecureServer.java`.
2. Start `SecureClient.java`.

**Expected output:**

`Server console`
```
Secure server listening on port 8443
Secure connection established!
Client: Hello Server!
```

`Client console`
```
Server: Hello Client! Your connection is secure.
```

**TLS communication established**

If you get a file-not-found error, check that the `.p12` files are in your program's working directory. If the handshake fails, check the certificate, truststore password, hostname and port.

## 6. How does the complete secure connection work?
Let's connect all the concepts you have learned in Chapter 8.


![Unit8.6 Fig3](../Unit8_Images/Unit8.6_Fig3.PNG)

The process is:
1. The server loads its certificate and private key from `server.p12`.
2. The server initializes its `SSLContext`.
3. The server creates an `SSLServerSocket` and waits for connections.
4. The client connects to the server.
5. The TLS handshake begins.
6. The server presents its certificate.
7. The client validates the certificate using its truststore and checks the hostname.
8. The TLS protocol negotiates cryptographic parameters and establishes shared session keys.
9. Both sides exchange encrypted application data.

**Remember:** the certificate authenticates the server; the TLS key agreement establishes shared secrets used to protect the connection. The server's private key is not simply sent to the client.

## 7. Important methods of SSLServerSocket
|Method	|Purpose|
|-------|-------|
|accept()	|Waits for an incoming connection|
|getEnabledProtocols()|	Returns enabled TLS protocols|
|setEnabledProtocols()|	Configures enabled TLS protocols|
|getEnabledCipherSuites()|	Returns enabled cipher suites|
|setEnabledCipherSuites()|	Configures cipher suites|
|setNeedClientAuth(true)|	Requires client certificate authentication|
|setWantClientAuth(true)|Requests client certificate authentication|
|setUseClientMode()|Configures the mode of newly accepted sockets|

**Important distinction**: `setNeedClientAuth(true)` enables mutual TLS authentication, where the client must also present a certificate. It is not necessary for ordinary one-way server authentication.
