package BeanPractice;

public class Main {
    public static void main(String[] args) {
        StudentBean student=new StudentBean();

        student.addPropertyChangeListener(event->
            {
                System.out.println("Property: "+event.getPropertyName());
                System.out.println("Old value: "+event.getOldValue());
                System.out.println("New Value: "+event.getNewValue());
            }
        );

        student.setName("Aarav");
        student.setName("Maya");
    }
}
