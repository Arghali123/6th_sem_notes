# **Unit 3: JavaBeans — Lesson 3.3: Introspection**

# **1. What is Introspection?**

**Introspection is the process by which a Java development tool or framework discovers the properties, methods, and events exposed by a JavaBean at runtime.**

JavaBeans introspection is supported by the `java.beans.Introspector` class.

### **Simple example**

Suppose you have a JavaBean:

```
public class StudentBean {

    private String name;
    private int age;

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
}
```

A tool can examine this bean and automatically discover:

- Property: `name`
- Property: `age`
- Getter: `getName()`
- Setter: `setName()`
- Getter: `getAge()`
- Setter: `setAge()`

The tool doesn't need to manually know the bean's internal implementation.

## **2. Why is Introspection needed?**

Imagine a visual Java development tool where you drag and drop a StudentBean onto a form.


The development tool needs to know:

- Which properties are available?
- Which properties can be modified?
- Which methods are exposed?
- Which events can be registered?

Rather than requiring developers to manually describe everything, JavaBeans provides introspection.

### **Main advantages**

- Automatic discovery of bean properties.
- Automatic discovery of methods and event sets.
- Enables visual builder tools.
- Supports component configuration.
- Reduces manual metadata description.

## **3. How Introspection works**

Java's `Introspector` analyzes a bean class and its inheritance hierarchy.

**StudentBean.class**

**Introspector**

Reflection + JavaBeans naming conventions + optional BeanInfo

**Properties**

**Methods**

**Events**

Information is returned through BeanInfo and descriptor objects.

Official documentation:



## **4. Important JavaBeans introspection classes**

| Class / Interface    | Purpose                   |
| -------------------- | ------------------------- |
| `Introspector`       | Performs introspection    |
| `BeanInfo`           | Provides bean metadata    |
| `PropertyDescriptor` | Describes a property      |
| `MethodDescriptor`   | Describes a method        |
| `EventSetDescriptor` | Describes an event set    |
| `BeanDescriptor`     | Describes the bean itself |

## **5. Example: Performing Introspection**

Let's build a complete practical example.

### **StudentBean.java**

```

public class StudentBean {

    private String name;
    private int age;

    public StudentBean() {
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

    public void display() {
        System.out.println(name + " " + age);
    }
}

```

### **IntrospectionDemo.java**

```

import java.beans.*;

public class IntrospectionDemo {

    public static void main(String[] args)
            throws IntrospectionException {

        BeanInfo info =
            Introspector.getBeanInfo(
                StudentBean.class,
                Object.class
            );

        System.out.println("Properties:");

        for (PropertyDescriptor pd :
                info.getPropertyDescriptors()) {

            System.out.println(
                pd.getName() +
                " : " +
                pd.getPropertyType().getSimpleName()
            );

            System.out.println(
                "Read method: " +
                pd.getReadMethod()
            );

            System.out.println(
                "Write method: " +
                pd.getWriteMethod()
            );
        }

        System.out.println("\nMethods:");

        for (MethodDescriptor md :
                info.getMethodDescriptors()) {

            System.out.println(
                md.getMethod().getName()
            );
        }
    }
}

```

### **Expected properties**

```
age : int
name : String
```

The method list includes methods such as:

```
getName
setName
getAge
setAge
display
```

The order of properties and methods is not guaranteed.

**Why use&#x20;**`Object.class`**&#x20;as the stop class?**

```
Introspector.getBeanInfo(StudentBean.class, Object.class);
```

This asks the introspector to analyze StudentBean while excluding inherited information from `Object` and its superclasses. It helps avoid listing generic methods such as `toString()` in this example.

## **6. JavaBeans Property Naming Conventions**

Introspection relies on standard naming conventions.

| Method            | Property           |
| ----------------- | ------------------ |
| `getName()`       | `name`             |
| `setName(String)` | `name`             |
| `isActive()`      | `active` (boolean) |
| `getAge()`        | `age`              |

### **Boolean property example**

```
private boolean active;

public boolean isActive() {
    return active;
}

public void setActive(boolean active) {
    this.active = active;
}
```

The introspector recognizes `active` as a boolean property.

### **Important:&#x20;**`get`**&#x20;vs&#x20;**`is`

For boolean properties, `isX()` is a recognized getter convention. A `getX()` method is also commonly valid.

For example:

```
public boolean getActive() {
    return active;
}
```

## **7. Read-only and Write-only Properties**

JavaBeans introspection can identify properties even if only one accessor is available.

### **Read-only**

```
public String getCollegeName() {
    return "ABC College";
}
```

There is no setter, so it is read-only through the conventional property API.

### **Write-only**

```
private String password;

public void setPassword(String password) {
    this.password = password;
}
```

There is no getter, so it is write-only through the conventional property API.

`PropertyDescriptor` can report a missing read or write method as `null`.



## **8. Explicit Introspection using BeanInfo**

By default, Java discovers properties and methods automatically.

However, sometimes we want to control exactly which properties are exposed.

We can provide a class named:

`StudentBeanBeanInfo`

It can extend `SimpleBeanInfo` and explicitly define property descriptors.


