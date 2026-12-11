import java.beans.XMLEncoder;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.nio.file.Path;

public class SaveBeanXML {
    public static void main(String[] args) throws Exception {
        StudentBean student = new StudentBean();

        student.setName("Daenish");
        student.setAge(22);

        // An optional argument lets the caller choose an unambiguous output path.
        Path output = Path.of(args.length > 0 ? args[0] : "student.xml")
                .toAbsolutePath().normalize();
        final Exception[] encodingError = new Exception[1];

        try(XMLEncoder encoder=new XMLEncoder(
            new BufferedOutputStream(
                new FileOutputStream(output.toFile())
            )
        ))
        {
            // XMLEncoder reports property/write failures here instead of throwing them.
            encoder.setExceptionListener(error -> encodingError[0] = error);
            encoder.writeObject(student);
        }

        if (encodingError[0] != null) {
            throw new IllegalStateException("Could not encode StudentBean to " + output,
                    encodingError[0]);
        }
        System.out.println("Bean saved to " + output);
    }
}
