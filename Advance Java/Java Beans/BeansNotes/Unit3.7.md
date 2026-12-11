# **1. What is Persistence?**

**Persistence** is the ability to save an object's state so it can be recovered later—even after the application has stopped.

For example, suppose a JavaBean represents a user's settings:

- Username: `alex`
- Theme: `dark`
- Notifications: `true`

Without persistence, these values may disappear when the program ends. With persistence, the bean's state can be saved and loaded again.

<img src="../BeansImages/Unit3.7_Fig1.PNG" alt="Unit3.7 Fig1"/>

### **Why do we need it?**

- Preserve application settings.
- Save object state between program executions.
- Store and restore bean configurations.
- Transfer or archive object state.

## **2. Two common persistence approaches**

JavaBeans persistence can be implemented using different mechanisms.

| Mechanism                 | Format   | Main classes                                              |
| ------------------------- | -------- | --------------------------------------------------------- |
| Java Object Serialization | Binary   | `Serializable`, `ObjectOutputStream`, `ObjectInputStream` |
| JavaBeans XML Persistence | XML/text | `XMLEncoder`, `XMLDecoder`                                |

JavaBeans documentation describes serialization as a persistence mechanism, while `XMLEncoder` is a textual alternative for archiving JavaBean property state.

# **3. Java Serialization**

## **What is Serialization?**

Serialization converts an object's state into a byte stream so it can be stored or transmitted.

**Deserialization** reconstructs an object from that stream.

### **Important classes and interface**

- `Serializable`: marker interface that enables default serialization.
- `ObjectOutputStream`: writes objects.
- `ObjectInputStream`: reads objects.
- `transient`: excludes a field from default serialization.
- `serialVersionUID`: helps identify compatible serialized class versions.

The `Serializable` interface has no methods to implement; it marks a class as serializable.



## **4. Complete example — Serializable JavaBean**

### **StudentBean.java**

```

import java.io.Serializable;

public class StudentBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private int age;
    private transient String temporaryToken;

    public StudentBean() {
    }

    public StudentBean(String name, int age, String temporaryToken) {
        this.name = name;
        this.age = age;
        this.temporaryToken = temporaryToken;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getTemporaryToken() {
        return temporaryToken;
    }

    public void setTemporaryToken(String temporaryToken) {
        this.temporaryToken = temporaryToken;
    }

    @Override
    public String toString() {
        return "StudentBean{name='" + name +
                "', age=" + age +
                ", temporaryToken='" + temporaryToken + "'}";
    }
}

```

### **PersistenceDemo.java**

```

import java.io.*;

public class PersistenceDemo {

    public static void main(String[] args) {

        StudentBean student =
                new StudentBean("Alex", 22, "TEMP-123");

        // Save the bean
        try (ObjectOutputStream out =
                     new ObjectOutputStream(
                             new FileOutputStream("student.ser"))) {

            out.writeObject(student);
            System.out.println("Bean saved.");

        } catch (IOException e) {
            e.printStackTrace();
        }

        // Restore the bean
        try (ObjectInputStream in =
                     new ObjectInputStream(
                             new FileInputStream("student.ser"))) {

            StudentBean restored =
                    (StudentBean) in.readObject();

            System.out.println("Restored: " + restored);

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}

```

### **Output**

```
Bean saved.
Restored: StudentBean{name='Alex', age=22, temporaryToken='null'}
```

Notice that `temporaryToken` becomes `null` because it is marked `transient`.

### **Flow**

<img src="../BeansImages/Unit3.7_Fig2.PNG" alt="Unit3.7 Fig2"/>

# **5. JavaBeans XML Persistence**

JavaBeans also supports persistence through XML.

The main classes are:

- `XMLEncoder` — writes bean state to XML.
- `XMLDecoder` — reads XML and reconstructs objects.

`XMLEncoder` is designed to archive JavaBean graphs through public properties and is often more resilient to implementation changes than binary serialization.

## **Example**

Use the same `StudentBean` class, but for this XML example it does **not** need to implement `Serializable`.

### **SaveBeanXML.java**

```

import java.beans.XMLEncoder;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;

public class SaveBeanXML {

    public static void main(String[] args) throws Exception {

        StudentBean student = new StudentBean();
        student.setName("Alex");
        student.setAge(22);

        try (XMLEncoder encoder =
                     new XMLEncoder(
                             new BufferedOutputStream(
                                     new FileOutputStream("student.xml")))) {

            encoder.writeObject(student);
        }

        System.out.println("Bean saved as XML.");
    }
}

```

### **RestoreBeanXML.java**

```

import java.beans.XMLDecoder;
import java.io.BufferedInputStream;
import java.io.FileInputStream;

public class RestoreBeanXML {

    public static void main(String[] args) throws Exception {

        try (XMLDecoder decoder =
                     new XMLDecoder(
                             new BufferedInputStream(
                                     new FileInputStream("student.xml")))) {

            StudentBean student =
                    (StudentBean) decoder.readObject();

            System.out.println(student.getName());
            System.out.println(student.getAge());
        }
    }
}

```

Output:

```
Alex
22
```

The bean convention—no-argument constructor and public getters/setters—helps the default XML persistence mechanism reconstruct the bean. More complex classes may require a custom `PersistenceDelegate`.

**Security:** Only decode XML you trust. `XMLDecoder` interprets encoded statements to reconstruct objects; never treat arbitrary user-supplied XML as safe.

## **6. Serialization vs XML Persistence**

| Feature                   | Java Serialization                         | XML Persistence                                        |
| ------------------------- | ------------------------------------------ | ------------------------------------------------------ |
| Output                    | Binary bytes                               | Readable XML                                           |
| APIs                      | `ObjectOutputStream` / `ObjectInputStream` | `XMLEncoder` / `XMLDecoder`                            |
| Typical class requirement | Implements `Serializable`                  | Bean properties and accessible construction            |
| Human-readable            | No                                         | Yes                                                    |
| Best suited for           | Java object stream use cases               | Bean state archives and configuration-like persistence |

## **7. Key points to remember**

- Persistence saves object state for later restoration.
- `Serializable` is a marker interface.
- `ObjectOutputStream.writeObject()` saves an object.
- `ObjectInputStream.readObject()` restores it.
- `transient` fields are skipped by default serialization.
- `XMLEncoder` and `XMLDecoder` provide JavaBeans XML persistence.
- Persistence is not the same as storing relational data in PostgreSQL; database persistence is handled through JDBC/ORM and is a different design concern.
