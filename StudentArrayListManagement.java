
import java.sql.*;
import java.util.ArrayList;
import java.util.Scanner;

// Student class
class Student {
    private int studentId;
    private String studentName;
    private String department;
    private int age;
    private double marks;

    public Student(int studentId, String studentName,
                   String department, int age, double marks) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.age = age;
        this.marks = marks;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getDepartment() {
        return department;
    }

    public int getAge() {
        return age;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }

    public void display() {
        System.out.println(studentId + "\t" + studentName +
                "\t" + department + "\t" + age + "\t" + marks);
    }
}

public class StudentArrayListManagement {

    static ArrayList<Student> students = new ArrayList<>();

    static final String URL = "jdbc:mysql://localhost:3306/student_array_db";
    static final String USER = "root";
    static final String PASSWORD = "MySQL@123";

    static Connection con;

    // Retrieve students from database
    static void loadStudents() throws SQLException {
        students.clear();

        String sql = "SELECT * FROM students";
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            Student s = new Student(
                rs.getInt("student_id"),
                rs.getString("student_name"),
                rs.getString("department"),
                rs.getInt("age"),
                rs.getDouble("marks")
            );

            students.add(s);
        }

        rs.close();
        st.close();
    }

    // Display all students
    static void displayStudents() {
        System.out.println("\nID\tName\tDepartment\tAge\tMarks");

        for (Student s : students) {
            s.display();
        }

        System.out.println("Total Students: " + students.size());
    }

    // Search student by ID
    static void searchStudent(int id) {
        for (Student s : students) {
            if (s.getStudentId() == id) {
                System.out.println("\nStudent Found:");
                s.display();
                return;
            }
        }

        System.out.println("Student not found!");
    }

    // Display students by department
    static void departmentStudents(String dept) {
        boolean found = false;

        for (Student s : students) {
            if (s.getDepartment().equalsIgnoreCase(dept)) {
                s.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No students in this department.");
        }
    }

    // Insert student
    static void addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO students VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, s.getStudentId());
        ps.setString(2, s.getStudentName());
        ps.setString(3, s.getDepartment());
        ps.setInt(4, s.getAge());
        ps.setDouble(5, s.getMarks());

        int rows = ps.executeUpdate();

        if (rows > 0) {
            students.add(s);
            System.out.println("Student added successfully!");
        }

        ps.close();
    }

    // Update marks
    static void updateMarks(int id, double marks)
            throws SQLException {

        String sql = "UPDATE students SET marks=? WHERE student_id=?";
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setDouble(1, marks);
        ps.setInt(2, id);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            for (Student s : students) {
                if (s.getStudentId() == id) {
                    s.setMarks(marks);
                    break;
                }
            }

            System.out.println("Marks updated successfully!");
        } else {
            System.out.println("Student not found!");
        }

        ps.close();
    }

    // Delete student
    static void deleteStudent(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id=?";
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, id);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            students.removeIf(s -> s.getStudentId() == id);
            System.out.println("Student deleted successfully!");
        } else {
            System.out.println("Student not found!");
        }

        ps.close();
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(URL, USER, PASSWORD);

            loadStudents();

            int choice;

            do {
                System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
                System.out.println("1. Display All Students");
                System.out.println("2. Search Student");
                System.out.println("3. Display by Department");
                System.out.println("4. Add Student");
                System.out.println("5. Update Student Marks");
                System.out.println("6. Delete Student");
                System.out.println("7. Total Students");
                System.out.println("8. Exit");
                System.out.print("Enter your choice: ");

                choice = sc.nextInt();

                switch (choice) {

                    case 1:
                        displayStudents();
                        break;

                    case 2:
                        System.out.print("Enter Student ID: ");
                        searchStudent(sc.nextInt());
                        break;

                    case 3:
                        System.out.print("Enter Department: ");
                        String dept = sc.next();
                        departmentStudents(dept);
                        break;

                    case 4:
                        System.out.print("Enter ID: ");
                        int id = sc.nextInt();

                        System.out.print("Enter Name: ");
                        String name = sc.next();

                        System.out.print("Enter Department: ");
                        String department = sc.next();

                        System.out.print("Enter Age: ");
                        int age = sc.nextInt();

                        System.out.print("Enter Marks: ");
                        double marks = sc.nextDouble();

                        addStudent(new Student(
                            id, name, department, age, marks
                        ));
                        break;

                    case 5:
                        System.out.print("Enter Student ID: ");
                        int updateId = sc.nextInt();

                        System.out.print("Enter New Marks: ");
                        double newMarks = sc.nextDouble();

                        updateMarks(updateId, newMarks);
                        break;

                    case 6:
                        System.out.print("Enter Student ID: ");
                        deleteStudent(sc.nextInt());
                        break;

                    case 7:
                        System.out.println(
                            "Total Students: " + students.size()
                        );
                        break;

                    case 8:
                        System.out.println("Thank you!");
                        break;

                    default:
                        System.out.println("Invalid choice!");
                }

            } while (choice != 8);

        } catch (Exception e) {
            System.out.println(e);
        } finally {
            try {
                if (con != null) con.close();
            } catch (SQLException e) {
                System.out.println(e);
            }
            sc.close();
        }
    }
}
