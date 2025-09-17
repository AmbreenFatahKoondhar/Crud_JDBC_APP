import java.sql.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            // 1. Load Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // 2. Create Connection
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/practice", "root", "1228");

            Scanner sc = new Scanner(System.in);
            int choice;

            do {
                System.out.println("\n===== STUDENT MENU =====");
                System.out.println("1. Insert Student");
                System.out.println("2. Update Student");
                System.out.println("3. Delete Student");
                System.out.println("4. Show All Students");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");
                choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {
                    case 1:
                        // INSERT
                        System.out.print("How many students do you want to insert? : ");
                        int count = sc.nextInt();
                        sc.nextLine();

                        String insertQuery = "INSERT INTO students (name) VALUES (?)";
                        PreparedStatement insertStmt = con.prepareStatement(insertQuery);

                        for (int i = 1; i <= count; i++) {
                            System.out.print("Enter name of Student " + i + ": ");
                            String name = sc.nextLine();
                            insertStmt.setString(1, name);
                            insertStmt.executeUpdate();
                        }
                        System.out.println(count + " records inserted successfully!");
                        break;

                    case 2:
                        // UPDATE
                        System.out.print("Enter the student ID to update: ");
                        int updateId = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter the new name: ");
                        String newName = sc.nextLine();

                        String update = "UPDATE students SET name=? WHERE id=?";
                        PreparedStatement updateStmt = con.prepareStatement(update);
                        updateStmt.setString(1, newName);
                        updateStmt.setInt(2, updateId);
                        int updated = updateStmt.executeUpdate();

                        if (updated > 0)
                            System.out.println("Record updated successfully!");
                        else
                            System.out.println("ID not found!");
                        break;

                    case 3:
                        // DELETE
                        System.out.print("Enter the student ID to delete: ");
                        int deleteId = sc.nextInt();

                        String delete = "DELETE FROM students WHERE id=?";
                        PreparedStatement deleteStmt = con.prepareStatement(delete);
                        deleteStmt.setInt(1, deleteId);
                        int deleted = deleteStmt.executeUpdate();

                        if (deleted > 0)
                            System.out.println("Record deleted successfully!");
                        else
                            System.out.println("ID not found!");
                        break;

                    case 4:
                        // SHOW ALL
                        displayRecords(con);
                        break;

                    case 5:
                        System.out.println("Program exiting...");
                        break;

                    default:
                        System.out.println("Invalid choice! Please try again.");
                }

            } while (choice != 5);

            // Connection Close
            con.close();
            sc.close();
            System.out.println("\nConnection closed.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Helper function: Show all records
    public static void displayRecords(Connection con) throws SQLException {
        String select = "SELECT * FROM students";
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery(select);

        System.out.println("\nCurrent Records:");
        while (rs.next()) {
            System.out.println("ID: " + rs.getInt("id") + " | Name: " + rs.getString("name"));
        }
    }
}
