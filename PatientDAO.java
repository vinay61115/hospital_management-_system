
package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class PatientDAO {

    static Scanner sc = new Scanner(System.in);

    // Read integer safely
    static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // 1. Insert patient records using user input
    static void addPatients() throws SQLException {
        int count = readInt("How many patients do you want to add? ");

        if (count <= 0) {
            System.out.println("Enter a count greater than zero.");
            return;
        }

        String sql = "INSERT INTO Patient (name, age, gender, contact) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 1; i <= count; i++) {
                System.out.println("\nPatient " + i);

                System.out.print("Enter patient name: ");
                String name = sc.nextLine();

                int age = readInt("Enter age: ");

                System.out.print("Enter gender: ");
                String gender = sc.nextLine();

                System.out.print("Enter contact number: ");
                String contact = sc.nextLine();

                if (name.isBlank() || age <= 0) {
                    System.out.println("Invalid patient details. Skipping.");
                    continue;
                }

                ps.setString(1, name);
                ps.setInt(2, age);
                ps.setString(3, gender);
                ps.setString(4, contact);

                ps.executeUpdate();
                System.out.println("Patient added successfully.");
            }
        }
    }

    // 2. Display all patients
    static void viewPatients() throws SQLException {
        String sql = "SELECT * FROM Patient";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                    rs.getInt("patient_id") + " | " +
                    rs.getString("name") + " | " +
                    rs.getInt("age") + " | " +
                    rs.getString("gender") + " | " +
                    rs.getString("contact")
                );
            }
        }
    }

    // 3. Search patient by ID
    static void searchPatient() throws SQLException {
        int id = readInt("Enter patient ID: ");

        String sql = "SELECT * FROM Patient WHERE patient_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("ID: " + rs.getInt("patient_id"));
                    System.out.println("Name: " + rs.getString("name"));
                    System.out.println("Age: " + rs.getInt("age"));
                    System.out.println("Gender: " + rs.getString("gender"));
                    System.out.println("Contact: " + rs.getString("contact"));
                } else {
                    System.out.println("Patient not found.");
                }
            }
        }
    }

    // 4. Patients older than 50
    static void patientsAbove50() throws SQLException {
        String sql = "SELECT * FROM Patient WHERE age > ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, 50);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(
                        rs.getInt("patient_id") + " | " +
                        rs.getString("name") + " | Age: " +
                        rs.getInt("age")
                    );
                }
            }
        }
    }

    // 5. Update patient contact
    static void updateContact() throws SQLException {
        int id = readInt("Enter patient ID: ");

        System.out.print("Enter new contact number: ");
        String contact = sc.nextLine();

        String sql = "UPDATE Patient SET contact = ? WHERE patient_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, contact);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Contact updated successfully.");
            } else {
                System.out.println("Patient not found.");
            }
        }
    }

    // 6. Delete patient
    static void deletePatient() throws SQLException {
        int id = readInt("Enter patient ID to delete: ");

        String sql = "DELETE FROM Patient WHERE patient_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Patient deleted successfully.");
            } else {
                System.out.println("Patient not found.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                System.out.println(
                    "Cannot delete: this patient has appointments. "
                    + "Handle their appointments first."
                );
            } else {
                throw e;
            }
        }
    }

    // 7. Add doctor
    static void addDoctor() throws SQLException {
        System.out.print("Enter doctor name: ");
        String name = sc.nextLine();

        System.out.print("Enter specialization: ");
        String specialization = sc.nextLine();

        System.out.print("Enter contact number: ");
        String contact = sc.nextLine();

        String sql = "INSERT INTO Doctor (name, specialization, contact) "
                   + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, specialization);
            ps.setString(3, contact);

            ps.executeUpdate();
            System.out.println("Doctor added successfully.");
        }
    }

    // Display all doctors
    static void viewDoctors() throws SQLException {
        String sql = "SELECT * FROM Doctor";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                    rs.getInt("doctor_id") + " | " +
                    rs.getString("name") + " | " +
                    rs.getString("specialization") + " | " +
                    rs.getString("contact")
                );
            }
        }
    }

    // 8. Search doctors by specialization
    static void searchDoctors() throws SQLException {
        System.out.print("Enter specialization: ");
        String specialization = sc.nextLine();

        String sql = "SELECT * FROM Doctor WHERE specialization = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, specialization);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(
                        rs.getInt("doctor_id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getString("specialization")
                    );
                }
            }
        }
    }

    // 9. Book appointment
    static void bookAppointment() throws SQLException {
        int patientId = readInt("Enter patient ID: ");
        int doctorId = readInt("Enter doctor ID: ");

        System.out.print("Enter appointment date (YYYY-MM-DD): ");
        String date = sc.nextLine().trim();

        String sql = "INSERT INTO Appointment "
                   + "(patient_id, doctor_id, appointment_date) "
                   + "VALUES (?, ?, ?)";

        try {
            java.sql.Date appointmentDate =
                java.sql.Date.valueOf(date);

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, patientId);
                ps.setInt(2, doctorId);
                ps.setDate(3, appointmentDate);

                ps.executeUpdate();
                System.out.println("Appointment booked successfully.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid date. Use YYYY-MM-DD.");
        } catch (SQLException e) {
            if (e.getErrorCode() == 1452) {
                System.out.println(
                    "Invalid patient ID or doctor ID. Check both IDs."
                );
            } else {
                throw e;
            }
        }
    }

    // 10. Display patient and doctor names using JOIN
    static void viewAppointments() throws SQLException {
        String sql =
            "SELECT p.name AS patient_name, "
          + "d.name AS doctor_name, a.appointment_date "
          + "FROM Appointment a "
          + "JOIN Patient p ON a.patient_id = p.patient_id "
          + "JOIN Doctor d ON a.doctor_id = d.doctor_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                    "Patient: " + rs.getString("patient_name") +
                    " | Doctor: " + rs.getString("doctor_name") +
                    " | Date: " + rs.getDate("appointment_date")
                );
            }
        }
    }

    // 11. Count registered patients
    static void countPatients() throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM Patient";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println(
                    "Total patients: " + rs.getInt("total")
                );
            }
        }
    }

    // 12. Count appointments for each doctor
    static void countAppointmentsByDoctor() throws SQLException {
        String sql =
            "SELECT d.doctor_id, d.name, COUNT(a.appointment_id) AS total "
          + "FROM Doctor d "
          + "LEFT JOIN Appointment a ON d.doctor_id = a.doctor_id "
          + "GROUP BY d.doctor_id, d.name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                    "Doctor ID: " + rs.getInt("doctor_id") +
                    " | Name: " + rs.getString("name") +
                    " | Appointments: " + rs.getInt("total")
                );
            }
        }
    }

    // Main menu
    public static void main(String[] args) {

        while (true) {
            System.out.println("\n===== HOSPITAL MANAGEMENT SYSTEM =====");
            System.out.println("1. Add patients");
            System.out.println("2. View all patients");
            System.out.println("3. Search patient by ID");
            System.out.println("4. Patients older than 50");
            System.out.println("5. Update patient contact");
            System.out.println("6. Delete patient");
            System.out.println("7. Add doctor");
            System.out.println("8. Search doctors by specialization");
            System.out.println("9. Book appointment");
            System.out.println("10. View appointments (JOIN)");
            System.out.println("11. Count total patients");
            System.out.println("12. Count appointments per doctor");
            System.out.println("13. View all doctors");
            System.out.println("14. Exit");

            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        addPatients();
                        break;
                    case 2:
                        viewPatients();
                        break;
                    case 3:
                        searchPatient();
                        break;
                    case 4:
                        patientsAbove50();
                        break;
                    case 5:
                        updateContact();
                        break;
                    case 6:
                        deletePatient();
                        break;
                    case 7:
                        addDoctor();
                        break;
                    case 8:
                        searchDoctors();
                        break;
                    case 9:
                        bookAppointment();
                        break;
                    case 10:
                        viewAppointments();
                        break;
                    case 11:
                        countPatients();
                        break;
                    case 12:
                        countAppointmentsByDoctor();
                        break;
                    case 13:
                        viewDoctors();
                        break;
                    case 14:
                        System.out.println("Program closed.");
                        sc.close();
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }
}
