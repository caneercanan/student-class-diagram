```mermaid
classDiagram
    class Person {
        <<abstract>>
        -String name
        -String surname
        -String email
        +getFullName() String
        +getRole()* String
    }
    class Student {
        -String studentId
        -String department
        -int year
        -ArrayList~Enrollment~ enrollments
        +enroll(Course) void
        +dropCourse(String) void
        +setGrade(String, double) void
        +calculateGpa() double
        +printInfo() void
    }
    class Course {
        -String code
        -String name
        -int credits
    }
    class Enrollment {
        -Course course
        -double grade
        +setGrade(double) void
    }
    Person <|-- Student
    Student "1" --> "0..*" Enrollment
    Enrollment "0..*" --> "1" Course
```
