package BeanPractice;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class PersistanceDemo {
    public static void main(String[] args) {
        StudentBean student=new StudentBean("Daenish",22,"TEMP-123");

        //save the bean
        try(ObjectOutputStream out=new ObjectOutputStream(new FileOutputStream("student.ser")))
        {
            out.writeObject(student);
            System.out.println("Bean saved");
        }catch(IOException e)
        {
            e.printStackTrace();
        }

        //restore the bean
        try(ObjectInputStream in=new ObjectInputStream(new FileInputStream("student.ser")))
        {
            StudentBean restored=(StudentBean)in.readObject();
            System.out.println("Restored: "+restored);
        }catch(IOException | ClassNotFoundException e)
        {
            e.printStackTrace();
        }
    }
}
