public class Enrollment {
    private Course course;
    private double grade; // -1 means not graded yet

    public Enrollment(Course course) {
        this.course = course;
        this.grade = -1;
    }

    public Course getCourse() {
        return course;
    }

    public double getGrade() {
        return grade;
    }

    public void setGrade(double grade) {
        if (grade < 0 || grade > 4) {
            System.out.println("Grade must be between 0 and 4");
            return;
        }
        this.grade = grade;
    }
}
