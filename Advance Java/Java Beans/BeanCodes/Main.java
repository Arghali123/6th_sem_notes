

public class Main {
    public static void main(String[] args) {

        StudentBean student=new StudentBean();

        student.addMarksListener(event->{
            System.out.println("Marks changed from  "+event.getNewMarks()+" to "+event.getNewMarks());
            
        });

        student.setMarks(70);
        student.setMarks(80);
    }
}
