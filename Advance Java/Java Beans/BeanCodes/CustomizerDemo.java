import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class CustomizerDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{

            StudentBean student=new StudentBean();
            student.setName("Aarav");
            student.setAge(21);
            student.setCourse("Java");

            StudentCustomizer customizer=new StudentCustomizer();

            customizer.setObject(student);

            JFrame frame=new JFrame("Student Bean Customizer");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.add(customizer);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

        });
    }
}
