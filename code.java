import java.sql.*;
import java.util.Scanner;

class CarRentalSystem{

    static final String URL  = "jdbc:oracle:thin:@localhost:1521:xe";
    static final String USER = "system";
    static final String PASS = "sakti";

    static Connection con;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) throws Exception {

        Class.forName("oracle.jdbc.driver.OracleDriver");
        con = DriverManager.getConnection(URL, USER, PASS);

        createTables();
        insertCars(); 

        int choice;
        do {
            System.out.println("\n===== CAR RENTAL SYSTEM =====");
            System.out.println("1. Add Customer");
            System.out.println("2. View Available Cars");
            System.out.println("3. Rent Car");
            System.out.println("4. Return Car");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1: addCustomer(); break;
                case 2: viewCars(); break;
                case 3: rentCar(); break;
                case 4: returnCar(); break;
                case 5: System.out.println("Thank you!"); break;
                default: System.out.println("Invalid choice");
            }
        } while (choice != 5);

        con.close();
    }

    static void createTables() throws Exception {

        Statement st = con.createStatement();

        try {
            st.executeUpdate(
                "CREATE TABLE customers (" +
                "customer_id NUMBER PRIMARY KEY, " +
                "name VARCHAR2(100), " +
                "phone VARCHAR2(15), " +
                "license_no VARCHAR2(20))"
            );
        } catch (SQLException e) {}

        try {
            st.executeUpdate(
                "CREATE TABLE cars (" +
                "car_id NUMBER PRIMARY KEY, " +
                "car_name VARCHAR2(50), " +
                "car_type VARCHAR2(30), " +
                "price_per_day NUMBER, " +
                "status VARCHAR2(20))"
            );
        } catch (SQLException e) {}

        try {
            st.executeUpdate(
                "CREATE TABLE rentals (" +
                "rental_id NUMBER PRIMARY KEY, " +
                "customer_id NUMBER, " +
                "car_id NUMBER, " +
                "start_date DATE, " +
                "end_date DATE, " +
                "total_days NUMBER, " +
                "total_cost NUMBER)"
            );
        } catch (SQLException e) {}
    }

    static void insertCars() throws Exception {

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM cars");
        rs.next();

        if (rs.getInt(1) == 0) {
            st.executeUpdate("INSERT INTO cars VALUES (101,'Swift','Hatchback',1500,'AVAILABLE')");
            st.executeUpdate("INSERT INTO cars VALUES (102,'Creta','SUV',2500,'AVAILABLE')");
            st.executeUpdate("INSERT INTO cars VALUES (103,'Verna','Sedan',2200,'AVAILABLE')");
        }
    }

    static void addCustomer() throws Exception {

        System.out.print("Customer ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Name: ");
        String name = sc.nextLine();

        System.out.print("Phone: ");
        String phone = sc.nextLine();

        System.out.print("License No: ");
        String license = sc.nextLine();

        String sql =
            "INSERT INTO customers (customer_id, name, phone, license_no) VALUES (?,?,?,?)";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        ps.setString(2, name);
        ps.setString(3, phone);
        ps.setString(4, license);

        ps.executeUpdate();
        System.out.println("Customer added successfully!");
    }

    static void viewCars() throws Exception {

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM cars WHERE status='AVAILABLE'");

        System.out.println("\nAvailable Cars:");
        while (rs.next()) {
            System.out.println(
                rs.getInt(1) + " | " +
                rs.getString(2) + " | " +
                rs.getString(3) + " | ₹" +
                rs.getInt(4)
            );
        }
    }

    static void rentCar() throws Exception {

        System.out.print("Rental ID: ");
        int rentalId = sc.nextInt();

        System.out.print("Customer ID: ");
        int customerId = sc.nextInt();

        System.out.print("Car ID: ");
        int carId = sc.nextInt();

        System.out.print("No. of days: ");
        int days = sc.nextInt();

        PreparedStatement ps1 =
            con.prepareStatement("SELECT price_per_day FROM cars WHERE car_id=? AND status='AVAILABLE'");
        ps1.setInt(1, carId);
        ResultSet rs = ps1.executeQuery();

        if (!rs.next()) {
            System.out.println("Car not available!");
            return;
        }

        int price = rs.getInt(1);
        int totalCost = price * days;

        java.sql.Date startDate =
            new java.sql.Date(System.currentTimeMillis());
        java.sql.Date endDate =
            new java.sql.Date(System.currentTimeMillis() + days * 24L * 60 * 60 * 1000);

        PreparedStatement ps2 =
            con.prepareStatement(
                "INSERT INTO rentals (rental_id, customer_id, car_id, start_date, end_date, total_days, total_cost) " +
                "VALUES (?,?,?,?,?,?,?)"
            );

        ps2.setInt(1, rentalId);
        ps2.setInt(2, customerId);
        ps2.setInt(3, carId);
        ps2.setDate(4, startDate);
        ps2.setDate(5, endDate);
        ps2.setInt(6, days);
        ps2.setInt(7, totalCost);
        ps2.executeUpdate();

        PreparedStatement ps3 =
            con.prepareStatement("UPDATE cars SET status='RENTED' WHERE car_id=?");
        ps3.setInt(1, carId);
        ps3.executeUpdate();

        System.out.println("Car rented successfully!");
        System.out.println("Total Cost: ₹" + totalCost);
    }

    static void returnCar() throws Exception {

        System.out.print("Car ID: ");
        int carId = sc.nextInt();

        PreparedStatement ps =
            con.prepareStatement("UPDATE cars SET status='AVAILABLE' WHERE car_id=?");
        ps.setInt(1, carId);
        ps.executeUpdate();

        System.out.println("Car returned successfully!");
    }
}
