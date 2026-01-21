package app;

import java.util.Scanner;

public class DaoTest {
    public static void main(String[] args) {

        StudentDAO dao = new StudentDAO();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== DAO TEST MENU ===");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student by ID");
            System.out.println("4. Update Student");
            System.out.println("5. Delete Student");
            System.out.println("6. Exit");
            System.out.print("Choose: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("❌ Enter a valid number.");
                continue;
            }

            if (choice == 1) {
                System.out.print("Name: ");
                String name = sc.nextLine();

                System.out.print("Course: ");
                String course = sc.nextLine();

                System.out.print("Age: ");
                int age = Integer.parseInt(sc.nextLine());

                dao.addStudent(new Student(name, course, age));

            } else if (choice == 2) {
                dao.getAllStudents();

            } else if (choice == 3) {
                System.out.print("Enter ID: ");
                int id = Integer.parseInt(sc.nextLine());
                dao.getStudentById(id);

            } else if (choice == 4) {
                System.out.print("Enter ID to update: ");
                int id = Integer.parseInt(sc.nextLine());

                System.out.print("New Name: ");
                String newName = sc.nextLine();

                System.out.print("New Course: ");
                String newCourse = sc.nextLine();

                System.out.print("New Age: ");
                int newAge = Integer.parseInt(sc.nextLine());

                dao.updateStudent(id, newName, newCourse, newAge);

            } else if (choice == 5) {
                System.out.print("Enter ID to delete: ");
                int id = Integer.parseInt(sc.nextLine());
                dao.deleteStudent(id);

            } else if (choice == 6) {
                System.out.println("Bye 👋");
                break;

            } else {
                System.out.println("❌ Invalid option.");
            }
        }

        sc.close();
    }
}
