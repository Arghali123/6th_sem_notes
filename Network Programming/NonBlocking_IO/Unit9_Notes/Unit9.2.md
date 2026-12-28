# Lesson 9.2 — Buffers in Java NIO
## 1. What is a Buffer?
**A Buffer is a container that temporarily stores data while it is being transferred between a program and an I/O source or destination.**

Let's understand with a simple analogy.

Imagine you are transferring water from one tank to another using a bucket.


- First, you collect water in the bucket.
- Then, you carry the bucket.
- Finally, you empty the water into another tank.

A Java NIO Buffer works similarly.

- Data is placed inside a buffer.
- The program reads or processes that data.
- The data is transferred to another destination.

For example, when a server receives a message from a client:

![CompleteFlow](../Unit9_Images/Unit9Roadmap_Fig5.PNG)


1. Client sends data.
2. `SocketChannel` receives the data.
3. Data is stored in a `ByteBuffer`.
4. The server processes the data.
5. The server can send a response using another buffer.

**Why do we need buffers?**

Because Java NIO channels communicate through buffers. Instead of directly transferring data between a channel and individual variables, we use buffers as temporary storage.

## 2. Types of Buffers in Java
Java provides different buffer classes in the `java.nio` package.

|Buffer class	|Stores|
|---------------|------|
|`ByteBuffer`|	Bytes|
|`CharBuffer`|Characters|
|`ShortBuffer`|Short values|
|`IntBuffer`|Integer values|
|`LongBuffer`|	Long values|
|`FloatBuffer`|Float values|
|`DoubleBuffer`|Double values|

> Note: Java does not provide a BooleanBuffer.

For network programming, **ByteBuffer is particularly important because socket channels read and write byte data**.


## 3. Understanding the Three Most Important Buffer Properties
Before learning buffer operations, you must understand three properties:

1. **Capacity**
2. **Position**
3. **Limit**

Let's imagine a buffer with a capacity of 10.
![Unit9.2 fig1](../Unit9_Images/Unit9.2_Fig1.PNG)


#### A. Capacity
Capacity represents the total number of elements a buffer can hold.

For example:
```
ByteBuffer buffer = ByteBuffer.allocate(10);
```

Here:
- Capacity = 10 bytes.
- The buffer can hold 10 bytes.
- Its capacity cannot be changed.

#### B. Position
Position indicates the index of the next element to be read or written.

Initially:
```
Position = 0
```

After writing three bytes:
```
Position = 3
```

The next write will happen at index 3.

#### C. Limit
Limit represents the index of the first element that must not be read or written.

For example:
```
Capacity = 10
Position = 3
Limit = 10
```

You can write only until the limit.

When reading, the limit indicates where readable data ends.

**Remember this relationship**
$$
0 \leq Position \leq Limit \leq Capacity
$$

|Property	|Meaning|
|-----------|-------|
|Capacity	|Total available storage|
|Position	|Next location to read/write|
|Limit	|Boundary for reading/writing|

These three properties control almost every buffer operation.

## 4. Creating Buffers
Java provides three commonly used ways to create a ByteBuffer.

#### A. Using allocate()
Creates a new buffer with a specified capacity.
```
ByteBuffer buffer = ByteBuffer.allocate(10);
```

This creates a buffer with 10 bytes of storage.

Initial state:
```
Capacity = 10
Position = 0
Limit = 10
```

#### B. Using wrap()
Creates a buffer backed by an existing byte array.
```
byte[] data = {10, 20, 30, 40, 50};

ByteBuffer buffer = ByteBuffer.wrap(data);
```

Here, the buffer uses the existing array rather than allocating a separate backing array.

Changes to the buffer's content are reflected in the original array, and vice versa.

#### C. Using allocateDirect()
Creates a direct buffer.
```
ByteBuffer buffer = ByteBuffer.allocateDirect(1024);
```

A direct buffer allows the JVM to make a best effort to perform native I/O operations directly, potentially avoiding intermediate copying.

**When is it useful?**

It may improve performance for certain I/O-intensive workloads, but it can have higher allocation and deallocation costs. It is not automatically faster in every situation.


## 5. Filling and Draining Buffers
This is the heart of buffer operations.

There are two important terms:
- **Filling**: Putting data into a buffer.
- **Draining**: Getting data out of a buffer.
Imagine filling a water bucket and then emptying it.


In Java:
|Operation	|Method|
|-----------|------|
|Fill buffer|	  `put()`|
|Drain buffer|	`get()`|

Let's understand with an example.

#### Step 1: Create a buffer
```
ByteBuffer buffer = ByteBuffer.allocate(5);
```

Initial state:
```
Position = 0
Limit = 5
Capacity = 5
```

Step 2: Fill the buffer
```
buffer.put((byte) 10);
buffer.put((byte) 20);
buffer.put((byte) 30);
```

Now:
```
Position = 3
Limit = 5
Capacity = 5
```

The buffer contains:
![Unit9.2 fig2](../Unit9_Images/Unit9.2_Fig2.PNG)

#### Step 3: Flip the buffer
Now we want to read the data we just wrote.
```
buffer.flip();
```

What does `flip()` do?
- Sets the limit to the current position.
- Sets the position to zero.

New state:
```
Position = 0
Limit = 3
Capacity = 5
```

Why?

Because we have written only three bytes, so only three bytes should be read.

#### Step 4: Drain the buffer
```
while (buffer.hasRemaining()) {
    System.out.println(buffer.get());
}
```

Output:
```
10
20
30
```

The position advances after every read.

**Important buffer methods**
|Method	|Purpose|
|-------|-------|
|`put()`	|Writes one element|
|`get()`	|Reads one element|
|`flip()`	|Switches from filling to draining|
|`clear()`|Prepares buffer for new writing|
|`hasRemaining()`|Checks whether elements remain|
|`remaining()`|Returns limit − position|
|`rewind()`|Moves position back to zero without changing limit|

**Important:** `clear()` does not erase the actual data. It simply resets the buffer's position and limit to prepare for writing again.

## 6. Bulk Methods
So far, we have used `put()` and `get()` to transfer one element at a time.

But what if we want to transfer 100 bytes?

Writing 100 separate `put()` statements would be inconvenient.

Java provides **Bulk Methods** to transfer multiple elements in a single operation.

#### A. Bulk put()
```
byte[] data = {10, 20, 30, 40, 50};

ByteBuffer buffer = ByteBuffer.allocate(5);

buffer.put(data);
```

This puts all five bytes into the buffer.

#### B. Bulk get()
```
buffer.flip();

byte[] result = new byte[5];

buffer.get(result);

System.out.println(Arrays.toString(result));
```

Output:
```
[10, 20, 30, 40, 50]
```

**Other useful bulk methods**
```
buffer.put(data, 0, 3);
```

Copies three elements from the array, starting at index zero.
```
buffer.get(result, 0, 3);
```

Copies three elements from the buffer into the result array, starting at index zero.

**Why are bulk methods useful?**

They make transferring large amounts of data more convenient and can be more efficient than repeatedly calling individual get/put methods.

## 7. Data Conversion
Sometimes network applications need to convert data between different formats.

For example:
- String into bytes.
- Bytes into String.
- Integer into bytes.
- Bytes into integer.

Java provides classes such as `StandardCharsets` and methods of `ByteBuffer` to perform these conversions.

#### A. String to ByteBuffer
Suppose we have:
```
String message = "Hello Java";
```

We want to convert this string into bytes.
```
byte[] bytes = message.getBytes(StandardCharsets.UTF_8);

ByteBuffer buffer = ByteBuffer.wrap(bytes);
```

Now the string is represented as bytes inside the buffer.

#### B. ByteBuffer to String
```
buffer.flip();

String result = StandardCharsets.UTF_8
        .decode(buffer)
        .toString();

System.out.println(result);
```

Output:
```
Hello Java
```

#### C. Integer to ByteBuffer
We can store primitive values directly in a ByteBuffer.
```
ByteBuffer buffer = ByteBuffer.allocate(4);

buffer.putInt(100);
```

An integer requires four bytes.

To retrieve it:
```
buffer.flip();

int number = buffer.getInt();

System.out.println(number);
```

Output:
```
100
```

Other primitive methods include:
|Writing	|Reading|
|-----------|-------|
|`putInt()`	|`getInt()`|
|`putLong()`	|`getLong()`|
|`putFloat()`	|`getFloat()`|
|`putDouble()`|`getDouble()`|
|`putChar()`	|`getChar()`|
|`putShort()`	|`getShort()`|

**Understanding Byte Order**
When converting primitive values into bytes, Java needs to decide the order in which bytes are stored.

Two common byte orders are:
- **Big Endian**: Most significant byte first.
- **Little Endian**: Least significant byte first.
Example:

Suppose the integer is:
```
258
```

Its hexadecimal representation is:
```
00 00 01 02
```

Big Endian:
```
00 00 01 02
```

Little Endian:
```
02 01 00 00
```

Java:
```
ByteBuffer buffer = ByteBuffer.allocate(4);

buffer.order(ByteOrder.BIG_ENDIAN);
buffer.putInt(258);
```

You can also use:
```
buffer.order(ByteOrder.LITTLE_ENDIAN);
```

**Remember**: ByteBuffer uses Big Endian by default.

## 8. View Buffers
This is an interesting feature of Java NIO.

A **View Buffer** allows us to view the same underlying byte data as a different primitive data type.

For example:
- View bytes as integers.
- View bytes as characters.
- View bytes as floats.
- View bytes as doubles.

Simple analogy
Imagine you have a book written in English.

One person reads the book as English text, while another person interprets its encoded data as numbers.

The underlying information is shared, but the way it is interpreted is different.

Similarly, Java allows a ByteBuffer to be viewed as an IntBuffer, CharBuffer, FloatBuffer, etc.


**Example: ByteBuffer to IntBuffer**
```
ByteBuffer byteBuffer = ByteBuffer.allocate(12);

byteBuffer.putInt(100);
byteBuffer.putInt(200);
byteBuffer.putInt(300);

byteBuffer.flip();

IntBuffer intBuffer = byteBuffer.asIntBuffer();

while (intBuffer.hasRemaining()) {
    System.out.println(intBuffer.get());
}
```

Output:
```
100
200
300
```

Notice:
```
byteBuffer.asIntBuffer();
```

It creates an IntBuffer view of the existing ByteBuffer content.

**Important characteristics:**
1. Both buffers share the underlying content.
2. Changing the content through one buffer can affect the other.
3. Their position, limit, and mark are independent.
4. The view starts at the original ByteBuffer's current position.

## 9. Compacting Buffers
Now let's understand `compact()`.

Suppose you receive 10 bytes, but you have read only the first 4 bytes.

There are still 6 unread bytes remaining.

What if you want to make room for additional incoming data without losing those 6 unread bytes?

This is where `compact()` becomes useful.

**Compacting means moving the remaining unread data to the beginning of the buffer.**

**Example**

Suppose the buffer contains:

![Unit9.2 Fig3](../Unit9_Images/Unit9.2_Fig3.PNG)

Java code:
```
ByteBuffer buffer = ByteBuffer.allocate(10);

buffer.put(new byte[]{
    10, 20, 30, 40, 50,
    60, 70, 80, 90, 100
});

buffer.flip();

// Read first four bytes
buffer.get();
buffer.get();
buffer.get();
buffer.get();

// Preserve remaining unread data
buffer.compact();
```

After `compact()`:
```
Position = 6
Limit = 10
Capacity = 10
```

Why position 6?

Because six unread bytes were moved to the beginning, and the next write will happen after those six bytes.

**Difference between clear() and compact():**
|clear()	|compact()|
|-----------|---------|
|Discards the current reading boundary|	Preserves unread data|
|Position becomes 0|Position becomes remaining bytes|
|Limit becomes capacity|	Limit becomes capacity|
|Does not move data	|Moves remaining data to beginning|

This is particularly useful when a network message arrives in multiple pieces.

## 10. Duplicating Buffers
Java provides the `duplicate()` method.

**Duplicating creates a new buffer that shares the same underlying data but has independent position, limit, and mark.**

Imagine you have one notebook and make another reference to the same pages.

Both references can see the same content, but each can maintain its own reading position.
Example
```
ByteBuffer original = ByteBuffer.allocate(5);

original.put(new byte[]{10, 20, 30});

original.flip();

ByteBuffer duplicate = original.duplicate();
```

Now:
```
System.out.println(original.position());
System.out.println(duplicate.position());
```

Output:
```
0
0
```

Let's change the duplicate's position:
```
duplicate.get();

System.out.println(original.position());
System.out.println(duplicate.position());
```

Output:
```
0
1
```

The positions are independent.

But the underlying content is shared.

For example:
```
duplicate.put(0, (byte) 99);

System.out.println(original.get(0));
```

Output:
```
99
```

The original buffer also sees the changed content.

**Remember:**

- Content: Shared.
- Position: Independent.
- Limit: Independent.
- Mark: Independent.

## 11. Slicing Buffers
The `slice()` method creates a new buffer that represents a portion of an existing buffer.

**Slicing means creating a smaller view of the remaining portion of a buffer.**

Let's understand with an example.

Suppose the original buffer contains:
```
10 20 30 40 50 60
```

Now we set:
```
original.position(2);
original.limit(5);
```

The remaining portion is:
```
30 40 50
```

Now create a slice:
```
ByteBuffer slice = original.slice();
```

The new slice contains:
```
30 40 50
```

Its properties:
```
Position = 0
Limit = 3
Capacity = 3
```

**Complete example**
```
ByteBuffer original = ByteBuffer.allocate(6);

original.put(new byte[]{
    10, 20, 30, 40, 50, 60
});

original.position(2);
original.limit(5);

ByteBuffer slice = original.slice();

while (slice.hasRemaining()) {
    System.out.println(slice.get());
}
```

Output:
```
30
40
50
```

**Duplicate vs Slice**

This is a very important exam question.
|Duplicate	|Slice|
|-----------|-----|
|Shares the entire content|	Shares a selected remaining portion|
|Same capacity as original	|Capacity equals original's remaining elements|
|Same initial position and limit|	Starts with position 0|
|Independent position and limit|	Independent position and limit|

Both share the underlying data.

## 12. Marking and Resetting
Java provides two methods:
- `mark()`
- `reset()`

**Marking means remembering the current position of a buffer.**

**Resetting means returning to the previously marked position.**

**Simple analogy**

Imagine reading a book.

You are currently reading page 10.

You place a bookmark there.

You read pages 11, 12, and 13.

Now you want to return to page 10.

You use your bookmark.

Java works similarly.

**Example**
```
ByteBuffer buffer = ByteBuffer.allocate(5);

buffer.put(new byte[]{10, 20, 30, 40, 50});

buffer.flip();

buffer.get();  // Read 10
buffer.get();  // Read 20

buffer.mark(); // Remember current position

buffer.get();  // Read 30
buffer.get();  // Read 40

buffer.reset(); // Return to marked position

System.out.println(buffer.get());
```

Output:
```
30
```

Why?

Because `mark()` remembered the position immediately after reading 20.

`reset()` returned the position to that location.

**Important**: Calling `reset()` without a valid mark throws InvalidMarkException.

## 13. Object Methods
Buffers also provide methods for examining and comparing buffer objects.

Some important methods include:
|Method	|Purpose|
|-------|-------|
|`equals()`	|Checks whether two buffers are equal|
|`compareTo()`|Compares two buffers lexicographically|
|`hashCode()`	|Returns a hash code|
|`toString()`	|Returns a textual representation of the buffer's state|

#### A. equals()
```
ByteBuffer b1 = ByteBuffer.wrap(
    new byte[]{10, 20, 30}
);

ByteBuffer b2 = ByteBuffer.wrap(
    new byte[]{10, 20, 30}
);

System.out.println(b1.equals(b2));
```

Output:
```
true
```

Important: Buffer equality compares the remaining elements, not necessarily the entire underlying storage.

#### B. compareTo()
```
ByteBuffer b1 = ByteBuffer.wrap(
    new byte[]{10, 20, 30}
);

ByteBuffer b2 = ByteBuffer.wrap(
    new byte[]{10, 20, 40}
);

System.out.println(b1.compareTo(b2));
```

The result is negative because the first differing element in `b1` is smaller.

#### C. hashCode()
```
System.out.println(b1.hashCode());
```

Returns the buffer's hash code.

The hash code is based on its remaining elements, so changing its position or content can change the result.

#### D. toString()
```
System.out.println(b1);
```

Provides a textual representation of the buffer, including its state.


## 14. Complete Practical Java Program
Let's bring the concepts together in one runnable program.

Create a Java class named `BufferDemo.java`.

```
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class BufferDemo {

    public static void main(String[] args) {

        // 1. Creating a buffer
        ByteBuffer buffer = ByteBuffer.allocate(10);

        // 2. Filling the buffer
        buffer.put(new byte[]{10, 20, 30, 40, 50});

        System.out.println("Position: " + buffer.position());

        // 3. Flip: prepare for reading
        buffer.flip();

        // 4. Draining the buffer
        System.out.print("Reading: ");

        while (buffer.hasRemaining()) {
            System.out.print(buffer.get() + " ");
        }

        System.out.println();

        // 5. Bulk methods
        ByteBuffer bulk = ByteBuffer.allocate(5);

        bulk.put(new byte[]{1, 2, 3, 4, 5});
        bulk.flip();

        byte[] result = new byte[5];
        bulk.get(result);

        System.out.println("Bulk result: "
                + Arrays.toString(result));

        // 6. Data conversion: String to bytes
        String message = "Hello Java NIO";

        ByteBuffer textBuffer = ByteBuffer.wrap(
                message.getBytes(StandardCharsets.UTF_8)
        );

        String converted = StandardCharsets.UTF_8
                .decode(textBuffer)
                .toString();

        System.out.println("Converted: " + converted);

        // 7. Primitive data conversion
        ByteBuffer numbers = ByteBuffer.allocate(8);

        numbers.putInt(100);
        numbers.putInt(200);

        numbers.flip();

        System.out.println("Integer 1: " + numbers.getInt());
        System.out.println("Integer 2: " + numbers.getInt());

        // 8. View buffer
        ByteBuffer bytes = ByteBuffer.allocate(8);

        bytes.putInt(500);
        bytes.putInt(600);

        bytes.flip();

        IntBuffer view = bytes.asIntBuffer();

        System.out.println("View buffer: "
                + view.get() + ", " + view.get());

        // 9. Compacting
        ByteBuffer compact = ByteBuffer.allocate(6);

        compact.put(new byte[]{10, 20, 30, 40, 50, 60});
        compact.flip();

        compact.get();
        compact.get();

        compact.compact();

        System.out.println("Compact position: "
                + compact.position());

        // 10. Duplicating
        ByteBuffer original = ByteBuffer.wrap(
                new byte[]{10, 20, 30}
        );

        ByteBuffer duplicate = original.duplicate();

        duplicate.position(1);

        System.out.println("Original position: "
                + original.position());

        System.out.println("Duplicate position: "
                + duplicate.position());

        // 11. Slicing
        ByteBuffer source = ByteBuffer.wrap(
                new byte[]{10, 20, 30, 40, 50}
        );

        source.position(1);
        source.limit(4);

        ByteBuffer slice = source.slice();

        System.out.println("Slice: "
                + slice.get() + ", "
                + slice.get() + ", "
                + slice.get());

        // 12. Marking and resetting
        ByteBuffer markBuffer = ByteBuffer.wrap(
                new byte[]{1, 2, 3, 4, 5}
        );

        markBuffer.get();
        markBuffer.mark();

        markBuffer.get();
        markBuffer.get();

        markBuffer.reset();

        System.out.println("After reset: "
                + markBuffer.get());

        // 13. Object methods
        ByteBuffer a = ByteBuffer.wrap(
                new byte[]{1, 2, 3}
        );

        ByteBuffer b = ByteBuffer.wrap(
                new byte[]{1, 2, 3}
        );

        System.out.println("Equal: " + a.equals(b));
        System.out.println("HashCode: " + a.hashCode());
        System.out.println("Buffer: " + a);
    }
}
```


**Expected output**
```
Position: 5
Reading: 10 20 30 40 50
Bulk result: [1, 2, 3, 4, 5]
Converted: Hello Java NIO
Integer 1: 100
Integer 2: 200
View buffer: 500, 600
Compact position: 4
Original position: 0
Duplicate position: 1
Slice: 20, 30, 40
After reset: 2
Equal: true
HashCode: [calculated by JVM]
Buffer: java.nio.HeapByteBuffer[pos=0 lim=3 cap=3]
```
The hash code is calculated by the JVM and may differ between buffer states or Java implementations.

## 15. Complete Lesson 9.2 Revision Table
Here is a quick revision of everything we covered.
|Topic	|Important method|	Purpose|
|-------|----------------|---------|
|Creating|`allocate()`|Creates a buffer|
|Creating|`wrap()`	|Wraps an existing array|
|Direct buffer|	`allocateDirect()`|	Creates direct buffer|
|Filling|	`put()`|	Inserts data|
|Draining|	`get()`|	Retrieves data|
|Bulk methods|	`put(array)`, `get(array)`|	Transfers multiple elements|
|Data conversion|	`putInt()`, `getInt()`|	Converts primitive data|
|Data conversion|	`encode()`, `decode()`|	Converts text and bytes|
|View buffers|	`asIntBuffer()`|	Views bytes as integers|
|Compacting	|`compact()`|	Preserves unread data|
|Duplicating|	`duplicate()`|	Creates another buffer view|
|Slicing|`slice()`|	Creates a view of remaining data|
|Marking|	`mark()`|	Remembers position|
|Resetting|	`reset()`	|Restores marked position|
|Object methods|	`equals()`, `compareTo()`|	Compares buffers|

### The four methods you must never confuse
![Unit9.2 Fig4](../Unit9_Images/Unit9.2_Fig4.PNG)
