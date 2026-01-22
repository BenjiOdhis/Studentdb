package app;
import java.sql.*;
import java.util.Properties;
import java.util.ArrayList;
import java.util.List;




public class StudentDAO {
    private static Connection getConnection() throws Exception {
    Properties props = new Properties();

    try (var in = StudentDAO.class.getClassLoader().getResourceAsStream("db.properties")) {
        if (in == null) {
            throw new RuntimeException("db.properties not found in src/main/resources");
        }
        props.load(in);
    }

    String URL = props.getProperty("db.url");
    String USER = props.getProperty("db.user");
    String PASSWORD = props.getProperty("db.password");

    return DriverManager.getConnection(URL, USER, PASSWORD);
}

    public void addStudent(Student student){
        String sql = "INSERT INTO students(name, course, age) VALUES(?, ?, ?)";
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, student.getName());
            ps.setString(2, student.getCourse());
            ps.setInt(3, student.getAge());

            ps.executeUpdate();
             System.out.println("Student added successfully!");

             ps.close();
             conn.close();

        } catch(Exception e){
            System.out.println("Error adding student");
            e.printStackTrace();
        }
    }
    public void getAllStudents(){
    String sql = "SELECT id, name, course, age, created_at FROM students ORDER BY id ASC";
    try{
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection conn = getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        var rs = ps.executeQuery();
        
        System.out.println("\n--- All Students ---");
        System.out.printf("%-5s %-25s %-10s %-5s %-20s%n", "ID", "NAME", "COURSE", "AGE", "CREATED_AT");
        System.out.println("--------------------------------------------------------------------------");

        boolean found = false;
        while(rs.next()){
            found = true;
            int id = rs.getInt("id");
            String name = rs.getString("name");
            String  course = rs.getString("course");
            int age = rs.getInt("age");
            String createdAt = rs.getString("created_at");

             System.out.printf("%-5d %-25s %-10s %-5d %-20s%n", id, name, course, age, createdAt);

        }
        if(!found){
            System.out.println("No students found.");
        }
        rs.close();
        ps.close();
        conn.close();



    }catch (Exception e){
        System.out.println("Error fetching studnets");
        e.printStackTrace();
    }
 }
    public void getStudentById(int id) {
    String sql = "SELECT id, name, course, age, created_at FROM students WHERE id = ?";

    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, id);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                System.out.println("\n--- Student Found ---");
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Course: " + rs.getString("course"));
                System.out.println("Age: " + rs.getInt("age"));
                System.out.println("Created At: " + rs.getString("created_at"));
            } else {
                System.out.println("No student found with ID: " + id);
            }
        }

    } catch (Exception e) {
        System.out.println("Error fetching student by id");
        e.printStackTrace();
    }
}
    public void updateStudent(int id, String newName, String newCourse, int newAge) {
    String sql = "UPDATE students SET name = ?, course = ?, age = ? WHERE id = ?";

    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, newName);
        ps.setString(2, newCourse);
        ps.setInt(3, newAge);
        ps.setInt(4, id);

        int rows = ps.executeUpdate();
        if (rows > 0) {
            System.out.println("✅ Student updated successfully!");
        } else {
            System.out.println("No student found with ID: " + id);
        }

    } catch (Exception e) {
        System.out.println("Error updating student");
        e.printStackTrace();
    }
}
    public void deleteStudent(int id) {
    String sql = "DELETE FROM students WHERE id = ?";

    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, id);

        int rows = ps.executeUpdate();
        if (rows > 0) {
            System.out.println("✅ Student deleted successfully!");
        } else {
            System.out.println("No student found with ID: " + id);
        }

    } catch (Exception e) {
        System.out.println("Error deleting student");
        e.printStackTrace();
    }
}
public List<StudentRow> fetchAllStudents() {
    String sql = "SELECT id, name, course, age FROM students ORDER BY id ASC";
    List<StudentRow> list = new ArrayList<>();

    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            list.add(new StudentRow(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("course"),
                    rs.getInt("age")
            ));
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
    return list;
}

}
