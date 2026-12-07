import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class StudentBean {

   private String name;

   private final PropertyChangeSupport pcs=new PropertyChangeSupport(this);

   public String getName()
   {
      return name;
   }

   public void setName(String newName)
   {
      String oldName=this.name;

      this.name=newName;

      pcs.firePropertyChange("name", oldName, newName);
   }

   public void addPropertyChangeListener(PropertyChangeListener listener)
   {
      pcs.addPropertyChangeListener(listener);
   }

   public void removePropertyChangeListener(PropertyChangeListener listener)
   {
      pcs.removePropertyChangeListener(listener);
   }
}