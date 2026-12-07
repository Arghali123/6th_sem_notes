# **Lesson 8.4 – Session Management**

## **1. What is TLS Session Management?**

**TLS Session Management** is the process of maintaining and reusing security-related session information between a client and a server to avoid repeating the full TLS handshake unnecessarily.

When a Java client connects to a secure server, the TLS handshake establishes cryptographic parameters and keys.

If the client reconnects later, TLS may allow it to resume a previous session or reuse security state, depending on the TLS version and server configuration.

This can improve performance by reducing handshake overhead.


### **Simple real-world example**

Imagine you visit an online shopping website.

1. Your browser establishes a secure TLS connection.
2. The server and browser negotiate cryptographic settings.
3. You browse multiple pages.
4. Later, you reconnect to the same server.
5. TLS may resume security state rather than performing a completely new full handshake.

This is one of the reasons session management matters.

## **2. Why is session management needed?**

TLS session management offers several benefits:

| Benefit            | Explanation                                                      |
| ------------------ | ---------------------------------------------------------------- |
| Performance        | Can reduce the cost of repeated handshakes.                      |
| Lower latency      | Session resumption may require fewer handshake round trips.      |
| Reduced processing | Avoids some repeated cryptographic negotiation work.             |
| Scalability        | Can help servers handle repeated secure connections efficiently. |

**Important:** Session resumption is not guaranteed. It depends on TLS version, server support, session tickets or identifiers, configuration, and whether the necessary session state remains available.

## **3. Important TLS session concepts**

Before coding, let's distinguish three related concepts.


**A. Session Resumption**

Reusing previously negotiated TLS security state to reduce the cost of a subsequent connection when supported and accepted.


**B. Session Cache**

A collection of session information that may be retained to enable session reuse. Java exposes cache controls through `SSLSessionContext`.


**C. Session Tickets**

TLS can use encrypted tickets to support resumption without requiring the server to retain all session state in a conventional cache.

Java's JSSE documentation describes session state as being associated with an `SSLContext`. Sockets created through factories from the same context can share session state.



## **4. Important Java classes**

| Class               | Role                                                         |
| ------------------- | ------------------------------------------------------------ |
| `SSLSession`        | Represents negotiated TLS session information.               |
| `SSLSessionContext` | Manages a collection of sessions and session-cache policies. |
| `SSLContext`        | Holds shared TLS configuration and session state.            |
| `SSLSocket`         | Uses TLS to communicate with a peer.                         |

### **SSLSession**

You can obtain the session from a secure socket:

```
SSLSession session = socket.getSession();
```

Useful methods:

```
session.getId();
session.getProtocol();
session.getCipherSuite();
session.getCreationTime();
session.getLastAccessedTime();
session.isValid();
session.invalidate();
```

### **SSLSessionContext**

This interface allows you to manage session cache policies.

```
SSLSessionContext context =
    sslContext.getClientSessionContext();
```

Important methods include:

```
context.setSessionTimeout(1800);
context.setSessionCacheSize(500);
```

Here:

- `1800` means a 30-minute timeout.
- `500` is the configured maximum cache size.

These settings are limits/policies, not a promise that 500 sessions will be retained or resumed.

Oracle Java 17 documents the default JSSE session timeout as 86,400 seconds (24 hours) and the default cache-size setting as 20,480, unless configured otherwise.



## **5. Complete Java example: Managing TLS session context**

Let's create a Java client that configures TLS session cache policies and inspects the session information.

**File:** `SessionManagementClient.java`

```

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSessionContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLParameters;

import java.io.IOException;

public class SessionManagementClient {

    public static void main(String[] args) {

        String host = "example.com";
        int port = 443;

        try {
            // 1. Obtain the default SSLContext
            SSLContext context = SSLContext.getDefault();

            // 2. Get the client-side session context
            SSLSessionContext sessionContext =
                context.getClientSessionContext();

            // 3. Configure session cache policies
            sessionContext.setSessionTimeout(1800);
            sessionContext.setSessionCacheSize(500);

            System.out.println("Session timeout: "
                + sessionContext.getSessionTimeout());

            System.out.println("Session cache size: "
                + sessionContext.getSessionCacheSize());

            // 4. Obtain factory from the SAME context
            SSLSocketFactory factory =
                context.getSocketFactory();

            // 5. Create secure client socket
            try (SSLSocket socket =
                    (SSLSocket) factory.createSocket(host, port)) {

                // 6. Enable hostname verification
                SSLParameters parameters =
                    socket.getSSLParameters();

                parameters.setEndpointIdentificationAlgorithm("HTTPS");

                socket.setSSLParameters(parameters);

                // 7. Start TLS handshake
                socket.startHandshake();

                // 8. Obtain session
                SSLSession session = socket.getSession();

                System.out.println("\nSession Information");

                System.out.println("Protocol: "
                    + session.getProtocol());

                System.out.println("Cipher Suite: "
                    + session.getCipherSuite());

                System.out.println("Peer Host: "
                    + session.getPeerHost());

                System.out.println("Session Valid: "
                    + session.isValid());

                System.out.println("Creation Time: "
                    + session.getCreationTime());

                System.out.println("Last Accessed: "
                    + session.getLastAccessedTime());
            }

        } catch (Exception e) {
            System.out.println("TLS session error!");
            e.printStackTrace();
        }
    }
}

```

### **Explanation**

**Step 1 – Obtain SSLContext**

```
SSLContext context = SSLContext.getDefault();
```

The context contains shared TLS configuration and session state.

**Step 2 – Get client session context**

```
SSLSessionContext sessionContext =
    context.getClientSessionContext();
```

This accesses the session context used for client-side session management.

**Step 3 – Set session timeout**

```
sessionContext.setSessionTimeout(1800);
```

This configures a 30-minute session timeout policy.

Expired sessions are invalidated and cannot be resumed.

**Step 4 – Configure cache size**

```
sessionContext.setSessionCacheSize(500);
```

This sets the cache size limit.

**Step 5 – Create socket from the same context**

```
SSLSocketFactory factory = context.getSocketFactory();
```

Using this context's factory for subsequent connections to the same peer gives JSSE the opportunity to reuse session state.

**Important:** Merely creating another socket doesn't prove that session resumption occurred. You must not assume it; resumption is negotiated and depends on provider/server behavior.

## **6. Demonstrating repeated connections**

One of the most important concepts in session management is **reusing the same SSLContext across connections**.

Here's a compact demonstration:

```

import javax.net.ssl.*;

public class SessionReuseDemo {

    public static void main(String[] args) throws Exception {

        SSLContext context = SSLContext.getDefault();

        SSLSocketFactory factory = context.getSocketFactory();

        for (int i = 1; i <= 2; i++) {

            try (SSLSocket socket =
                     (SSLSocket) factory.createSocket(
                         "example.com", 443)) {

                SSLParameters parameters =
                    socket.getSSLParameters();

                parameters.setEndpointIdentificationAlgorithm(
                    "HTTPS"
                );

                socket.setSSLParameters(parameters);

                socket.startHandshake();

                SSLSession session = socket.getSession();

                System.out.println("Connection " + i);
                System.out.println("Protocol: "
                    + session.getProtocol());
                System.out.println("Session valid: "
                    + session.isValid());
                System.out.println("Session ID length: "
                    + session.getId().length);
            }
        }
    }
}

```

### **What is happening?**

- Both connections use the same `SSLContext`.
- Both sockets are created by its socket factory.
- JSSE may reuse/resume session state if the server and TLS implementation support it.
- Each connection still has its own socket.

**Do not conclude that resumption happened just because the session IDs are equal or the sessions are valid.** The example inspects sessions but does not reliably prove whether a full handshake or resumed handshake occurred. Provider-specific TLS diagnostics or server-side observability can help confirm that.

### **TLS 1.2 vs TLS 1.3**

**TLS 1.2**

Session resumption may use session IDs or session tickets. A resumed handshake can avoid some of the work of a full handshake.

**TLS 1.3**

Resumption commonly uses PSK-based mechanisms and tickets. Tickets can arrive after the initial handshake, so a client may need to process them before a later connection can resume.

Java's JSSE guide documents stateless session resumption using encrypted session tickets, which can reduce server-side session-cache requirements.



## **7. Invalidating a TLS session**

Sometimes we want a session to no longer be eligible for reuse.

Java provides:

```
session.invalidate();
```

Example:

```

SSLSession session = socket.getSession();

System.out.println("Before: " + session.isValid());

session.invalidate();

System.out.println("After: " + session.isValid());

```

Conceptually, invalidation prevents future connections from resuming or joining that session.

**Important:** Invalidating a session does not immediately terminate an already-established connection using it. Existing connections can continue until they are closed.


## **8. SSLSession application values**

`SSLSession` also offers methods for associating application-layer values with a session object.

```
session.putValue("user", "student");

String user = (String) session.getValue("user");

System.out.println(user);

session.removeValue("user");
```

Output:

```
student
```

These methods are not equivalent to HTTP session storage, nor do they automatically transmit application data to the remote peer.

They bind values to the local session representation.

Use them only when that association is appropriate; don't treat them as a distributed login/session mechanism.

## **9. Important exam distinctions**

| Concept                 | Meaning                                             |
| ----------------------- | --------------------------------------------------- |
| `SSLSession`            | Represents session information.                     |
| `SSLSessionContext`     | Manages session collection/cache policy.            |
| `SSLContext`            | Shared TLS configuration and session-state context. |
| `setSessionTimeout()`   | Configures session timeout policy.                  |
| `setSessionCacheSize()` | Configures cache-size limit.                        |
| `invalidate()`          | Invalidates session for future reuse.               |
| Session resumption      | Negotiated reuse of previous TLS security state.    |

### **Quick revision**

- A TLS session can span multiple sequential or simultaneous connections.
- One TLS connection uses one session at a time.
- Session resumption can improve performance.
- Session resumption is not guaranteed.
- Reusing the same `SSLContext` is important for JSSE-managed session state.
- Session invalidation does not close existing sockets.
