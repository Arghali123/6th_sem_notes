import java.beans.XMLDecoder;
import java.io.BufferedInputStream;
import java.io.FileInputStream;

public class RestoreBeanXML {
    public static void main(String[] args) throws Exception{
        try(
            XMLDecoder decoder=new XMLDecoder(
                new BufferedInputStream(
                    new FileInputStream("student.xml")
                )
            )
        ){
            StudentBean student=(StudentBean)decoder.readObject();

            System.out.println(student.getName());
            System.out.println(student.getAge());
        }
    }
}
