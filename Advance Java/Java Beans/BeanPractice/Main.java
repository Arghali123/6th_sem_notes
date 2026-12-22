package BeanPractice;

public class Main {
    public static void main(String[] args) {
        StudentBean student=new StudentBean();

        student.addMarksListener(event->
            {
                System.out.println("Marks changed from "+event.getOldMarks()+" to "+event.getNewMarks());
            }
        );

        student.setMarks(70);
        student.setMarks(85);
    }
}
