package main;

import config.config;
import java.util.Scanner;

public class main {

    public static void main(String[] args) {
        log();
    }

    // ==================== STAFF DASHBOARD ====================
    public static void staff() {
        Scanner sc = new Scanner(System.in);
        main system = new main();
        String resp;

        do {
            System.out.println("\n===== Formal Rental System =====");
            System.out.println("1. Add Customer");
            System.out.println("2. View Customers");
            System.out.println("3. Update Customer");
            System.out.println("4. Delete Customer");
            System.out.println("5. Exit");

            System.out.print("Choose an option: ");
            int choice = sc.nextInt();
            sc.nextLine();  // consume newline

            switch (choice) {
                case 1:
                    system.addCustomer();
                    break;
                case 2:
                    system.viewCustomer();
                    break;
                case 3:
                    system.viewCustomer();
                    system.updateCustomer();
                    break;
                case 4:
                    system.viewCustomer();
                    system.deleteCustomer();
                    break;
                case 5:
                    System.out.println("Exiting system. Thank you!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice, please try again.");
            }

            System.out.print("Continue? (yes/no): ");
            resp = sc.nextLine();

        } while (resp.equalsIgnoreCase("yes"));

        System.out.println("Thank you for using the Formal Rental System!");
    }

    // ==================== ADD CUSTOMER ====================
    public void addCustomer() {
        Scanner sc = new Scanner(System.in);
        config db = new config();

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Contact: ");
        String contact = sc.nextLine();

        System.out.print("Enter Address: ");
        String address = sc.nextLine();

        // ✅ FIXED: Removed c_id since it's auto-increment in the database
        String sql = "INSERT INTO tbl_customer(c_name, c_contact, c_address) VALUES (?, ?, ?)";
        db.addRecord(sql, name, contact, address);

        System.out.println("Customer added successfully.");
    }

    // ==================== VIEW CUSTOMERS ====================
    public void viewCustomer() {
        String query = "SELECT * FROM tbl_customer";
        String[] headers = {"customer_id", "c_name", "c_contact", "c_address"};
        String[] columns = {"customer_id", "c_name", "c_contact", "c_address"};
        config db = new config();
        db.viewRecords(query, headers, columns);
    }

    // ==================== VIEW USERS (ADMIN) ====================
    public static void viewUsers() {
        String query = "SELECT * FROM tbl_user";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] columns = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        config db = new config();
        db.viewRecords(query, headers, columns);
    }

    // ==================== UPDATE CUSTOMER ====================
    public void updateCustomer() {
        Scanner sc = new Scanner(System.in);
        config db = new config();

        System.out.print("Enter Customer ID to update: ");
        int custId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter new Customer Name: ");
        String newName = sc.nextLine();

        System.out.print("Enter new Contact: ");
        String newContact = sc.nextLine();

        System.out.print("Enter new Address: ");
        String newAddress = sc.nextLine();

        String sql = "UPDATE tbl_customer SET c_name = ?, c_contact = ?, c_address = ? WHERE customer_id = ?";
        db.updateRecord(sql, newName, newContact, newAddress, custId);

        System.out.println("Customer updated successfully.");
    }

    // ==================== DELETE CUSTOMER ====================
    public void deleteCustomer() {
        Scanner sc = new Scanner(System.in);
        config db = new config();

        System.out.print("Enter Customer ID to delete: ");
        int custId = sc.nextInt();

        String sql = "DELETE FROM tbl_customer WHERE customer_id = ?";
        db.deleteRecord(sql, custId);

        System.out.println("Customer deleted successfully.");
    }

    // ==================== LOGIN SYSTEM ====================
    public static void log() {
        config db = new config();
        db.connectDB();
        int choice;
        char cont;
        Scanner sc = new Scanner(System.in);

        do {
            System.out.println("===== MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter email: ");
                    String em = sc.next();
                    System.out.print("Enter Password: ");
                    String pas = sc.next();

                    while (true) {
                        String qry = "SELECT * FROM tbl_user WHERE u_email = ? AND u_pass = ?";
                        java.util.List<java.util.Map<String, Object>> result = db.fetchRecords(qry, em, pas);

                        if (result.isEmpty()) {
                            System.out.println("INVALID CREDENTIALS");
                            break;
                        } else {
                            java.util.Map<String, Object> user = result.get(0);
                            String stat = user.get("u_status").toString();
                            String type = user.get("u_type").toString();

                            if (stat.equals("Pending")) {
                                System.out.println("Account is Pending, Contact the Admin!");
                                break;
                            } else {
                                System.out.println("LOGIN SUCCESS!");
                                if (type.equals("Admin")) {
                                    System.out.println("WELCOME TO ADMIN DASHBOARD");
                                    System.out.println("1. Approve Account!");
                                    int respo = sc.nextInt();

                                    switch (respo) {
                                        case 1:
                                            viewUsers();
                                            System.out.print("Enter ID to Approve: ");
                                            int ids = sc.nextInt();

                                            String sql = "UPDATE tbl_user SET u_status = ? WHERE u_id = ?";
                                            db.updateRecord(sql, "Approved", ids);
                                            break;
                                    }
                                } else if (type.equals("Staff")) {
                                    System.out.println("WELCOME TO STAFF DASHBOARD");
                                    staff();
                                }
                                break;
                            }
                        }
                    }
                    break;

                case 2:
                    System.out.print("Enter user name: ");
                    String name = sc.next();
                    System.out.print("Enter user email: ");
                    String email = sc.next();

                    while (true) {
                        String qry = "SELECT * FROM tbl_user WHERE u_email = ?";
                        java.util.List<java.util.Map<String, Object>> result = db.fetchRecords(qry, email);

                        if (result.isEmpty()) {
                            break;
                        } else {
                            System.out.print("Email already exists, Enter another Email: ");
                            email = sc.next();
                        }
                    }

                    System.out.print("Enter user Type (1 - Admin / 2 - Staff): ");
                    int type = sc.nextInt();
                    while (type > 2 || type < 1) {
                        System.out.print("Invalid, choose between 1 & 2 only: ");
                        type = sc.nextInt();
                    }

                    String tp = (type == 1) ? "Admin" : "Staff";

                    System.out.print("Enter Password: ");
                    String pass = sc.next();

                    String sql = "INSERT INTO tbl_user(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
                    db.addRecord(sql, name, email, tp, "Pending", pass);
                    break;

                case 3:
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

            System.out.print("Do you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Thank you! Program ended.");
    }
}
