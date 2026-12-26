import java.util.ArrayList;

public class Student extends Person {
    private String studentId;
    private String department;
    private int year;
    private ArrayList<Enrollment> enrollments = new ArrayList<>();

    public Student(String name, String surname, String email, String studentId, String department, int year) {
        super(name, surname, email);
        this.studentId = studentId;
        this.department = department;
        this.year = year;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public ArrayList<Enrollment> getEnrollments() {
        return enrollments;
    }

    @Override
    public String getRole() {
        return "Student";
    }

    public void enroll(Course course) {
        for (Enrollment e : enrollments) {
            if (e.getCourse().getCode().equals(course.getCode())) {
                System.out.println("Already enrolled in " + course.getCode());
                return;
            }
        }
        enrollments.add(new Enrollment(course));
    }

    public void dropCourse(String courseCode) {
        for (int i = 0; i < enrollments.size(); i++) {
            if (enrollments.get(i).getCourse().getCode().equals(courseCode)) {
                enrollments.remove(i);
                return;
            }
        }
        System.out.println("Course not found: " + courseCode);
    }

    public void setGrade(String courseCode, double grade) {
        for (Enrollment e : enrollments) {
            if (e.getCourse().getCode().equals(courseCode)) {
                e.setGrade(grade);
                return;
            }
        }
        System.out.println("Course not found: " + courseCode);
    }

    // GPA = total (credits * grade) / total credits
    public double calculateGpa() {
        double totalPoints = 0;
        int totalCredits = 0;
        for (Enrollment e : enrollments) {
            if (e.getGrade() != -1) {
                totalPoints += e.getGrade() * e.getCourse().getCredits();
                totalCredits += e.getCourse().getCredits();
            }
        }
        if (totalCredits == 0) {
            return 0;
        }
        return totalPoints / totalCredits;
    }

    public void printInfo() {
        System.out.println("Name: " + getFullName());
        System.out.println("Student ID: " + studentId);
        System.out.println("Department: " + department);
        System.out.println("Year: " + year);
        System.out.println("Courses:");
        for (Enrollment e : enrollments) {
            System.out.println("  " + e.getCourse() + " - Grade: " + e.getGrade());
        }
        System.out.printf("GPA: %.2f%n", calculateGpa());
    }
}
