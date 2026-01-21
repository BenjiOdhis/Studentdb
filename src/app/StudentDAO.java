package app;
import java.sql.*;
import java.util.Properties;
import java.io.FileInputStream;


public class StudentDAO {
    private static Connection getConnection()throws Exception{
        Properties props = new Properties();
        FileInputStream fis = new FileInputStream("db.properties");
        props.load(fis);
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
    
}
