package repository;

import config.DbConnection;
import database.EmployeeDb;
import model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EmployeeRepository {


    public List<Employee> findAll() {
        List<Employee> emps = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY id"; // <-- add ORDER BY id

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pts = conn.prepareStatement(sql);
             ResultSet rs = pts.executeQuery()) {

            while (rs.next()) {
                Employee emp = new Employee();
                emp.setId(rs.getLong("id"));
                emp.setFirstName(rs.getString("first_name"));
                emp.setLastName(rs.getString("last_name"));
                emp.setSalary(rs.getDouble("salary"));
                emp.setHireDate(rs.getDate("hire_date").toLocalDate());
                emps.add(emp);
            }
            return emps;

        } catch (SQLException e) {
            System.out.println("Error find all: " + e.getMessage()); // print actual error
        }
        return new ArrayList<>(); // return empty list, never null
    }

    public Employee save(Employee employee){
        String sql = """
                insert into employees (first_name, last_name, salary, hire_date)
                values (?, ?, ?, ?) returning *;
                """;
        Employee singleRecord = new Employee();
        try(Connection conn = DbConnection.getConnection();
            PreparedStatement pts = conn.prepareStatement(sql)){
                pts.setString(1, employee.getFirstName());
                pts.setString(2, employee.getLastName());
                pts.setDouble(3, employee.getSalary());
                pts.setDate(4, Date.valueOf(employee.getHireDate()));

                try(ResultSet rs = pts.executeQuery()){

                    if (rs.next()){
                        singleRecord.setId(rs.getLong("id"));
                        singleRecord.setFirstName(rs.getString("first_name"));
                        singleRecord.setLastName(rs.getString("last_name"));
                        singleRecord.setSalary(rs.getDouble("salary"));
                        singleRecord.setHireDate(
                                rs.getDate("hire_date").toLocalDate()
                        );
                    }
                }

        }catch(SQLException e){
            System.out.println("Error insert data.");
        }
        return singleRecord;

    }


    public Employee findById(Long id) {
        String sql = "SELECT * FROM employees WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pts = conn.prepareStatement(sql)) {

            pts.setLong(1, id);

            try (ResultSet rs = pts.executeQuery()) {
                if (rs.next()) {
                    Employee emp = new Employee();
                    emp.setId(rs.getLong("id"));
                    emp.setFirstName(rs.getString("first_name"));
                    emp.setLastName(rs.getString("last_name"));
                    emp.setSalary(rs.getDouble("salary"));
                    emp.setHireDate(rs.getDate("hire_date").toLocalDate());
                    return emp;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding employee by ID.");
        }
        return null;
    }

    public Employee update(Long id, Employee employee) {
        String sql = "UPDATE employees SET first_name = ?, last_name = ?, salary = ?, hire_date = ? WHERE id = ? RETURNING *";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pts = conn.prepareStatement(sql)) {

            pts.setString(1, employee.getFirstName());
            pts.setString(2, employee.getLastName());
            pts.setDouble(3, employee.getSalary());
            pts.setDate(4, Date.valueOf(employee.getHireDate()));
            pts.setLong(5, id);


            ResultSet rs = pts.executeQuery();
            if (rs.next()) {
                Employee updated = new Employee();
                updated.setId(rs.getLong("id"));
                updated.setFirstName(rs.getString("first_name"));
                updated.setLastName(rs.getString("last_name"));
                updated.setSalary(rs.getDouble("salary"));
                updated.setHireDate(rs.getDate("hire_date").toLocalDate());
                return updated;
            }

        } catch (SQLException e) {

            System.out.println("Error updating employee: " + e.getMessage());
        }
        return null;
    }


    public boolean deleteById(Long id) {
        String deleteSql = "DELETE FROM employees WHERE id = ?";

        String resequenceSql = """
        CREATE TEMP SEQUENCE IF NOT EXISTS temp_reseq START 1;
        ALTER SEQUENCE temp_reseq RESTART WITH 1;
        UPDATE employees SET id = nextval('temp_reseq') ORDER BY id;
        DROP SEQUENCE temp_reseq;
        """;

        String resetSequenceSql = "SELECT setval('employees_id_seq', (SELECT COALESCE(MAX(id), 0) FROM employees))";

        try (Connection conn = DbConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                    deleteStmt.setLong(1, id);
                    int rows = deleteStmt.executeUpdate();
                    if (rows == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                        UPDATE employees
                        SET id = sub.new_id
                        FROM (
                            SELECT id, ROW_NUMBER() OVER (ORDER BY id) AS new_id
                            FROM employees
                        ) AS sub
                        WHERE employees.id = sub.id
                    """);
                }

                try (PreparedStatement stmt = conn.prepareStatement(resetSequenceSql)) {
                    stmt.executeQuery();
                }
                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Error during delete + resequence: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error connecting for delete: " + e.getMessage());
            return false;
        }
    }

}
