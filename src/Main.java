public class Main {
    public static void main(String[] args) {
        Student s1 = new Student("Ali", "Yilmaz", "ali@mail.com", "20230001", "Computer Engineering", 3);

        Course c1 = new Course("AI1003", "Software Engineering", 6);
        Course c2 = new Course("AII409", "Object Oriented Programming II", 5);
        Course c3 = new Course("AII419", "Image Processing", 5);

        s1.enroll(c1);
        s1.enroll(c2);
        s1.enroll(c3);
        s1.enroll(c1); // trying to add the same course again

        s1.setGrade("AI1003", 4.0);
        s1.setGrade("AII409", 3.0);
        s1.setGrade("AII419", 2.5);

        System.out.println("Role: " + s1.getRole());
        s1.printInfo();

        System.out.println();
        System.out.println("After dropping AII419:");
        s1.dropCourse("AII419");
        s1.printInfo();
    }
}
