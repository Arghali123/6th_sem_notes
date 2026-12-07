# **Lesson 3.6 — Bound and Constrained Properties**

## **1. Learning objectives**

By the end of this lesson, you should be able to:

- Explain bound properties and why they are useful.
- Implement `PropertyChangeSupport`.
- Explain constrained properties and veto listeners.
- Implement `VetoableChangeSupport`.
- Differentiate bound and constrained properties.

## **2. Why are they needed?**

Imagine a JavaBean represents a user profile in a GUI.

- When the user's name changes, connected UI components should refresh.
- When a proposed account balance is invalid, the bean should allow a listener to reject the change.

These are two different needs:

- **Bound property:** Notify interested listeners *after* a property changes.
- **Constrained property:** Ask listeners *before* a property changes; a listener can veto it.


## **3. Bound properties**

A bound property notifies registered listeners when its value changes.

Important classes:

| Class/interface          | Purpose                                            |
| ------------------------ | -------------------------------------------------- |
| `PropertyChangeSupport`  | Manages listeners and fires property-change events |
| `PropertyChangeListener` | Receives notification                              |
| `PropertyChangeEvent`    | Carries property name, old value, new value        |

### **Example: Bound property**

```

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class StudentBean {
    private String name;

    private final PropertyChangeSupport pcs =
            new PropertyChangeSupport(this);

    public String getName() {
        return name;
    }

    public void setName(String newName) {
        String oldName = this.name;
        this.name = newName;

        pcs.firePropertyChange("name", oldName, newName);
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

### **Listener usage**

```

public class Main {
    public static void main(String[] args) {
        StudentBean student = new StudentBean();

        student.addPropertyChangeListener(event -> {
            System.out.println("Property: " + event.getPropertyName());
            System.out.println("Old value: " + event.getOldValue());
            System.out.println("New value: " + event.getNewValue());
        });

        student.setName("Aarav");
        student.setName("Maya");
    }
}

```

When `setName()` runs, listeners are notified through `firePropertyChange()`.

**Remember:** The bean updates the property, then fires the change notification.

## **4. Constrained properties**

A constrained property gives listeners the opportunity to **reject a proposed change**.

Important classes:

| Class/interface          | Purpose                       |
| ------------------------ | ----------------------------- |
| `VetoableChangeSupport`  | Manages veto listeners        |
| `VetoableChangeListener` | Checks proposed changes       |
| `PropertyVetoException`  | Signals rejection of a change |

If a listener throws `PropertyVetoException`, the proposed update is vetoed. The property should remain unchanged.

### **Example: Constrained property**

```

import java.beans.*;

public class BankAccountBean {
    private int balance;

    private final VetoableChangeSupport vcs =
            new VetoableChangeSupport(this);

    public int getBalance() {
        return balance;
    }

    public void setBalance(int newBalance)
            throws PropertyVetoException {

        int oldBalance = balance;

        vcs.fireVetoableChange("balance", oldBalance, newBalance);

        // Assign only if listeners approve
        balance = newBalance;
    }

    public void addVetoableChangeListener(
            VetoableChangeListener listener) {
        vcs.addVetoableChangeListener(listener);
    }

    public void removeVetoableChangeListener(
            VetoableChangeListener listener) {
        vcs.removeVetoableChangeListener(listener);
    }
}

```

### **Register a veto listener**

```

import java.beans.*;

public class Main {
    public static void main(String[] args) {
        BankAccountBean account = new BankAccountBean();

        account.addVetoableChangeListener(event -> {
            int proposedBalance = (Integer) event.getNewValue();

            if (proposedBalance < 0) {
                throw new PropertyVetoException(
                        "Balance cannot be negative", event);
            }
        });

        try {
            account.setBalance(500);
            System.out.println(account.getBalance());

            account.setBalance(-100); // Vetoed
        } catch (PropertyVetoException ex) {
            System.out.println("Change rejected: " + ex.getMessage());
        }
    }
}

```

**Important:** A veto listener does not directly set the property. It either approves by returning normally or rejects by throwing `PropertyVetoException`.

## **5. Bound vs. constrained properties**

| Feature            | Bound property            | Constrained property                 |
| ------------------ | ------------------------- | ------------------------------------ |
| Purpose            | Notify that value changed | Allow proposed change to be rejected |
| Listener           | `PropertyChangeListener`  | `VetoableChangeListener`             |
| Support class      | `PropertyChangeSupport`   | `VetoableChangeSupport`              |
| Event method       | `firePropertyChange()`    | `fireVetoableChange()`               |
| Timing             | After property update     | Before property update               |
| Can reject change? | No                        | Yes, via `PropertyVetoException`     |

## **6. A property can be both**

A property can be both bound and constrained.

Typical order:

1. Fire vetoable event to ask listeners to approve.
2. If approved, update the property.
3. Fire property-change event to notify listeners of the completed change.

## **7. Common mistakes**

- Firing a bound event before actually updating the value.
- Updating a constrained property before asking veto listeners.
- Forgetting to expose listener registration/removal methods.
- Not handling `PropertyVetoException`.
- Confusing a property-change notification with a veto request.
