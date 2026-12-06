# **Lesson 3.1: What Is a JavaBean?**

## **1. Introduction**

Before understanding JavaBeans, let's consider a real-world example.

Imagine you are developing a Student Management System.

Your application needs to manage:

- Student name
- Student ID
- Student email
- Student address
- Student marks

You could write all these variables and methods inside your main application class.

However, as your application grows, managing everything inside one class becomes difficult.

Instead, we can create a separate reusable component called a **JavaBean**.

A JavaBean is a reusable software component written in Java that follows specific conventions for exposing properties, methods, and events.

In simple words:

**A JavaBean is a Java class designed to store and manage data using standard getter and setter methods, making it easier for other applications and tools to use it.**

## **2. Why do we need JavaBeans?**

Consider two approaches.

<img src="../BeansImages/Unit3_Fig1.PNG" alt="Unit3.1 Fig1"/>

JavaBeans help us create modular and reusable software components.

## **3. Characteristics of a JavaBean**

A conventional JavaBean generally follows these conventions:

**1. Public class**

The class should be accessible to other classes.

**2. Private properties**

Instance variables should normally be declared private to provide encapsulation.

**3. Public getter and setter methods**

Properties are accessed and modified through public methods.

**4. Public no-argument constructor**

A no-argument constructor allows builder tools and frameworks to instantiate the bean easily.

**5. Serializable (optional but common)**

Implementing `Serializable` allows the object to participate in Java's standard object serialization mechanism. It is not mandatory for every JavaBean.

Remember: A JavaBean does not have to extend a particular class or implement a special JavaBean interface.

[Click me for more info](./Serialization.md)

## **4. First JavaBean program**

Let's create a StudentBean.



Example 1

**StudentBean.java**



```

import java.io.Serializable;

public class StudentBean implements Serializable {

    private static final long serialVersionUID = 1L;

    // Private properties
    private int studentId;
    private String studentName;
    private String email;

    // Public no-argument constructor
    public StudentBean() {
    }

    // Getter and setter for studentId
    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    // Getter and setter for studentName
    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    // Getter and setter for email
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}

```

Let's understand this program.

### **A. Private properties**

```
private int studentId;
private String studentName;
private String email;
```

These variables store student information.

Why private?

Because we don't want other classes to directly modify these variables.

Instead, we provide controlled access through getter and setter methods.

### **B. No-argument constructor**

```
public StudentBean() {
}
```

This constructor allows us to create an object without providing constructor arguments.

For example:

```
StudentBean student = new StudentBean();
```

### **C. Getter methods**

```
public String getStudentName() {
    return studentName;
}
```

A getter retrieves the value of a property.

Example:

```
String name = student.getStudentName();
```

### **D. Setter methods**

```
public void setStudentName(String studentName) {
    this.studentName = studentName;
}
```

A setter modifies the value of a property.

Example:

```
student.setStudentName("Rahul");
```

Here, `this.studentName` refers to the instance variable, while `studentName` refers to the method parameter.

## **5. Using the JavaBean in another class**

Now let's create another class that uses our StudentBean.



Example 2

**Main.java**



```

public class Main {

    public static void main(String[] args) {

        // Creating StudentBean object
        StudentBean student = new StudentBean();

        // Setting values
        student.setStudentId(101);
        student.setStudentName("Rahul");
        student.setEmail("rahul@gmail.com");

        // Getting values
        System.out.println("Student ID: "
                + student.getStudentId());

        System.out.println("Student Name: "
                + student.getStudentName());

        System.out.println("Student Email: "
                + student.getEmail());
    }
}

```

Expected Output

```
Student ID: 101
Student Name: Rahul
Student Email: rahul@gmail.com
```

### **6. How does it work?**

**Step 1: Create StudentBean object**

`new StudentBean()`

**Step 2: Set properties**

`setStudentName("Rahul")`

**Step 3: Store data**

`studentName = "Rahul"`

**Step 4: Retrieve properties**

`getStudentName()`

Result

**Rahul**

## **7. Important: JavaBean vs Java class vs Spring Bean**

These terms are often confused.

| Term        | Meaning                                    |
| ----------- | ------------------------------------------ |
| Java class  | General blueprint for creating objects     |
| JavaBean    | Java class following JavaBeans conventions |
| Spring Bean | Object managed by the Spring IoC container |

**Important:** JavaBean and Spring Bean are not the same thing.

For example, a Spring-managed object does not necessarily need JavaBean getter/setter conventions.

## **8. Official Java documentation**

The JavaBeans API is available in the `java.beans` package.

For your Java 17+ learning environment, these APIs are particularly important.

| API                                | Purpose                                      |
| ---------------------------------- | -------------------------------------------- |
| `java.beans.Introspector`          | Examines bean properties, events and methods |
| `java.beans.BeanInfo`              | Provides information about a bean            |
| `java.beans.PropertyDescriptor`    | Describes a bean property                    |
| `java.beans.PropertyChangeSupport` | Supports bound properties                    |
| `java.beans.XMLEncoder`            | Writes bean state as XML                     |
