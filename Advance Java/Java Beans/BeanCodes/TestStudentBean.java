public class TestStudentBean {
    public static void main(String[] args) {
        StudentBean student=new StudentBean();


        student.addPropertyChangeListener(event->
            {
                System.out.println(
                    event.getPropertyName()
                    +": "
                    +event.getOldValue()
                    +" -> "
                    +event.getNewValue()
                );
            }
        );

        student.setName("Daenish");
        student.setAge(21);

        System.out.println(student.getStudentInfo());
    }
}
