## **Lesson 3.4 — Events and Methods Design Patterns**

# **1. What is an Event in JavaBeans?**

An **event** is an object or notification that represents something that happened within a component.

For example:

- A button is clicked.
- A property value changes.
- A user selects an item.
- A temperature sensor detects a change.

JavaBeans use an event-based communication model.

### **Real-world example**

Imagine a StudentBean that notifies another component whenever the student's marks change.


The communication involves three main participants:

| Participant    | Responsibility                      |
| -------------- | ----------------------------------- |
| Event Source   | Generates the event                 |
| Event Object   | Carries information about the event |
| Event Listener | Receives and handles the event      |

JavaBeans commonly use the **Event Delegation Model**.

The source does not need to know how the listener processes the event. It simply notifies registered listeners.

# **2. Event Delegation Model**

<img src="../BeansImages/Unit3.4_Fig1.PNG" alt="Unit3.4 Fig1"/>

The listener must register with the source to receive notifications.

# **3. JavaBeans Event Design Patterns**

JavaBeans uses naming conventions so introspection tools can recognize event-related methods.

The most common pattern is:

```
public void addXListener(XListener listener);

public void removeXListener(XListener listener);
```

Here, `XListener` represents a listener interface.

For example:

```
public void addStudentListener(StudentListener listener);

public void removeStudentListener(StudentListener listener);
```

These methods allow listeners to subscribe and unsubscribe.

### **Important conventions**

| Pattern             | Meaning                                          |
| ------------------- | ------------------------------------------------ |
| `addXListener()`    | Register a listener                              |
| `removeXListener()` | Remove a listener                                |
| `XListener`         | Listener interface                               |
| `XEvent`            | Event object, typically extending `EventObject`  |
| `fireX()`           | Common helper convention for notifying listeners |

The `fireX()` method is a common implementation convention, not a mandatory introspection naming pattern.

# **4. Event Handling: Complete Java Example**

Let's implement a custom JavaBean event system.

We will create three files:

1. `MarksEvent.java`
2. `MarksListener.java`
3. `StudentBean.java`
4. `Main.java`

## **Step 1: Create an Event Object**

**MarksEvent.java**

```
import java.util.EventObject;

public class MarksEvent extends EventObject {

    private final double oldMarks;
    private final double newMarks;

    public MarksEvent(
            Object source,
            double oldMarks,
            double newMarks) {

        super(source);

        this.oldMarks = oldMarks;
        this.newMarks = newMarks;
    }

    public double getOldMarks() {
        return oldMarks;
    }

    public double getNewMarks() {
        return newMarks;
    }
}
```

`EventObject` is the base class for event objects.

Our event carries the previous marks and the updated marks.

## **Step 2: Create a Listener Interface**

**MarksListener.java**

```
import java.util.EventListener;

public interface MarksListener extends EventListener {

    void marksChanged(MarksEvent event);
}
```

The listener receives notifications when marks change.

Listener interfaces conventionally extend `EventListener`.

## **Step 3: Create the Event Source JavaBean**

**StudentBean.java**

```
import java.util.ArrayList;
import java.util.List;

public class StudentBean {

    private double marks;

    private final List<MarksListener> listeners =
            new ArrayList<>();

    public StudentBean() {
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {

        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException(
                    "Marks must be between 0 and 100");
        }

        double oldMarks = this.marks;

        if (oldMarks == marks) {
            return;
        }

        this.marks = marks;

        MarksEvent event =
                new MarksEvent(this, oldMarks, marks);

        for (MarksListener listener :
                List.copyOf(listeners)) {

            listener.marksChanged(event);
        }
    }

    public synchronized void addMarksListener(
            MarksListener listener) {

        listeners.add(listener);
    }

    public synchronized void removeMarksListener(
            MarksListener listener) {

        listeners.remove(listener);
    }
}
```

This demonstrates the JavaBeans event registration pattern.

`List.copyOf()` creates a snapshot for notification, avoiding iteration directly over the mutable listener list. For a production implementation with concurrent registration and notification, synchronization or a thread-safe listener-management strategy should be designed carefully.

## **Step 4: Register and Receive Events**

**Main.java**

```
public class Main {

    public static void main(String[] args) {

        StudentBean student = new StudentBean();

        student.addMarksListener(event -> {

            System.out.println(
                "Marks changed from " +
                event.getOldMarks() +
                " to " +
                event.getNewMarks()
            );
        });

        student.setMarks(70);
        student.setMarks(85);
    }
}
```

Expected output:

```
Marks changed from 0.0 to 70.0
Marks changed from 70.0 to 85.0
```

## **What happened?**

- `StudentBean` is the event source.
- `MarksEvent` is the event object.
- `MarksListener` is the listener interface.
- `addMarksListener()` registers the listener.
- `setMarks()` fires notifications.

The event model allows one component to notify another without needing to know its detailed implementation.

# **5. Methods Design Patterns in JavaBeans**

Introspection also recognizes properties through standard method naming conventions.

These conventions are often called **design patterns** in JavaBeans.

## **A. Simple property**

```
public String getName();

public void setName(String name);
```

Recognized property: `name`

## **B. Boolean property**

```
public boolean isActive();

public void setActive(boolean active);
```

Recognized property: `active`

## **C. Indexed property**

An indexed property represents multiple values, usually an array.

```
private String[] subjects;

public String[] getSubjects() {
    return subjects;
}

public void setSubjects(String[] subjects) {
    this.subjects = subjects;
}

public String getSubjects(int index) {
    return subjects[index];
}

public void setSubjects(int index, String subject) {
    subjects[index] = subject;
}
```

This allows accessing the entire array or an individual element.

## **D. Event listener pattern**

```
public void addMarksListener(MarksListener listener);

public void removeMarksListener(MarksListener listener);
```

These methods allow event listener registration and removal.

The listener interface name ends with `Listener`, and the two registration methods accept the same listener type. This is the conventional multicast event-source pattern recognized by JavaBeans introspection.



## **E. Ordinary public methods**

```
public void calculateGrade() {
    // Business logic
}
```

This is a normal public method of the bean.

It is not automatically a property accessor or event-registration method, but introspection can discover it as a method.

# **6. Quick Comparison**

| Pattern               | Example                 | What it identifies      |
| --------------------- | ----------------------- | ----------------------- |
| Getter                | `getName()`             | Read property           |
| Setter                | `setName()`             | Write property          |
| Boolean getter        | `isActive()`            | Read boolean property   |
| Indexed getter        | `getSubjects(int)`      | Read array element      |
| Listener registration | `addMarksListener()`    | Register event listener |
| Listener removal      | `removeMarksListener()` | Unregister listener     |
