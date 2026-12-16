# Lesson 8.1: Secure Communication
## 2. What is secure communication?
**Secure communication** means exchanging information between two computers over a network in a way that prevents unauthorized people from reading, modifying, or impersonating the communicating parties.

Let's first understand the problem.

**Example: Normal socket communication**

Imagine that you are using a Java application to send your username and password to a server.

<img src="../Unit8_Images/Unit8.1_Fig1.PNG" alt="Unit8.1 Fig1"/>

Suppose your client sends:
```
Username: daenish
Password: mySecret123
```

With an ordinary, unencrypted socket connection, the transmitted information may be readable if someone can intercept the network traffic.

This is called **eavesdropping.**

**Example: Secure socket communication**

Now imagine that the same application uses TLS.

<img src="../Unit8_Images/Unit8.1_Fig2.PNG" alt="Unit8.1 Fig2"/>


Instead of sending readable information, the client and server establish an encrypted connection.

The intercepted data is not directly readable as the original username and password.

This is the purpose of secure sockets.
## 3. Why do we need secure communication?
There are three fundamental security requirements.

### 1. Confidentiality
Only authorized parties should be able to read the transmitted information.

Example: An attacker intercepts your password but cannot read the encrypted data.

### 2. Integrity
Data must not be modified secretly while travelling across the network.

Example: An attacker cannot silently change a bank transfer amount from Rs. 1,000 to Rs. 10,000.

### 3. Authentication
The communicating parties can verify the identity of the other party.

Example: Your Java client verifies that it is communicating with the legitimate server, not an attacker pretending to be that server.



These three requirements are the foundation of secure network communication.

## 4. What are SSL and TLS?
You will frequently encounter two terms:
- **SSL**: Secure Sockets Layer.
- **TLS**: Transport Layer Security.

Both are cryptographic protocols designed to protect communication over a network.

However, there is an important distinction:
- SSL is an obsolete protocol and should not be used.
- TLS is its modern successor.
- Modern Java applications should use TLS 1.2 or TLS 1.
3, subject to their security requirements and runtime support.

**Important:** Although Java class names still contain `SSL`, such as `SSLSocket` and `SSLServerSocket`, you can use them to establish `TLS` connections.

Java provides this functionality through a technology called **JSSE (Java Secure Socket Extension)**. 


## 5. What is JSSE?
JSSE is Java's framework for implementing secure network communication.

It provides classes that allow Java applications to establish encrypted connections.

Here are the important classes we'll study throughout this chapter:

|Java class|	Purpose|
|----------|-----------|
|`SSLContext`|	Creates and configures the secure communication environment.|
|`SSLSocket`|	Creates a secure client-side connection.|
|`SSLSocketFactory`|	Creates secure client sockets.|
|`SSLServerSocket`|	Accepts secure client connections.|
|`SSLServerSocketFactory`|	Creates secure server sockets.|
|`SSLSession`	|Represents an established TLS session.|
|`KeyManager`|	Manages the local identity and private keys.|
|`TrustManager`|	Determines whether remote certificates are trusted.|

The relationship looks like this:

<img src="../Unit8_Images/Unit8.1_Fig3.PNG" alt="Unit8.1 Fig3"/>

The `SSLContext` is particularly important because it acts as a factory for secure socket factories. 

## 6. How does a secure connection work?
Let's understand the TLS handshake.

Imagine a Java client wants to communicate with a secure server.

<img src="../Unit8_Images/Unit8.1_Fig4.PNG" alt="Unit8.1 Fig4"/>

The simplified process is:

1. **Client Hello:** The client introduces itself and sends supported TLS versions and cryptographic options.
2. **Server Hello:** The server selects compatible security parameters.
3. **Server Authentication:** The server provides its digital certificate.
4. **Certificate Verification:** The client checks whether the certificate is trusted and valid for the server's hostname.
5. **Key Establishment:** Both sides establish shared cryptographic secrets.
6. **Secure Communication:** They exchange encrypted application data.

This is a simplified explanation; TLS 1.2 and TLS 1.3 have different handshake details.

**Remember:** The handshake establishes the security of the connection. It is not the actual application data exchange.

## 7. Important security components
Before writing code, understand these four terms.

### A. Digital Certificate
A digital certificate contains information about an entity's identity and its public key. It is commonly issued and signed by a Certificate Authority (CA).

### B. Public Key and Private Key
These are two mathematically related cryptographic keys.
- Public key: Can be shared with others.
- Private key: Must be kept secret.

### C. KeyStore
A KeyStore stores key material and certificates that an application uses for its own identity.

### D. TrustStore
A TrustStore contains certificates or trusted certificate authorities used to determine which remote identities should be trusted.

A useful distinction:
|KeyStore	|TrustStore|
|-----------|----------|
|Represents your application's identity.|	Helps verify the other party's identity.|
|Commonly contains private keys and certificates.|	Commonly contains trusted certificates.|

Java uses `KeyManager` and `TrustManager` to work with this material. 


## 8. Practical Java example: Creating a secure connection
Now let's write some Java code.

Our goal is to connect a Java client to a public TLS-enabled server and retrieve its HTTP response.


File: `SecureClient.java`

```
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLParameters;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;

public class SecureClient {

    public static void main(String[] args) {

        String host = "example.com";
        int port = 443;

        try {
            // 1. Obtain the default SSL socket factory
            SSLSocketFactory factory =
                (SSLSocketFactory) SSLSocketFactory.getDefault();

            // 2. Create a secure socket
            try (SSLSocket socket =
                     (SSLSocket) factory.createSocket(host, port)) {

                // 3. Enable HTTPS hostname verification
                SSLParameters parameters = socket.getSSLParameters();
                parameters.setEndpointIdentificationAlgorithm("HTTPS");
                socket.setSSLParameters(parameters);

                // 4. Start the TLS handshake
                socket.startHandshake();

                System.out.println("Secure connection established!");

                // 5. Display negotiated security information
                System.out.println(
                    "Protocol: " +
                    socket.getSession().getProtocol()
                );

                System.out.println(
                    "Cipher Suite: " +
                    socket.getSession().getCipherSuite()
                );

                // 6. Send an HTTP request
                PrintWriter writer = new PrintWriter(
                    socket.getOutputStream(), true
                );

                writer.println("GET / HTTP/1.1");
                writer.println("Host: " + host);
                writer.println("Connection: close");
                writer.println();

                // 7. Read the server response
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );

                String response;

                while ((response = reader.readLine()) != null) {
                    System.out.println(response);
                }
            }

        } catch (Exception e) {
            System.out.println("Connection failed!");
            e.printStackTrace();
        }
    }
}
```

## 9. Understanding the code
Let's understand what each important statement does.

|Code	|Explanation|
|-------|-----------|
|`SSLSocketFactory.getDefault()`|	Obtains the default secure socket factory.|
|`createSocket(host, port)`|	Connects to the remote server using a secure socket.|
|`getSSLParameters()`|	Retrieves the socket's TLS configuration.|
|`setEndpointIdentificationAlgorithm("HTTPS")`|	Enables HTTPS hostname verification.|
|`startHandshake()`|	Explicitly starts TLS negotiation.|
|`getSession()`|	Retrieves the established TLS session.|
|`getProtocol()`|	Shows the negotiated TLS protocol.|
|`getCipherSuite()`|	Shows the negotiated cryptographic algorithms.|

**Important security lesson:** When using raw `SSLSocket` for HTTPS, explicitly configure hostname verification. Certificate trust alone does not establish that the certificate belongs to the hostname you intended to contact.

This example uses Java's default trust configuration. If the server's certificate cannot be validated, the connection will fail.

## 10. Expected output
The exact output depends on the server and your Java runtime, but you should see something similar to:
```
Secure connection established!

Protocol: TLSv1.3

Cipher Suite: TLS_AES_128_GCM_SHA256

HTTP/1.1 200 OK
Content-Type: text/html
...
```

The negotiated protocol and cipher suite may differ.
