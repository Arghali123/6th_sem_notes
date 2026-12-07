## **Lesson 3.5 — Using the BeanInfo Interface**


# **1. What is BeanInfo?**

The `BeanInfo` interface is part of the `java.beans` package.

It provides **explicit metadata about a JavaBean**, such as:

- Properties
- Methods
- Events
- Bean characteristics
- Property editors
- Icons

Normally, Java discovers these features automatically through introspection.

However, sometimes we want to customize or control what development tools see.

That's where `BeanInfo` comes in.

## **Simple example**

Imagine we have this JavaBean:

```
public class StudentBean {

    private String name;
    private int age;
    private double marks;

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

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }
}
```

By default, introspection discovers all three properties:

- `name`
- `age`
- `marks`

Suppose we want a visual builder to expose only `name` and `marks`, hiding `age` from its property list.

We can provide custom BeanInfo.

# **2. Why is BeanInfo needed?**

BeanInfo is useful when:

| Requirement                     | How BeanInfo helps                                    |
| ------------------------------- | ----------------------------------------------------- |
| Hide a property                 | Exclude it from the explicitly described property set |
| Customize property descriptions | Supply descriptive metadata                           |
| Control property accessors      | Specify read/write methods                            |
| Describe events                 | Provide event-set metadata                            |
| Customize method descriptions   | Provide method metadata                               |
| Provide component icons         | Describe bean icons for builder tools                 |

**Key idea:** Introspection discovers metadata automatically, while BeanInfo lets you provide metadata explicitly.

# **3. BeanInfo Interface**

The official Java API defines `BeanInfo` as an interface that provides explicit information about a bean.

Some of its important methods are:

| Method                      | Purpose                     |
| --------------------------- | --------------------------- |
| `getBeanDescriptor()`       | Returns bean-level metadata |
| `getPropertyDescriptors()`  | Returns property metadata   |
| `getMethodDescriptors()`    | Returns method metadata     |
| `getEventSetDescriptors()`  | Returns event metadata      |
| `getDefaultPropertyIndex()` | Identifies default property |
| `getDefaultEventIndex()`    | Identifies default event    |
| `getIcon(int)`              | Returns a bean icon         |


# **4. SimpleBeanInfo**

Implementing `BeanInfo` directly requires several methods.

Java provides a convenient helper class:

```
java.beans.SimpleBeanInfo
```

It implements `BeanInfo` with default behavior.

You can extend `SimpleBeanInfo` and override only the methods you need.

**This is the common approach when creating custom BeanInfo.**

# **5. Complete Example: Custom BeanInfo**

We'll create two Java classes:

- `StudentBean.java`
- `StudentBeanBeanInfo.java`

## **Step 1: StudentBean.java**

```

public class StudentBean {

    private String name;
    private int age;
    private double marks;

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

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }
}

```

## **Step 2: Create StudentBeanBeanInfo.java**

The conventional explicit BeanInfo class name is the bean class name followed by `BeanInfo`.

```

import java.beans.*;

public class StudentBeanBeanInfo
        extends SimpleBeanInfo {

    @Override
    public PropertyDescriptor[]
            getPropertyDescriptors() {

        try {

            PropertyDescriptor name =
                new PropertyDescriptor(
                    "name",
                    StudentBean.class
                );

            name.setShortDescription(
                "Student's full name"
            );

            PropertyDescriptor marks =
                new PropertyDescriptor(
                    "marks",
                    StudentBean.class
                );

            marks.setShortDescription(
                "Student's examination marks"
            );

            return new PropertyDescriptor[] {
                name,
                marks
            };

        } catch (IntrospectionException e) {

            throw new Error(e);
        }
    }
}

```

### **What did we achieve?**

Our explicit BeanInfo lists only:

- `name`
- `marks`

The `age` property is omitted.

When the JavaBeans introspector uses this BeanInfo, it uses the explicitly described property set rather than automatically adding the omitted `age` property.

This is particularly useful for visual development tools.

## **6. How does Introspector find BeanInfo?**

The naming convention is important.

If your bean class is:

```
StudentBean
```

The explicit BeanInfo class is conventionally:

```
StudentBeanBeanInfo
```

Both should be in the same package for straightforward automatic discovery.

The `Introspector` searches for the matching BeanInfo class and uses its explicitly provided metadata. If explicit information is not supplied for a particular aspect, automatic introspection can be used.


### **Try introspection with our custom BeanInfo**

**BeanInfoDemo.java**

```

import java.beans.*;

public class BeanInfoDemo {

    public static void main(String[] args)
            throws IntrospectionException {

        BeanInfo info =
            Introspector.getBeanInfo(
                StudentBean.class,
                Object.class
            );

        for (PropertyDescriptor pd :
                info.getPropertyDescriptors()) {

            System.out.println(
                pd.getName() + " : " +
                pd.getShortDescription()
            );
        }
    }
}

```

Expected properties:

```
marks : Student's examination marks
name : Student's full name
```

Notice that `age` is not listed because our explicit BeanInfo defines the exposed property set.

## **7. Important BeanInfo concepts for exams**

| Concept               | Explanation                                            |
| --------------------- | ------------------------------------------------------ |
| `BeanInfo`            | Interface for explicit bean metadata                   |
| `SimpleBeanInfo`      | Convenient base class                                  |
| `PropertyDescriptor`  | Metadata about a property                              |
| `MethodDescriptor`    | Metadata about a method                                |
| `EventSetDescriptor`  | Metadata about an event set                            |
| `BeanDescriptor`      | Metadata about the bean                                |
| `StudentBeanBeanInfo` | Conventional explicit metadata class for `StudentBean` |

### **Important distinction**

Returning `null` from a `SimpleBeanInfo` method means the introspector should obtain that information through automatic analysis.

Returning an explicit descriptor array means you are providing the metadata for that category.

This distinction is especially important for properties and events.
