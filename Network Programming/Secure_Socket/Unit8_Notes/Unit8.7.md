# **Lesson 8.7 — Configuring SSLServerSockets**

This is the final lesson of **Chapter 8: Secure Socket**.

We'll study three important areas:

1. Choosing and configuring TLS cipher suites.
2. SSL/TLS session management on the server.
3. Configuring client mode on `SSLServerSocket`.

By the end, you'll understand how to control the security settings of a Java TLS server.

## **1. Choosing and configuring cipher suites**

### **What is a cipher suite?**

A **cipher suite** is a collection of cryptographic algorithms that TLS uses to secure communication between a client and a server.

Think of it as a security package that determines how communication is protected.

For example:

```plaintext
TLS_AES_128_GCM_SHA256
```

This TLS 1.3 cipher suite specifies:

- `AES_128` — encryption using AES with a 128-bit key.
- `GCM` — an authenticated encryption mode that also protects data integrity.
- `SHA256` — SHA-256 hash function used in the suite's authentication/key-derivation construction.

A cipher suite helps determine how the TLS connection is protected. The client and server negotiate a mutually supported suite during the TLS handshake. If they have no suitable suite in common, the handshake fails.

### **Why configure cipher suites?**

Imagine your server supports several security options. You may want to restrict connections to approved, modern cryptographic options rather than allow outdated or weak ones.

Java provides these important methods:

| Method                       | Purpose                                            |
| ---------------------------- | -------------------------------------------------- |
| `getSupportedCipherSuites()` | Lists all cipher suites supported by the provider. |
| `getEnabledCipherSuites()`   | Lists currently enabled suites.                    |
| `setEnabledCipherSuites()`   | Selects which supported suites are enabled.        |

### **Example**

```java
// Get supported cipher suites
String[] supported =
        serverSocket.getSupportedCipherSuites();

// Display supported suites
for (String suite : supported) {
    System.out.println(suite);
}

// Display currently enabled suites
System.out.println("Enabled cipher suites:");

for (String suite :
        serverSocket.getEnabledCipherSuites()) {
    System.out.println(suite);
}
```

To enable only a particular TLS 1.3 cipher suite, first check whether the provider supports it:

```java
String desiredSuite = "TLS_AES_128_GCM_SHA256";

boolean supportedSuite =
        Arrays.asList(
            serverSocket.getSupportedCipherSuites()
        ).contains(desiredSuite);

if (supportedSuite) {
    serverSocket.setEnabledCipherSuites(
            new String[]{desiredSuite}
    );
}
```

Required import:

```java
import java.util.Arrays;
```



Important

&#x20;If the suite is not supported, do not try to force it. Also, enabling a suite does not guarantee it will be selected; the peer, protocol version, certificates and provider restrictions all matter.



**Practical recommendation:** For ordinary applications, prefer Java's secure default cipher-suite configuration. Customize it only when you have a specific security or compatibility requirement.

## **2. SSL/TLS session management**

You already studied `SSLSession`, `SSLSessionContext` and `SSLContext` in Lesson 8.4. Now let's understand how the server socket controls session creation.

### **What is the purpose?**

Suppose the same client connects to your server repeatedly.

Without session resumption, a new connection may need a full TLS handshake. Session resumption can reduce handshake overhead by reusing previously established session security information when supported and permitted by the TLS version and provider.

Java provides:

```java
serverSocket.setEnableSessionCreation(true);
```

This controls whether newly accepted connections are allowed to establish new TLS sessions.

| Setting | Meaning                                                                                  |
| ------- | ---------------------------------------------------------------------------------------- |
| `true`  | New TLS sessions may be created. This is the default.                                    |
| `false` | Only an existing resumable session can be used; otherwise, the handshake cannot succeed. |

### **Example**

```java
// Allow new TLS sessions
serverSocket.setEnableSessionCreation(true);

// Check the setting
System.out.println(
    serverSocket.getEnableSessionCreation()
);
```

Output:

```plaintext
true
```

To disallow new session creation:

```java
serverSocket.setEnableSessionCreation(false);
```

**Important:** Setting it to `false` does not itself enable session resumption or guarantee that a client can reconnect. A suitable existing resumable session must be available.

Also, this setting is different from configuring the session cache's timeout or size through `SSLSessionContext`, which you learned in Lesson 8.4.

### **Simple analogy**

Imagine a hotel:

- `setEnableSessionCreation(true)` — the hotel allows new guests to register.
- `setEnableSessionCreation(false)` — only guests with an existing valid reservation/session can continue.

## **3. Configuring client mode**

You learned about client mode in Lesson 8.5. Let's now see how to configure it directly on `SSLServerSocket`.

Java provides:

```java
serverSocket.setUseClientMode(true);
```

and:

```java
serverSocket.setUseClientMode(false);
```

| Value   | Meaning                                                              |
| ------- | -------------------------------------------------------------------- |
| `true`  | Newly accepted connections use TLS client mode.                      |
| `false` | Newly accepted connections use TLS server mode. This is the default. |

### **Example**

```java
// Configure accepted connections as TLS server mode
serverSocket.setUseClientMode(false);

// Check the mode
System.out.println(
    serverSocket.getUseClientMode()
);
```

Output:

```plaintext
false
```

For a normal web server, you generally keep the default server mode.

**Why does this setting exist?**

In unusual networking designs, a TCP server socket may accept a reverse connection while its accepted TLS connection acts as the TLS client. This is why Java allows this configuration.

Remember: setting client mode does not make the listening `SSLServerSocket` initiate a TCP connection. It changes the TLS role of the sockets returned by `accept()`.

## **4. Client authentication vs client mode**

These two settings are often confused, so let's distinguish them.

### **Client mode**

```java
serverSocket.setUseClientMode(false);
```

Determines whether accepted connections perform the TLS handshake as a client or server.

### **Client authentication**

```java
serverSocket.setNeedClientAuth(true);
```

Requires the client to present its own certificate during the TLS handshake.

This is used in **mutual TLS (mTLS)**, where both sides authenticate each other.

| Client mode                   | Client authentication                                |
| ----------------------------- | ---------------------------------------------------- |
| Determines the TLS role.      | Determines whether a client certificate is required. |
| `setUseClientMode()`          | `setNeedClientAuth()`                                |
| Normally `false` on a server. | Normally not required for ordinary HTTPS.            |

Java also provides:

```java
serverSocket.setWantClientAuth(true);
```

This requests a client certificate but allows the handshake to continue if the client does not provide one. By contrast, `setNeedClientAuth(true)` makes it mandatory.

## **5. Practical example — Configure an SSLServerSocket**

Let's combine the three main topics into the server program from Lesson 8.6.

Add these imports:

```java
import javax.net.ssl.*;
import java.util.Arrays;
import java.util.List;
```

After creating your `SSLServerSocket`, configure it like this:

```java

// 1. Configure supported TLS protocol versions
List<String> protocols = Arrays.stream(
        serverSocket.getSupportedProtocols())
    .filter(p -> p.equals("TLSv1.3") || p.equals("TLSv1.2"))
    .toList();

if (protocols.isEmpty()) {
    throw new IllegalStateException(
            "No supported TLS 1.2 or TLS 1.3 protocol");
}

serverSocket.setEnabledProtocols(
        protocols.toArray(new String[0])
);

// 2. Inspect currently enabled cipher suites
System.out.println("Enabled cipher suites:");

for (String suite : serverSocket.getEnabledCipherSuites()) {
    System.out.println(suite);
}

// 3. Allow new TLS sessions
serverSocket.setEnableSessionCreation(true);

// 4. Configure TLS server mode
serverSocket.setUseClientMode(false);

// 5. Do not require client certificates
serverSocket.setNeedClientAuth(false);

// 6. Display configuration
System.out.println("Enabled protocols: " +
        Arrays.toString(serverSocket.getEnabledProtocols()));

System.out.println("Client mode: " +
        serverSocket.getUseClientMode());

System.out.println("Session creation enabled: " +
        serverSocket.getEnableSessionCreation());

```

This configuration:

1. Enables TLS 1.2 and TLS 1.3, but only if supported by the Java provider.
2. Displays the currently enabled cipher suites without weakening the provider's defaults.
3. Allows new TLS sessions.
4. Keeps accepted connections in server mode.
5. Does not require client certificates.

The code intentionally leaves cipher-suite selection to Java's secure defaults. In a production environment, configure a narrower approved suite list only when you have a specific requirement and have tested compatibility.

## **6. Summary — Important methods**

| Method                       | Purpose                                       |
| ---------------------------- | --------------------------------------------- |
| `getSupportedCipherSuites()` | Lists supported cipher suites.                |
| `getEnabledCipherSuites()`   | Lists enabled cipher suites.                  |
| `setEnabledCipherSuites()`   | Changes enabled cipher suites.                |
| `getSupportedProtocols()`    | Lists supported TLS protocols.                |
| `setEnabledProtocols()`      | Configures enabled TLS protocols.             |
| `setEnableSessionCreation()` | Controls whether new sessions can be created. |
| `setUseClientMode()`         | Configures the TLS role of accepted sockets.  |
| `setNeedClientAuth()`        | Requires client certificate authentication.   |
| `setWantClientAuth()`        | Requests client certificate authentication.   |
