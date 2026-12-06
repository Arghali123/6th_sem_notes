# **Lesson 8.3: Event Handlers**

## **1. What are Event Handlers?**

An **Event Handler** is a mechanism that executes specific code when a particular event occurs in a program.

In Java secure socket programming, event handlers allow us to respond to important events during secure communication.

For example:

Imagine that a Java client connects to a secure server.

Several things can happen:

1. The client establishes a connection.
2. The TLS handshake completes.
3. The server's identity is verified.
4. The secure session becomes available.
5. The connection eventually closes.

We may want our application to execute some code when the TLS handshake completes.

This is where event handlers become useful.

## **2. Why do we need Event Handlers?**

Suppose you are developing a secure banking application.

When a client establishes a TLS connection, you may want to:

- Display a successful handshake message.
- Identify the negotiated TLS protocol.
- Identify the selected cipher suite.
- Record connection information in a log.
- Continue application communication only after successful negotiation.

Instead of repeatedly checking whether the handshake has completed, Java provides an event-listener mechanism.


The basic process is:

1. Register an event listener.
2. An event occurs.
3. Java notifies the registered listener.
4. The listener executes its event-handling method.

## **3. Important Java event-handling classes**

For TLS socket programming, the most important event-related classes are:

| Class / Interface            | Purpose                                                      |
| ---------------------------- | ------------------------------------------------------------ |
| `HandshakeCompletedListener` | Receives TLS handshake completion notifications.             |
| `HandshakeCompletedEvent`    | Contains information about the completed handshake.          |
| `SSLSession`                 | Provides information about the negotiated TLS session.       |
| `SSLSocket`                  | Provides methods to register and remove handshake listeners. |

The two most important elements of this lesson are:

**A.&#x20;**`HandshakeCompletedListener`

It is an interface that listens for TLS handshake completion events.

It provides this method:

```
void handshakeCompleted(HandshakeCompletedEvent event);
```

**B.&#x20;**`HandshakeCompletedEvent`

This event object contains information about the completed TLS handshake.

For example:

```
event.getSession();
event.getSocket();
```

These allow us to access the negotiated session and the socket associated with the event.

## **4. Understanding the event-handling process**

Let's understand how these components work together.

**1. SSLSocket**

Creates a secure connection

**2. addHandshakeCompletedListener()**

Registers the event listener

**3. TLS Handshake**

Client and server negotiate security parameters

**4. HandshakeCompletedEvent**

Java generates a completion notification

**5. handshakeCompleted()**

Your event-handling code executes

The important method for registering a listener is:

```
socket.addHandshakeCompletedListener(listener);
```

And the method that Java calls when the handshake completes is:

```
public void handshakeCompleted(
    HandshakeCompletedEvent event) {

    System.out.println("Handshake completed!");
}
```

The listener must be registered before the handshake if you want to receive notification of the initial handshake.



## **5. Practical example: Handling TLS handshake events**

Let's build a complete Java application.

**Project:** `SecureEventHandler`

**File:** `SecureClient.java`

Our program will:

1. Connect to a secure server.
2. Register an event listener.
3. Start the TLS handshake.
4. Receive the handshake completion event.
5. Display the TLS protocol and cipher suite.

```

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.HandshakeCompletedListener;
import javax.net.ssl.HandshakeCompletedEvent;
import javax.net.ssl.SSLSession;

import java.io.IOException;

public class SecureClient {

    public static void main(String[] args) {

        String host = "example.com";
        int port = 443;

        try {
            // Step 1: Create socket factory
            SSLSocketFactory factory =
                (SSLSocketFactory) SSLSocketFactory.getDefault();

            // Step 2: Create secure socket
            try (SSLSocket socket =
                     (SSLSocket) factory.createSocket(host, port)) {

                // Step 3: Enable hostname verification
                SSLParameters parameters = socket.getSSLParameters();

                parameters.setEndpointIdentificationAlgorithm("HTTPS");

                socket.setSSLParameters(parameters);

                // Step 4: Create event listener
                HandshakeCompletedListener listener =
                    new HandshakeCompletedListener() {

                    @Override
                    public void handshakeCompleted(
                            HandshakeCompletedEvent event) {

                        System.out.println(
                            "\nTLS Handshake Completed!"
                        );

                        // Get the negotiated session
                        SSLSession session = event.getSession();

                        System.out.println(
                            "Protocol: " + session.getProtocol()
                        );

                        System.out.println(
                            "Cipher Suite: " +
                            session.getCipherSuite()
                        );

                        System.out.println(
                            "Peer: " + event.getSocket().getInetAddress()
                        );
                    }
                };

                // Step 5: Register the event listener
                socket.addHandshakeCompletedListener(listener);

                System.out.println("Connecting to server...");

                // Step 6: Start TLS handshake
                socket.startHandshake();

                System.out.println(
                    "\nSecure communication is ready!"
                );

                // Step 7: Remove listener when no longer needed
                socket.removeHandshakeCompletedListener(listener);
            }

        } catch (IOException e) {

            System.out.println("Connection failed!");
            e.printStackTrace();
        }
    }
}

```

## **6. Explanation of the important code**

Let's understand the most important parts.

### **A. Creating the event listener**

```
HandshakeCompletedListener listener =
    new HandshakeCompletedListener() {

    @Override
    public void handshakeCompleted(
            HandshakeCompletedEvent event) {

        System.out.println("TLS Handshake Completed!");
    }
};
```

Here:

- `HandshakeCompletedListener` is the interface.
- `listener` is our listener object.
- `handshakeCompleted()` is the method implemented by our application.
- `event` contains information about the completed handshake.

Whenever Java notifies this listener, the method executes.

### **B. Registering the listener**

```
socket.addHandshakeCompletedListener(listener);
```

This registers our listener with the secure socket.

Without registration, our listener will not receive the socket's handshake-completion notification.

### **C. Starting the handshake**

```
socket.startHandshake();
```

This initiates the TLS handshake.

For the initial handshake, this method is synchronous: it returns after the handshake completes successfully, or throws an exception if it fails.

The completion event is also delivered to the registered listener.

### **D. Getting session information**

```
SSLSession session = event.getSession();
```

We retrieve the negotiated TLS session from the event.

Then:

```
session.getProtocol();
session.getCipherSuite();
```

These display the negotiated security protocol and cipher suite.

### **E. Removing the listener**

```
socket.removeHandshakeCompletedListener(listener);
```

This unregisters the listener.

It is useful when the listener is no longer needed, especially in long-lived connections.



## **7. Understanding the expected output**

When the connection succeeds, you should see something similar to:

```
Connecting to server...

TLS Handshake Completed!

Protocol: TLSv1.3
Cipher Suite: TLS_AES_128_GCM_SHA256
Peer: example.com/93.184.216.34

Secure communication is ready!
```

The IP address, TLS version, and cipher suite can vary.

**Notice something important:** The message `TLS Handshake Completed!` is printed from inside the event handler, not directly from the main method.

That is the central concept of event handling.

## **8. Lambda expression alternative**

Since `HandshakeCompletedListener` is a functional interface, Java also allows us to implement it using a lambda expression.

Instead of writing the anonymous class:

```
HandshakeCompletedListener listener =
    new HandshakeCompletedListener() {

        @Override
        public void handshakeCompleted(
                HandshakeCompletedEvent event) {

            System.out.println("Handshake completed!");
        }
    };
```

We can write:

```
HandshakeCompletedListener listener = event -> {

    System.out.println("Handshake completed!");

    SSLSession session = event.getSession();

    System.out.println(session.getProtocol());

    System.out.println(session.getCipherSuite());
};
```

Both approaches perform the same task.

**My recommendation:** Understand the anonymous class first because it makes the interface implementation clear. Then use lambdas to write shorter Java code.

## **9. Important methods to remember**

| Method                               | Purpose                                    |
| ------------------------------------ | ------------------------------------------ |
| `addHandshakeCompletedListener()`    | Registers a listener.                      |
| `removeHandshakeCompletedListener()` | Removes a registered listener.             |
| `handshakeCompleted()`               | Handles handshake completion.              |
| `event.getSession()`                 | Retrieves the TLS session.                 |
| `event.getSocket()`                  | Retrieves the associated secure socket.    |
| `event.getCipherSuite()`             | Retrieves the negotiated cipher suite.     |
| `event.getPeerPrincipal()`           | Retrieves the authenticated peer identity. |

One important programming practice: keep event-handler code short. Avoid lengthy operations inside the callback because they can interfere with TLS handshake processing.


## **10. Lesson 8.3 summary**

Let's revise the important concepts:

- Event handlers execute code in response to events.
- `HandshakeCompletedListener` listens for TLS handshake completion.
- `HandshakeCompletedEvent` contains information about the completed handshake.
- `addHandshakeCompletedListener()` registers the listener.
- `removeHandshakeCompletedListener()` unregisters it.
- `handshakeCompleted()` contains our event-handling logic.
- `SSLSession` provides negotiated security information.

**Remember this relationship:**

<img src="../Unit8_Images/Unit8.3_Fig1.PNG" alt="Unit8.3 Fig1"/>
