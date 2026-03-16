package com.example.restaurant.database;

import com.example.restaurant.Model.MenuItem;

import java.sql.*;
import java.util.List;

public class DatabaseManager {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/kasikota" +
                    "?useSSL=false" +
                    "&allowPublicKeyRetrieval=true" +
                    "&serverTimezone=UTC" +
                    "&useUnicode=true" +
                    "&characterEncoding=UTF-8" +
                    "&autoReconnect=true";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "123456";

    // ─── Load MySQL driver ────────────────────────────────────────────────────

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✔ MySQL driver loaded.");
        } catch (ClassNotFoundException e) {
            System.err.println("✘ Driver missing: "
                    + e.getMessage());
        }
    }

    // ─── Get connection ───────────────────────────────────────────────────────

    public static Connection getConnection()
            throws SQLException {
        return DriverManager.getConnection(
                DB_URL, DB_USER, DB_PASS);
    }

    // ─── Test connection on startup ───────────────────────────────────────────

    public static void initDatabase() {
        try (Connection conn = getConnection()) {
            System.out.println(
                    "✔ Connected to MySQL: kasikota");
        } catch (SQLException e) {
            System.err.println(
                    "✘ Connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ─── LOGIN ────────────────────────────────────────────────────────────────

    public static String loginUser(String email,
                                   String password) {
        String sql =
                "SELECT full_name FROM users " +
                        "WHERE email = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase());
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println(
                        "✔ Login OK: " + email);
                return rs.getString("full_name");
            } else {
                System.out.println(
                        "✘ Login failed — no match: " + email);
            }
        } catch (SQLException e) {
            System.err.println(
                    "✘ Login error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // ─── REGISTER ─────────────────────────────────────────────────────────────

    public static boolean registerUser(String fullName,
                                       String email,
                                       String password) {
        String normEmail = email.trim().toLowerCase();

        System.out.println("--- REGISTER START ---");
        System.out.println("Name    : " + fullName);
        System.out.println("Email   : " + normEmail);
        System.out.println("Pass len: " + password.length());

        // Test connection first
        try (Connection testConn = getConnection()) {
            System.out.println(
                    "✔ Connection OK before insert");
        } catch (SQLException e) {
            System.err.println(
                    "✘ Cannot connect: " + e.getMessage());
            e.printStackTrace();
            return false;
        }

        String sql =
                "INSERT INTO users " +
                        "(full_name, email, password) " +
                        "VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setString(1, fullName.trim());
            ps.setString(2, normEmail);
            ps.setString(3, password);

            System.out.println("Executing INSERT...");

            int rows = ps.executeUpdate();

            System.out.println(
                    "✔ INSERT done. Rows: " + rows);

            return rows > 0;

        } catch (SQLIntegrityConstraintViolationException e) {
            System.err.println(
                    "✘ Duplicate email: " + normEmail);
            return false;
        } catch (SQLException e) {
            System.err.println(
                    "✘ Register SQL error: " + e.getMessage());
            System.err.println(
                    "  SQL State : " + e.getSQLState());
            System.err.println(
                    "  Error Code: " + e.getErrorCode());
            e.printStackTrace();
            return false;
        }
    }

    // ─── EMAIL EXISTS ─────────────────────────────────────────────────────────

    public static boolean emailExists(String email) {
        String sql =
                "SELECT id FROM users WHERE email = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            ResultSet rs = ps.executeQuery();
            boolean exists = rs.next();
            System.out.println(
                    "Email exists [" + email + "]: " + exists);
            return exists;
        } catch (SQLException e) {
            System.err.println(
                    "✘ Email check error: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // ─── SAVE ORDER ───────────────────────────────────────────────────────────

    public static int saveOrder(String cashier,
                                double total,
                                double tendered,
                                double change,
                                List<MenuItem> items) {

        String orderSql =
                "INSERT INTO orders " +
                        "(cashier, total, tendered, change_amt) " +
                        "VALUES (?, ?, ?, ?)";

        String itemSql =
                "INSERT INTO order_items " +
                        "(order_id, category, item_name, price) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            int orderId = -1;

            try (PreparedStatement ps =
                         conn.prepareStatement(orderSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, cashier);
                ps.setDouble(2, total);
                ps.setDouble(3, tendered);
                ps.setDouble(4, change);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) orderId = keys.getInt(1);
            }

            if (orderId > 0) {
                try (PreparedStatement ps =
                             conn.prepareStatement(itemSql)) {
                    for (MenuItem item : items) {
                        ps.setInt(1, orderId);
                        ps.setString(2, item.getCategory());
                        ps.setString(3, item.getName());
                        ps.setDouble(4, item.getPrice());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }

            conn.commit();
            System.out.println(
                    "✔ Order #" + orderId + " saved.");
            return orderId;

        } catch (SQLException e) {
            System.err.println(
                    "✘ Save order error: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }
}