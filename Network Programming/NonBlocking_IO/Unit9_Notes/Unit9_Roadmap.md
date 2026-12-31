## **Unit 9 Roadmap**

| Lesson | Topic                        | 
| ------ | ---------------------------- | 
| 9.1    | [**An Example Client and Server**](Unit9.1.md) | 
| 9.2    | [**Buffers**](Unit9.2.md)                      | 
| 9.3    | [**Channels**](Unit9.3.md)                    | 
| 9.4    | [**Readiness Selection**](Unit9.4.md)         | 

## **1. What is Nonblocking I/O?**

![NonBlocking IO Fig1](../Unit9_Images/Unit9Roadmap_Fig1.PNG)

![NonBlocking IO Fig2](../Unit9_Images/Unit9Roadmap_Fig2.PNG)

![NonBlocking IO Fig3](../Unit9_Images/Unit9Roadmap_Fig3.PNG)

![NonBlocking IO Fig4](../Unit9_Images/Unit9Roadmap_Fig4.PNG)

![NonBlocking IO Fig5](../Unit9_Images/Unit9Roadmap_Fig5.PNG)

**Nonblocking I/O** is a communication technique where a thread can initiate an I/O operation and continue doing other work instead of waiting until the operation completes.

It is particularly useful for servers that manage many simultaneous client connections.

### **Why do we need it?**

Imagine a server handling 10,000 clients.

### **Traditional blocking I/O**

![Traditional Blocking IO](../Unit9_Images/Traditional_IO.PNG)

- Each thread may wait for its client's incoming data.
- Waiting threads consume resources.
- A large number of concurrent connections can become expensive.

### **Nonblocking I/O**

![Nonblocking IO](../Unit9_Images/Non_Blocking_IO.PNG)

- A small number of threads can manage many connections.
- A thread can check which channels are ready.
- It can process available data and move to another connection.

**Important:** Nonblocking I/O does not mean data transfers instantly. It means the I/O operation does not make the calling thread wait for data to become available.

Java NIO supports this through buffers, channels, selectors, and selection keys.

## **2. Traditional I/O vs NIO**

| Traditional I/O               | Java NIO                                 |
| ----------------------------- | ---------------------------------------- |
| Streams                       | Channels                                 |
| Direct read/write operations  | Read/write through buffers               |
| Commonly blocking             | Supports blocking and nonblocking modes  |
| Often thread per connection   | Can multiplex connections with selectors |
| `InputStream`, `OutputStream` | `SocketChannel`, `ByteBuffer`            |
