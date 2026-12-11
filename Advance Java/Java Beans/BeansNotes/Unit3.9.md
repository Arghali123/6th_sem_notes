# **Lesson 3.9: JavaBeans API**

### **1. What is the JavaBeans API?**

The JavaBeans API is primarily provided by the `java.beans` package.

It supports common bean-related tasks such as:

- Discovering bean properties and methods through introspection.
- Describing events a bean can fire.
- Providing custom property editors.
- Supporting design-time customization.
- Managing property-change and vetoable-change events.
- Defining bean metadata.

**Why is it needed?**

Imagine a visual IDE such as a GUI builder. It receives a `StudentBean` object but doesn't know its source code. The JavaBeans API lets it discover properties like `name` and `age`, display them in a property panel, and interact with them using standard conventions.

JavaBeans is a component convention and API—not a web framework, database technology, or dependency-injection container.

## **2. Important JavaBeans API classes**

| Class / Interface           | Purpose                                                                      |
| --------------------------- | ---------------------------------------------------------------------------- |
| `Introspector`              | Discovers bean properties, methods, and events automatically.                |
| `BeanInfo`                  | Supplies explicit metadata about a bean.                                     |
| `SimpleBeanInfo`            | Convenient base class for custom BeanInfo.                                   |
| `PropertyDescriptor`        | Describes a property, its type, getter, and setter.                          |
| `EventSetDescriptor`        | Describes a group of events and listener methods.                            |
| `MethodDescriptor`          | Describes a public method exposed by a bean.                                 |
| `BeanDescriptor`            | Describes the bean itself, including its class and customizer.               |
| `PropertyChangeSupport`     | Manages listeners and fires bound-property change events.                    |
| `VetoableChangeSupport`     | Manages listeners for constrained properties.                                |
| `PropertyEditor`            | Provides editing and conversion support for property values.                 |
| `Customizer`                | Provides a complete custom GUI for configuring a bean.                       |
| `XMLEncoder` / `XMLDecoder` | Encode and decode bean state as XML using JavaBeans persistence conventions. |

The official API describes most `java.beans` types as tools for bean editors and development environments, while some event-support classes are used during normal runtime.



## **3. How JavaBeans API works**

A typical process:

1. A developer creates a bean using standard accessor patterns.
2. A tool calls `Introspector.getBeanInfo()`.
3. The introspector analyzes public methods and optionally discovers a matching `BeanInfo` class.
4. The introspector returns metadata, such as property descriptors.
5. A GUI builder or application uses that metadata to inspect or manipulate the bean.

The introspector uses reflection and naming conventions, or explicit BeanInfo metadata when provided.

## **4. Complete example: JavaBeans introspection**

We'll create a `StudentBean`, then use `Introspector` to discover its properties.

### **StudentBean.java**

```
import java.io.Serializable;

public class StudentBean implements Serializable {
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
}
```

### **BeanIntrospectionDemo.java**

```
import java.beans.BeanInfo;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;

public class BeanIntrospectionDemo {
    public static void main(String[] args) throws Exception {

        BeanInfo info =
                Introspector.getBeanInfo(StudentBean.class);

        System.out.println("Properties:");

        for (PropertyDescriptor pd :
                info.getPropertyDescriptors()) {

            System.out.println(
                    "Name: " + pd.getName()
                    + ", Type: " + pd.getPropertyType()
                    + ", Getter: " + pd.getReadMethod()
                    + ", Setter: " + pd.getWriteMethod()
            );
        }
    }
}
```

### **Expected output (simplified)**

```
Properties:
Name: age, Type: int, Getter: public int StudentBean.getAge()
Setter: public void StudentBean.setAge(int)

Name: class, Type: class java.lang.Class, Getter: public final ...
Setter: null

Name: name, Type: class java.lang.String, Getter: public String StudentBean.getName()
Setter: public void StudentBean.setName(java.lang.String)
```

**Important:** The `class` property comes from the inherited `Object.getClass()` method. To omit properties inherited from `Object`, use:

```
BeanInfo info =
    Introspector.getBeanInfo(StudentBean.class, Object.class);
```

The `PropertyDescriptor` represents a property and identifies its read and write methods.

## **5. Bound properties with PropertyChangeSupport**

This API is especially useful when one component needs to notify others that a property has changed.

### **Example**

```
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class TemperatureBean {
    private double temperature;

    private final PropertyChangeSupport pcs =
            new PropertyChangeSupport(this);

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double newTemperature) {
        double oldTemperature = this.temperature;
        this.temperature = newTemperature;

        pcs.firePropertyChange(
                "temperature",
                oldTemperature,
                newTemperature
        );
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(
            PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }
}
```

### **Test class**

```
public class TestTemperature {
    public static void main(String[] args) {
        TemperatureBean bean = new TemperatureBean();

        bean.addPropertyChangeListener(event -> {
            System.out.println(
                    event.getPropertyName()
                    + " changed from "
                    + event.getOldValue()
                    + " to "
                    + event.getNewValue()
            );
        });

        bean.setTemperature(25.5);
        bean.setTemperature(30.0);
    }
}
```

Output:

```
temperature changed from 0.0 to 25.5
temperature changed from 25.5 to 30.0
```

`PropertyChangeSupport` maintains listener registrations and dispatches property-change events for the bean.


## **6. JavaBeans API categories to remember**

| Category         | Examples                                                       |
| ---------------- | -------------------------------------------------------------- |
| Introspection    | `Introspector`, `BeanInfo`, `SimpleBeanInfo`                   |
| Descriptors      | `PropertyDescriptor`, `EventSetDescriptor`, `MethodDescriptor` |
| Event support    | `PropertyChangeSupport`, `VetoableChangeSupport`               |
| Property editing | `PropertyEditor`, `PropertyEditorSupport`                      |
| Customization    | `Customizer`                                                   |
| Persistence      | `XMLEncoder`, `XMLDecoder`, `PersistenceDelegate`              |

**Remember:** The JavaBeans API is much broader than the simple bean class conventions. It also provides standardized metadata, event handling, property editing, customization, and persistence tools.

## **7. Common misconceptions**

- `Introspector` does not instantiate a bean automatically; it analyzes bean metadata.
- `PropertyDescriptor` describes a property; it is not the property's value itself.
- `PropertyChangeSupport` helps manage listeners and fire events; the bean still decides when to notify them.
- `BeanInfo` can provide explicit metadata, but JavaBeans conventions can often be discovered automatically.
- JavaBeans is part of the `java.desktop` module in Java SE 17, even if you use it in a non-GUI application.

## **8. Quick revision**

- **API package:** `java.beans`
- **Introspection entry point:** `Introspector.getBeanInfo()`
- **Property metadata:** `PropertyDescriptor`
- **Explicit bean metadata:** `BeanInfo`
- **Bound-property support:** `PropertyChangeSupport`
- **Constrained-property support:** `VetoableChangeSupport`
- **XML persistence helpers:** `XMLEncoder` and `XMLDecoder`
