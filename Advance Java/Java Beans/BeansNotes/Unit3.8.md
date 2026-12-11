# Lesson 3.8 · Customizers
## **1. What is a Customizer?**

A **Customizer** is a graphical user interface (GUI) that allows a developer or user to configure a JavaBean's properties in a more convenient and meaningful way than editing individual properties through generic controls.

For example, imagine a `StudentBean` with properties:

- Name
- Age
- Course
- Enrollment status

A generic bean editor might show property names and values. A customizer could instead present a tailored form with labels, dropdowns, validation, and buttons.


## **2. Why are Customizers needed?**

JavaBeans are designed to be reusable components. Different beans may require different configuration interfaces.

A customizer helps when:

- A bean has many related properties.
- Properties need validation or conditional controls.
- The default property sheet is confusing.
- A bean designer wants to guide configuration through a specific workflow.

**Key distinction:** A Customizer changes how a bean is configured at design time; it is not automatically the application's runtime UI.

## **3. Difference: PropertyEditor vs Customizer**

| PropertyEditor                           | Customizer                                 |
| ---------------------------------------- | ------------------------------------------ |
| Edits one property                       | Configures the bean as a whole             |
| Associated with a property               | Associated with a bean                     |
| Often small/simple UI                    | Can provide a complete custom UI           |
| Useful for values like color, date, text | Useful for complex configuration workflows |

Oracle's JavaBeans tutorial describes customizers as offering complete GUI control, especially where individual property editors are inadequate.



## **4. The&#x20;**`java.beans.Customizer`**&#x20;interface**


The interface declares three methods:

```
void setObject(Object bean);

void addPropertyChangeListener(
    PropertyChangeListener listener
);

void removePropertyChangeListener(
    PropertyChangeListener listener
);
```

Important requirements:

- The customizer should extend an AWT component, such as `JPanel`.
- It implements `java.beans.Customizer`.
- It should provide a public no-argument constructor.
- `setObject()` supplies the bean to customize and should be called only once, before the customizer is added to its parent container.
- It should fire property-change notifications when appropriate so a builder can refresh its display.


## **5. Complete Java example**

We'll create a StudentBean and a custom Swing configuration panel.

### **File 1 —&#x20;**`StudentBean.java`

```
import java.io.Serializable;

public class StudentBean implements Serializable {
    private String name = "";
    private String course = "Java";
    private int age = 18;

    public StudentBean() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }
}
```

### **File 2 —&#x20;**`StudentCustomizer.java`

```
import java.awt.*;
import java.beans.*;
import javax.swing.*;

public class StudentCustomizer extends JPanel
        implements Customizer {

    private StudentBean bean;

    private final JTextField nameField =
            new JTextField(15);

    private final JTextField ageField =
            new JTextField(5);

    private final JComboBox<String> courseBox =
            new JComboBox<>(new String[]{
                    "Java", "Python", "React"
            });

    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    public StudentCustomizer() {
        setLayout(new GridLayout(4, 2, 5, 5));

        add(new JLabel("Name:"));
        add(nameField);

        add(new JLabel("Age:"));
        add(ageField);

        add(new JLabel("Course:"));
        add(courseBox);

        JButton applyButton = new JButton("Apply");
        add(new JLabel());
        add(applyButton);

        applyButton.addActionListener(e -> applyChanges());
    }

    @Override
    public void setObject(Object object) {
        if (!(object instanceof StudentBean)) {
            throw new IllegalArgumentException(
                    "Expected StudentBean"
            );
        }

        bean = (StudentBean) object;

        nameField.setText(bean.getName());
        ageField.setText(String.valueOf(bean.getAge()));
        courseBox.setSelectedItem(bean.getCourse());
    }

    private void applyChanges() {
        if (bean == null) {
            return;
        }

        try {
            String oldName = bean.getName();
            int oldAge = bean.getAge();
            String oldCourse = bean.getCourse();

            String newName = nameField.getText().trim();
            int newAge = Integer.parseInt(
                    ageField.getText().trim()
            );
            String newCourse =
                    (String) courseBox.getSelectedItem();

            if (newName.isEmpty() || newAge <= 0) {
                JOptionPane.showMessageDialog(
                        this, "Enter valid name and age."
                );
                return;
            }

            bean.setName(newName);
            bean.setAge(newAge);
            bean.setCourse(newCourse);

            changes.firePropertyChange(
                    "student", null, bean
            );

            JOptionPane.showMessageDialog(
                    this, "Student updated!"
            );

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this, "Age must be a number."
            );
        }
    }

    @Override
    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    @Override
    public void removePropertyChangeListener(
            PropertyChangeListener listener) {
        changes.removePropertyChangeListener(listener);
    }
}
```

### **File 3 —&#x20;**`StudentBeanBeanInfo.java`

This associates the customizer with the bean so JavaBeans-aware tools can discover it.

```
import java.beans.*;

public class StudentBeanBeanInfo extends SimpleBeanInfo {

    @Override
    public BeanDescriptor getBeanDescriptor() {
        BeanDescriptor descriptor =
                new BeanDescriptor(
                        StudentBean.class,
                        StudentCustomizer.class
                );

        descriptor.setDisplayName("Student Bean");
        return descriptor;
    }
}
```

`BeanDescriptor` provides bean-level metadata, including the customizer class.


### **File 4 —&#x20;**`CustomizerDemo.java`

This demo manually hosts the customizer in a Swing window. A visual builder may discover it through BeanInfo, but this demo does not depend on a builder.

```
import javax.swing.*;

public class CustomizerDemo {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentBean student = new StudentBean();
            student.setName("Aarav");
            student.setAge(21);
            student.setCourse("Java");

            StudentCustomizer customizer =
                    new StudentCustomizer();

            customizer.setObject(student);

            JFrame frame = new JFrame(
                    "Student Bean Customizer"
            );

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE
            );

            frame.add(customizer);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
```

### **How it works**

1. A `StudentBean` instance is created.
2. `StudentCustomizer` is instantiated.
3. `setObject(student)` supplies the target bean.
4. Its fields display the current bean values.
5. The user edits the fields and clicks Apply.
6. The customizer validates and writes the values back to the bean.
7. It fires a property-change notification.

**Design note:** The example fires a customizer-level `"student"` event to signal that the bean has been updated. A production implementation can also track individual property changes, handle cancel/commit workflows, and avoid applying unchanged values.

## **6. Key concepts to remember**

- `Customizer` → complete GUI for configuring a bean.
- `PropertyEditor` → editor for an individual property.
- `setObject()` → gives the target bean to the customizer.
- `BeanInfo` → can associate a customizer with its bean.
- `PropertyChangeSupport` → helps manage property-change listeners and notifications.
- A customizer is a JavaBeans design-time feature, not a mandatory runtime component.
