
import java.beans.BeanDescriptor;
import java.beans.SimpleBeanInfo;

public class StudentBeanBeanInfo extends SimpleBeanInfo {

  @Override
  public BeanDescriptor getBeanDescriptor() {
    BeanDescriptor descriptor=new BeanDescriptor(StudentBean.class,StudentCustomizer.class);

    descriptor.setDisplayName("Student Bean");

    return descriptor;
  }
}
