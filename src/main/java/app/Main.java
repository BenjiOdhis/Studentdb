package app;

import java.util.Scanner;

public class Main{
    public static void main(String[] args){
         Scanner sc = new Scanner(System.in);
         StudentDAO dao = new StudentDAO();
        
         System.out.println("=== Student Registry System ===");

         System.out.println("Enter student name: ");
         String name = sc.nextLine();
         
         System.out.println("Enter course: ");
         String course = sc.nextLine();
        
         System.out.println("Enter age: ");
         int age  = sc.nextInt();

         Student student = new Student (name, course, age);
         dao.addStudent(student);
         dao.getAllStudents();

         sc.close();
    }
}