import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

// Simple GUI for the Student class diagram (Person, Student, Course, Enrollment)
public class StudentGui extends JFrame {

    private ArrayList<Student> students = new ArrayList<>();

    // student form fields
    private JTextField idField = new JTextField(12);
    private JTextField nameField = new JTextField(12);
    private JTextField surnameField = new JTextField(12);
    private JTextField emailField = new JTextField(12);
    private JTextField departmentField = new JTextField(12);
    private JTextField yearField = new JTextField(12);

    // course form fields
    private JTextField courseCodeField = new JTextField(8);
    private JTextField courseNameField = new JTextField(14);
    private JTextField creditsField = new JTextField(4);
    private JTextField gradeField = new JTextField(4);

    private DefaultTableModel studentModel;
    private DefaultTableModel courseModel;
    private JTable studentTable;
    private JTable courseTable;
    private JLabel gpaLabel = new JLabel("GPA: -");

    public StudentGui() {
        setTitle("Student Management System");
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(createStudentForm(), BorderLayout.WEST);
        add(createStudentTable(), BorderLayout.CENTER);
        add(createCoursePanel(), BorderLayout.SOUTH);

        // sample data
        Student s1 = new Student("Ali", "Yilmaz", "ali@mail.com", "20230001", "Computer Engineering", 3);
        s1.enroll(new Course("AI1003", "Software Engineering", 6));
        s1.enroll(new Course("AII409", "Object Oriented Programming II", 4));
        s1.setGrade("AI1003", 4.0);
        s1.setGrade("AII409", 2.0);
        students.add(s1);
        students.add(new Student("Ayse", "Demir", "ayse@mail.com", "20230002", "Software Engineering", 2));
        refreshStudentTable();
    }

    private JPanel createStudentForm() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Student"));

        panel.add(new JLabel("Student ID:"));
        panel.add(idField);
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Surname:"));
        panel.add(surnameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Department:"));
        panel.add(departmentField);
        panel.add(new JLabel("Year:"));
        panel.add(yearField);

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearStudentForm());

        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(clearButton);

        // keep the form at the top, not stretched
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(panel, BorderLayout.NORTH);
        return wrapper;
    }

    private JScrollPane createStudentTable() {
        String[] columns = {"Student ID", "Full Name", "Department", "Year", "GPA"};
        studentModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(studentModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // when a student is selected, show the info in the form and the courses
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedStudent();
            }
        });

        JScrollPane scroll = new JScrollPane(studentTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Students"));
        return scroll;
    }

    private JPanel createCoursePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Courses of selected student"));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("Code:"));
        inputPanel.add(courseCodeField);
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(courseNameField);
        inputPanel.add(new JLabel("Credits:"));
        inputPanel.add(creditsField);

        JButton enrollButton = new JButton("Enroll");
        JButton dropButton = new JButton("Drop");
        enrollButton.addActionListener(e -> enrollCourse());
        dropButton.addActionListener(e -> dropCourse());
        inputPanel.add(enrollButton);
        inputPanel.add(dropButton);

        inputPanel.add(new JLabel("   Grade (0-4):"));
        inputPanel.add(gradeField);
        JButton gradeButton = new JButton("Set Grade");
        gradeButton.addActionListener(e -> setGrade());
        inputPanel.add(gradeButton);

        String[] columns = {"Code", "Course Name", "Credits", "Grade"};
        courseModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        courseTable = new JTable(courseModel);

        // when a course is selected, put its code in the code field
        courseTable.getSelectionModel().addListSelectionListener(e -> {
            int row = courseTable.getSelectedRow();
            if (row != -1) {
                courseCodeField.setText(courseModel.getValueAt(row, 0).toString());
            }
        });

        JScrollPane scroll = new JScrollPane(courseTable);
        scroll.setPreferredSize(new Dimension(800, 140));

        gpaLabel.setFont(gpaLabel.getFont().deriveFont(Font.BOLD, 14f));

        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(gpaLabel, BorderLayout.SOUTH);
        return panel;
    }

    // ---------- student actions ----------

    private void addStudent() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String surname = surnameField.getText().trim();
        String email = emailField.getText().trim();
        String department = departmentField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || surname.isEmpty() || email.isEmpty() || department.isEmpty()) {
            showError("Please fill all the fields");
            return;
        }
        if (findStudent(id) != null) {
            showError("A student with this ID already exists");
            return;
        }
        int year = readYear();
        if (year == -1) {
            return;
        }

        students.add(new Student(name, surname, email, id, department, year));
        refreshStudentTable();
        clearStudentForm();
    }

    private void updateStudent() {
        Student s = getSelectedStudent();
        if (s == null) {
            showError("Please select a student first");
            return;
        }
        if (nameField.getText().trim().isEmpty() || surnameField.getText().trim().isEmpty()
                || emailField.getText().trim().isEmpty() || departmentField.getText().trim().isEmpty()) {
            showError("Please fill all the fields");
            return;
        }
        int year = readYear();
        if (year == -1) {
            return;
        }
        // student ID cannot be changed, other fields are updated
        s.setName(nameField.getText().trim());
        s.setSurname(surnameField.getText().trim());
        s.setEmail(emailField.getText().trim());
        s.setDepartment(departmentField.getText().trim());
        s.setYear(year);
        refreshAll(s);
    }

    private void deleteStudent() {
        Student s = getSelectedStudent();
        if (s == null) {
            showError("Please select a student first");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete " + s.getFullName() + "?", "Delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            students.remove(s);
            refreshStudentTable();
            clearStudentForm();
        }
    }

    // ---------- course actions ----------

    private void enrollCourse() {
        Student s = getSelectedStudent();
        if (s == null) {
            showError("Please select a student first");
            return;
        }
        String code = courseCodeField.getText().trim();
        String name = courseNameField.getText().trim();
        if (code.isEmpty() || name.isEmpty()) {
            showError("Please enter course code and name");
            return;
        }
        int credits;
        try {
            credits = Integer.parseInt(creditsField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Credits must be a number");
            return;
        }
        if (findEnrollment(s, code) != null) {
            showError("Student is already enrolled in " + code);
            return;
        }
        s.enroll(new Course(code, name, credits));
        refreshAll(s);
    }

    private void dropCourse() {
        Student s = getSelectedStudent();
        if (s == null) {
            showError("Please select a student first");
            return;
        }
        String code = courseCodeField.getText().trim();
        if (findEnrollment(s, code) == null) {
            showError("Course not found: " + code);
            return;
        }
        s.dropCourse(code);
        refreshAll(s);
    }

    private void setGrade() {
        Student s = getSelectedStudent();
        if (s == null) {
            showError("Please select a student first");
            return;
        }
        String code = courseCodeField.getText().trim();
        if (findEnrollment(s, code) == null) {
            showError("Course not found: " + code);
            return;
        }
        double grade;
        try {
            grade = Double.parseDouble(gradeField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Grade must be a number");
            return;
        }
        if (grade < 0 || grade > 4) {
            showError("Grade must be between 0 and 4");
            return;
        }
        s.setGrade(code, grade);
        refreshAll(s);
    }

    // ---------- helper methods ----------

    private void showSelectedStudent() {
        Student s = getSelectedStudent();
        if (s == null) {
            courseModel.setRowCount(0);
            gpaLabel.setText("GPA: -");
            return;
        }
        idField.setText(s.getStudentId());
        nameField.setText(s.getName());
        surnameField.setText(s.getSurname());
        emailField.setText(s.getEmail());
        departmentField.setText(s.getDepartment());
        yearField.setText(String.valueOf(s.getYear()));
        refreshCourseTable(s);
    }

    private void refreshStudentTable() {
        studentModel.setRowCount(0);
        for (Student s : students) {
            studentModel.addRow(new Object[]{
                    s.getStudentId(), s.getFullName(), s.getDepartment(), s.getYear(),
                    String.format("%.2f", s.calculateGpa())
            });
        }
    }

    private void refreshCourseTable(Student s) {
        courseModel.setRowCount(0);
        for (Enrollment e : s.getEnrollments()) {
            String grade = "-";
            if (e.getGrade() != -1) {
                grade = String.valueOf(e.getGrade());
            }
            courseModel.addRow(new Object[]{
                    e.getCourse().getCode(), e.getCourse().getName(), e.getCourse().getCredits(), grade
            });
        }
        gpaLabel.setText("GPA of " + s.getFullName() + ": " + String.format("%.2f", s.calculateGpa()));
    }

    // refresh both tables and keep the same student selected
    private void refreshAll(Student s) {
        int index = students.indexOf(s);
        refreshStudentTable();
        studentTable.setRowSelectionInterval(index, index);
        refreshCourseTable(s);
    }

    private Student getSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            return null;
        }
        return students.get(row);
    }

    private Student findStudent(String id) {
        for (Student s : students) {
            if (s.getStudentId().equals(id)) {
                return s;
            }
        }
        return null;
    }

    private Enrollment findEnrollment(Student s, String code) {
        for (Enrollment e : s.getEnrollments()) {
            if (e.getCourse().getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }

    private int readYear() {
        try {
            int year = Integer.parseInt(yearField.getText().trim());
            if (year < 1 || year > 6) {
                showError("Year must be between 1 and 6");
                return -1;
            }
            return year;
        } catch (NumberFormatException e) {
            showError("Year must be a number");
            return -1;
        }
    }

    private void clearStudentForm() {
        idField.setText("");
        nameField.setText("");
        surnameField.setText("");
        emailField.setText("");
        departmentField.setText("");
        yearField.setText("");
        studentTable.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentGui().setVisible(true));
    }
}
