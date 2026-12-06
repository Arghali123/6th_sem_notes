public class Main {
    public static void main(String[] args) {
        Student stdObj=new Student();

        stdObj.setId(1);
        stdObj.setName("Daenish");
        stdObj.setAddress("Bewora");

        System.out.println("Student Info");
        System.out.println("Id: "+stdObj.getId());
        System.out.println("Name: "+stdObj.getName());
        System.out.println("Address: "+stdObj.getAddress());
    }
}
