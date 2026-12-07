import java.beans.IntrospectionException;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;

public class StudentBeanBeanInfo extends SimpleBeanInfo{
       
    
    public PropertyDescriptor[] getPropertyDescriptors() {
      try{
        PropertyDescriptor name=new PropertyDescriptor("name", StudentBean.class);
        name.setShortDescription("Student's full name");

        PropertyDescriptor marks=new PropertyDescriptor("marks", StudentBean.class);
        marks.setShortDescription("Student's examination marks");

        return new PropertyDescriptor[]{name,marks};
      }catch(IntrospectionException e)
      {
        throw new Error(e);
      }
   }
}
