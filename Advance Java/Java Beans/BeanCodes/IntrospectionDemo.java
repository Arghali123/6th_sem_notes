import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.MethodDescriptor;
import java.beans.PropertyDescriptor;

public class IntrospectionDemo {
    public static void main(String[] args) throws IntrospectionException{
        BeanInfo info=Introspector.getBeanInfo(StudentBean.class,Object.class);

        System.out.println("Properties:");
        for(PropertyDescriptor pd: info.getPropertyDescriptors())
        {
            System.out.println(pd.getName()+": "+pd.getPropertyType().getSimpleName());

            System.out.println("Read methods: "+pd.getReadMethod());

            System.out.println("Write method: "+pd.getWriteMethod());
        }

        System.out.println("\nMethods:");
        for(MethodDescriptor md:info.getMethodDescriptors())
        {
            System.out.println(md.getMethod().getName());
        }

    }
}
