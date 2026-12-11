# **Lesson 3.10: Writing JavaBeans**

## **1. What does writing a JavaBean mean?**

A **JavaBean** is a reusable Java software component that follows standard conventions so that tools and applications can discover and interact with its properties, methods, and events.

JavaBeans conventions make components easier to reuse in IDEs, GUI builders, and other software.

### **Why do we need JavaBeans?**

Suppose you're building a student management application.

You might need a reusable component that represents a student and provides:

- Student name
- Student age
- Student ID
- Property accessors
- Change notifications
- Reusable state

Rather than creating an arbitrary class that every tool must understand differently, you follow JavaBeans conventions.

## **2. Main conventions for writing a JavaBean**

| Convention              | Explanation                                                                                                   |
| ----------------------- | ------------------------------------------------------------------------------------------------------------- |
| Public class            | The bean class should be accessible to the intended consumers.                                                |
| No-argument constructor | Conventionally provides a public no-arg constructor for tools to instantiate it.                              |
| Private properties      | Fields are generally encapsulated.                                                                            |
| Getter methods          | Expose readable properties using standard accessor naming.                                                    |
| Setter methods          | Expose writable properties using standard accessor naming.                                                    |
| Serializable            | Often implemented when bean state needs conventional serialization/persistence; not mandatory for every bean. |
| Event support           | Optional, implemented when the bean needs to notify listeners.                                                |

**Important:** These are conventions, not an absolute checklist imposed on every Java object. A class can still be a useful bean without implementing `Serializable`, and read-only properties need no setter.

## **3. Property naming conventions**

### **Simple property**

```
private String name;

public String getName() {
    return name;
}

public void setName(String name) {
    this.name = name;
}
```

### **Boolean property**

```
private boolean active;

public boolean isActive() {
    return active;
}

public void setActive(boolean active) {
    this.active = active;
}
```

For boolean properties, `isProperty()` is a standard getter pattern.

### **Read-only property**

```
private final String registrationId = "STU-1001";

public String getRegistrationId() {
    return registrationId;
}
```

No setter means the property is read-only through the bean property convention.

### **Indexed property**

JavaBeans also supports indexed properties, for example:

```
public String getSubjects(int index) {
    return subjects[index];
}

public void setSubjects(int index, String subject) {
    subjects[index] = subject;
}
```

Indexed properties may also have array-level accessor methods.

## **4. Complete JavaBean example**

Let's build a reusable `StudentBean` that includes:

- Encapsulated properties
- No-argument constructor
- Getter and setter methods
- Bound-property support
- Validation
- Serializable support

### **StudentBean.java**

```

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.Serializable;

public class StudentBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private int age;

    private final PropertyChangeSupport pcs =
            new PropertyChangeSupport(this);

    // No-argument constructor
    public StudentBean() {
        this.name = "Unknown";
        this.age = 18;
    }

    // Property: name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Name cannot be empty");
        }

        String oldName = this.name;
        this.name = name;

        pcs.firePropertyChange("name", oldName, name);
    }

    // Property: age
    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException(
                    "Invalid age");
        }

        int oldAge = this.age;
        this.age = age;

        pcs.firePropertyChange("age", oldAge, age);
    }

    // Listener registration
    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(
            PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    // Ordinary bean method
    public String getStudentInfo() {
        return name + " (" + age + " years)";
    }
}

```

### **TestStudentBean.java**

```

public class TestStudentBean {

    public static void main(String[] args) {

        StudentBean student = new StudentBean();

        student.addPropertyChangeListener(event -> {
            System.out.println(
                    event.getPropertyName()
                    + ": "
                    + event.getOldValue()
                    + " -> "
                    + event.getNewValue()
            );
        });

        student.setName("Rahul");
        student.setAge(21);

        System.out.println(student.getStudentInfo());
    }
}

```

### **Output**

```
name: Unknown -> Rahul
age: 18 -> 21
Rahul (21 years)
```

### **Explanation**

- `private` fields protect the internal state.
- Getter/setter naming lets introspection discover properties.
- `PropertyChangeSupport` manages listeners and notifications.
- Validation prevents invalid values from being stored.
- `Serializable` enables standard Java object serialization where required.

Oracle's JavaBeans tutorial explains that a bean is recognized through conventions; implementing a special JavaBeans interface is not generally required.

## **5. Writing a JavaBean with XML persistence**

JavaBeans provides `XMLEncoder` and `XMLDecoder` for XML-based persistence.

A bean that can be restored using its no-argument constructor and public property accessors can often be persisted without a custom persistence delegate.

### **SaveBean.java**

```
import java.beans.XMLEncoder;
import java.io.FileOutputStream;

public class SaveBean {

    public static void main(String[] args)
            throws Exception {

        StudentBean student = new StudentBean();
        student.setName("Aarav");
        student.setAge(22);

        try (XMLEncoder encoder =
                     new XMLEncoder(
                         new FileOutputStream("student.xml"))) {

            encoder.writeObject(student);
        }

        System.out.println("Bean saved as XML.");
    }
}
```

### **ReadBean.java**

```
import java.beans.XMLDecoder;
import java.io.FileInputStream;

public class ReadBean {

    public static void main(String[] args)
            throws Exception {

        try (XMLDecoder decoder =
                     new XMLDecoder(
                         new FileInputStream("student.xml"))) {

            StudentBean student =
                    (StudentBean) decoder.readObject();

            System.out.println(student.getStudentInfo());
        }
    }
}
```

Expected output:

```
Aarav (22 years)
```

**Security note:** Only decode XML from trusted sources. XMLDecoder can invoke methods while reconstructing objects, so untrusted XML may be dangerous.

## **6. Best practices when writing JavaBeans**

1. Keep fields private.
2. Use consistent accessor naming.
3. Use a no-argument constructor when compatibility with bean tools requires it.
4. Validate values in setters.
5. Fire property-change events only when the property actually changes.
6. Implement `Serializable` when serialization is actually needed.
7. Avoid exposing mutable internal objects directly.
8. Document read-only, bound, and constrained properties.
9. Add `BeanInfo` only when explicit metadata or customized introspection is useful.
10. Use XML persistence or serialization according to your application's requirements—not automatically.

## **7. JavaBean vs ordinary Java class**

| Feature       | Ordinary Java class          | JavaBean convention                       |
| ------------- | ---------------------------- | ----------------------------------------- |
| Fields        | Any design                   | Usually private properties                |
| Accessors     | Any method names             | Standard getter/setter naming             |
| Constructor   | Any constructors             | Commonly public no-arg constructor        |
| Introspection | May require custom knowledge | Standard tools can discover properties    |
| Events        | Any event design             | Standard listener conventions supported   |
| Reusability   | Depends on design            | Designed for conventional component reuse |
