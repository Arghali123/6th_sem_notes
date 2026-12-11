import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.Serializable;

public class StudentBean implements Serializable{

    private static final long serialVersionUID=1L;
    private String name;
    private int age;

    private final PropertyChangeSupport pcs=new PropertyChangeSupport(this);

    //No args constructor
    public StudentBean()
    {
        this.name="Unknown";
        this.age=18;
    }

    //Property: name
    public String getName()
    {
        return name;
    }
    public void setName(String name)
    {
        if(name == null || name.isBlank())
        {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        String oldName=this.name;
        this.name=name;

        pcs.firePropertyChange("name", oldName, name);
    }

    //Property: age
    public int getAge()
    {
        return age;
    }
    public void setAge(int age)
    {
        if(age < 0 || age > 150)
        {
            throw new IllegalArgumentException("Invalid age");
        }

        int oldAge=this.age;
        this.age=age;

        pcs.firePropertyChange("age", oldAge, age);
    }

    //Listener registration
    public void addPropertyChangeListener(PropertyChangeListener listener)
    {
        pcs.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener)
    {
        pcs.removePropertyChangeListener(listener);
    }

    //Ordinary bean method
    public String getStudentInfo()
    {
        return name+" ( "+age+" years )";
    }
}