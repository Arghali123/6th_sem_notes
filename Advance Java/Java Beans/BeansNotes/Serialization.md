# **1. Why do we implement&#x20;**`Serializable`**&#x20;in JavaBeans?**

## **A. What is serialization?**

**Serialization** is the process of converting a Java object's state into a byte stream.

Why do we need this?

Normally, Java objects exist in memory (RAM). When an application terminates, those objects are lost unless their state has been saved somewhere.

Serialization allows us to save an object's state so that it can be reconstructed later.

For example, imagine we have a StudentBean:

```
StudentBean student = new StudentBean();

student.setStudentId(101);
student.setStudentName("Rahul");
student.setEmail("rahul@gmail.com");
```

We want to save this object's state into a file.

Instead of manually writing every property to the file, Java provides serialization.

## **B. What is&#x20;**`Serializable`**?**

`Serializable` is a marker interface available in:

```
java.io.Serializable
```

A marker interface does not declare methods. It tells Java's serialization mechanism that instances of the class are eligible for serialization.

```
public class StudentBean implements Serializable {
    // Properties and methods
}
```

**Important:** Implementing `Serializable` does not automatically save an object. You still need to perform the serialization operation.

## **C. Complete serialization example**

Let's actually save our StudentBean into a file.

**StudentBean.java**

```
import java.io.Serializable;

public class StudentBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private int studentId;
    private String studentName;

    public StudentBean() {
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
}
```

**Main.java**

```
import java.io.*;

public class Main {

    public static void main(String[] args) {

        StudentBean student = new StudentBean();

        student.setStudentId(101);
        student.setStudentName("Rahul");

        // Serialization: save object to file
        try (ObjectOutputStream out =
             new ObjectOutputStream(
                 new FileOutputStream("student.ser"))) {

            out.writeObject(student);

            System.out.println("Object saved successfully!");

        } catch (IOException e) {
            e.printStackTrace();
        }

        // Deserialization: retrieve object from file
        try (ObjectInputStream in =
             new ObjectInputStream(
                 new FileInputStream("student.ser"))) {

            StudentBean savedStudent =
                (StudentBean) in.readObject();

            System.out.println(
                "Student ID: " +
                savedStudent.getStudentId()
            );

            System.out.println(
                "Student Name: " +
                savedStudent.getStudentName()
            );

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
```

**Expected output:**

```
Object saved successfully!
Student ID: 101
Student Name: Rahul
```

**Serialization process**

<img src="../BeansImages/SerializationProcess.PNG" alt="SerializationProcess"/>

### **D. Why use&#x20;**`serialVersionUID`**?**

```
private static final long serialVersionUID = 1L;
```

It identifies the version of a serializable class.

When an object is deserialized, Java checks whether the class version is compatible with the serialized object's version.

If incompatible, Java can throw `InvalidClassException`.

### **E. What about&#x20;**`transient`**?**

Sometimes we don't want to serialize a particular field.

For example:

```
private transient String password;
```

The `transient` keyword tells Java's default serialization mechanism not to serialize that field.

**Security note:** Never deserialize untrusted data. Java's official documentation warns that untrusted deserialization can create serious security vulnerabilities.



### **Remember these points**

| Concept              | Purpose                                     |
| -------------------- | ------------------------------------------- |
| `Serializable`       | Enables Java object serialization           |
| `ObjectOutputStream` | Writes objects                              |
| `writeObject()`      | Serializes an object                        |
| `ObjectInputStream`  | Reads objects                               |
| `readObject()`       | Deserializes an object                      |
| `serialVersionUID`   | Helps verify class-version compatibility    |
| `transient`          | Excludes a field from default serialization |

**One important clarification:** Implementing `Serializable` is optional for JavaBeans. We implement it when we need Java's binary object serialization, not simply because a class is a JavaBean.

