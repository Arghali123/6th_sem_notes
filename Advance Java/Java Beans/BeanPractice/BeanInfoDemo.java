package BeanPractice;


import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;

public class BeanInfoDemo {
    public static void main(String[] args) throws IntrospectionException{
        BeanInfo info=Introspector.getBeanInfo(StudentBean.class,Object.class);

        for(PropertyDescriptor pd: info.getPropertyDescriptors())
        {
            System.out.println(pd.getName()+" "+pd.getShortDescription());
        }


    }
}
