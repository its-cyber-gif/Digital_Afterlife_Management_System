package com.project.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Properties;
import java.io.InputStream;

public class TransactionDemo {

    public static void main(String[] args) {
        simpleTransaction();
        conflictingTransactions();
        simpleTransactionTwo();
        conflictingTransactionsTwo();
        conflictingTransactionsThree();
        checkDatabaseState();
    }

    public static void simpleTransaction() {
        System.out.println("=== Simple Transaction Demo ===");
        String updateQuery = "UPDATE DIGITAL_ASSET SET status = 'Transferred' WHERE asset_id = 1";

        try (Connection con = createNewConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(updateQuery)) {
                int rowsAffected = ps.executeUpdate();
                System.out.println("Rows affected: " + rowsAffected);

                // Check current status
                String selectQuery = "SELECT status FROM DIGITAL_ASSET WHERE asset_id = 1";
                try (PreparedStatement selectPs = con.prepareStatement(selectQuery);
                     var rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Asset 1 status before commit: " + rs.getString("status"));
                    }
                }

                con.commit();
                System.out.println("Transaction committed successfully!");
                try (PreparedStatement selectPs = con.prepareStatement(selectQuery);
                     var rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Asset 1 status after commit: " + rs.getString("status"));
                    }
                }

            } catch (SQLException e) {
                con.rollback();
                System.out.println("Transaction rolled back due to error: " + e.getMessage());
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void conflictingTransactions() {
        System.out.println("\n=== Conflicting Transactions Demo ===");
        try (Connection con = createNewConnection()) {
            con.setAutoCommit(true);
            try (PreparedStatement ps = con.prepareStatement("UPDATE DIGITAL_ASSET SET status = 'Active' WHERE asset_id = 2")) {
                ps.executeUpdate();
                System.out.println("Reset asset 2 status to 'Active'");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        Thread t1 = new Thread(() -> {
            try (Connection con = createNewConnection()) {
                con.setAutoCommit(false);
                con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);

                System.out.println("Transaction 1: Reading asset 2 status...");
                String selectQuery = "SELECT status FROM DIGITAL_ASSET WHERE asset_id = 2";
                try (PreparedStatement selectPs = con.prepareStatement(selectQuery);
                     var rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Transaction 1: Asset 2 status = " + rs.getString("status"));
                    }
                }
                Thread.sleep(1000);

                System.out.println("Transaction 1: Updating asset 2 to 'Transferred'");
                String updateQuery = "UPDATE DIGITAL_ASSET SET status = 'Transferred' WHERE asset_id = 2";
                try (PreparedStatement updatePs = con.prepareStatement(updateQuery)) {
                    updatePs.executeUpdate();
                }

                con.commit();
                System.out.println("Transaction 1: Committed");

            } catch (SQLException | InterruptedException e) {
                System.out.println("Transaction 1 failed: " + e.getMessage());
            }
        });

        Thread t2 = new Thread(() -> {
            try (Connection con = createNewConnection()) {
                con.setAutoCommit(false);
                con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                Thread.sleep(500);

                System.out.println("Transaction 2: Reading asset 2 status...");
                String selectQuery = "SELECT status FROM DIGITAL_ASSET WHERE asset_id = 2";
                try (PreparedStatement selectPs = con.prepareStatement(selectQuery);
                     var rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Transaction 2: Asset 2 status = " + rs.getString("status"));
                    }
                }

                System.out.println("Transaction 2: Updating asset 2 to 'Locked'");
                String updateQuery = "UPDATE DIGITAL_ASSET SET status = 'Locked' WHERE asset_id = 2";
                try (PreparedStatement updatePs = con.prepareStatement(updateQuery)) {
                    updatePs.executeUpdate();
                }

                con.commit();
                System.out.println("Transaction 2: Committed");

            } catch (SQLException | InterruptedException e) {
                System.out.println("Transaction 2 failed: " + e.getMessage());
            }
        });

        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        try (Connection con = createNewConnection()) {
            try (PreparedStatement ps = con.prepareStatement("SELECT status FROM DIGITAL_ASSET WHERE asset_id = 2");
                 var rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Final asset 2 status: " + rs.getString("status"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void simpleTransactionTwo() {
        System.out.println("\n=== Second Simple Transaction Demo ===");
        String updateQuery = "UPDATE DIGITAL_ASSET SET status = 'Archived' WHERE asset_id = 3";

        try (Connection con = createNewConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(updateQuery)) {
                int rowsAffected = ps.executeUpdate();
                System.out.println("Rows affected: " + rowsAffected);
                String selectQuery = "SELECT status FROM DIGITAL_ASSET WHERE asset_id = 3";
                try (PreparedStatement selectPs = con.prepareStatement(selectQuery);
                     var rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Asset 3 status before commit: " + rs.getString("status"));
                    }
                }
                con.commit();
                System.out.println("Second simple transaction committed successfully!");
                try (PreparedStatement selectPs = con.prepareStatement(selectQuery);
                     var rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Asset 3 status after commit: " + rs.getString("status"));
                    }
                }
            } catch (SQLException e) {
                con.rollback();
                System.out.println("Second simple transaction rolled back due to error: " + e.getMessage());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void conflictingTransactionsTwo() {
        System.out.println("\n=== Second Conflicting Transactions Demo ===");
        try (Connection con = createNewConnection()) {
            con.setAutoCommit(true);
            try (PreparedStatement ps = con.prepareStatement("UPDATE DIGITAL_ASSET SET status = 'Active' WHERE asset_id = 4")) {
                ps.executeUpdate();
                System.out.println("Reset asset 4 status to 'Active'");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        Thread t3 = new Thread(() -> {
            try (Connection con = createNewConnection()) {
                con.setAutoCommit(false);
                con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                System.out.println("Transaction 3: Reading asset 4 status...");
                String selectQuery = "SELECT status FROM DIGITAL_ASSET WHERE asset_id = 4";
                try (PreparedStatement selectPs = con.prepareStatement(selectQuery);
                     var rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Transaction 3: Asset 4 status = " + rs.getString("status"));
                    }
                }
                Thread.sleep(800);
                System.out.println("Transaction 3: Updating asset 4 to 'Pending Transfer'");
                String updateQuery = "UPDATE DIGITAL_ASSET SET status = 'Pending Transfer' WHERE asset_id = 4";
                try (PreparedStatement updatePs = con.prepareStatement(updateQuery)) {
                    updatePs.executeUpdate();
                }
                con.commit();
                System.out.println("Transaction 3: Committed");
            } catch (SQLException | InterruptedException e) {
                System.out.println("Transaction 3 failed: " + e.getMessage());
            }
        });

        Thread t4 = new Thread(() -> {
            try (Connection con = createNewConnection()) {
                con.setAutoCommit(false);
                con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                Thread.sleep(300);
                System.out.println("Transaction 4: Reading asset 4 status...");
                String selectQuery = "SELECT status FROM DIGITAL_ASSET WHERE asset_id = 4";
                try (PreparedStatement selectPs = con.prepareStatement(selectQuery);
                     var rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Transaction 4: Asset 4 status = " + rs.getString("status"));
                    }
                }
                System.out.println("Transaction 4: Updating asset 4 to 'Locked'");
                String updateQuery = "UPDATE DIGITAL_ASSET SET status = 'Locked' WHERE asset_id = 4";
                try (PreparedStatement updatePs = con.prepareStatement(updateQuery)) {
                    updatePs.executeUpdate();
                }
                con.commit();
                System.out.println("Transaction 4: Committed");
            } catch (SQLException | InterruptedException e) {
                System.out.println("Transaction 4 failed: " + e.getMessage());
            }
        });

        t3.start();
        t4.start();
        try {
            t3.join();
            t4.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        try (Connection con = createNewConnection()) {
            try (PreparedStatement ps = con.prepareStatement("SELECT status FROM DIGITAL_ASSET WHERE asset_id = 4");
                 var rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Final asset 4 status: " + rs.getString("status"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void conflictingTransactionsThree() {
        System.out.println("\n=== Third Conflicting Transactions Demo ===");
        try (Connection con = createNewConnection()) {
            con.setAutoCommit(true);
            try (PreparedStatement ps = con.prepareStatement("UPDATE DIGITAL_ASSET SET status = 'Active' WHERE asset_id = 5")) {
                ps.executeUpdate();
                System.out.println("Reset asset 5 status to 'Active'");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        Thread t5 = new Thread(() -> {
            try (Connection con = createNewConnection()) {
                con.setAutoCommit(false);
                con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                System.out.println("Transaction 5: Reading asset 5 status...");
                String selectQuery = "SELECT status FROM DIGITAL_ASSET WHERE asset_id = 5";
                try (PreparedStatement selectPs = con.prepareStatement(selectQuery);
                     var rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Transaction 5: Asset 5 status = " + rs.getString("status"));
                    }
                }
                Thread.sleep(600);
                System.out.println("Transaction 5: Updating asset 5 to 'Expired'");
                String updateQuery = "UPDATE DIGITAL_ASSET SET status = 'Expired' WHERE asset_id = 5";
                try (PreparedStatement updatePs = con.prepareStatement(updateQuery)) {
                    updatePs.executeUpdate();
                }
                con.commit();
                System.out.println("Transaction 5: Committed");
            } catch (SQLException | InterruptedException e) {
                System.out.println("Transaction 5 failed: " + e.getMessage());
            }
        });

        Thread t6 = new Thread(() -> {
            try (Connection con = createNewConnection()) {
                con.setAutoCommit(false);
                con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                Thread.sleep(200);
                System.out.println("Transaction 6: Reading asset 5 status...");
                String selectQuery = "SELECT status FROM DIGITAL_ASSET WHERE asset_id = 5";
                try (PreparedStatement selectPs = con.prepareStatement(selectQuery);
                     var rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Transaction 6: Asset 5 status = " + rs.getString("status"));
                    }
                }
                System.out.println("Transaction 6: Updating asset 5 to 'Locked'");
                String updateQuery = "UPDATE DIGITAL_ASSET SET status = 'Locked' WHERE asset_id = 5";
                try (PreparedStatement updatePs = con.prepareStatement(updateQuery)) {
                    updatePs.executeUpdate();
                }
                con.commit();
                System.out.println("Transaction 6: Committed");
            } catch (SQLException | InterruptedException e) {
                System.out.println("Transaction 6 failed: " + e.getMessage());
            }
        });

        t5.start();
        t6.start();
        try {
            t5.join();
            t6.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        try (Connection con = createNewConnection()) {
            try (PreparedStatement ps = con.prepareStatement("SELECT status FROM DIGITAL_ASSET WHERE asset_id = 5");
                 var rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Final asset 5 status: " + rs.getString("status"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static Connection createNewConnection() throws SQLException {
        Properties props = new Properties();
        try (InputStream input = TransactionDemo.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new RuntimeException("application.properties file not found");
            }
            props.load(input);
        } catch (Exception e) {
            throw new SQLException("Failed to load properties", e);
        }
        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");
        return DriverManager.getConnection(url, username, password);
    }

    public static void checkDatabaseState() {
        System.out.println("\n=== Database State Check ===");
        try (Connection con = createNewConnection();
             PreparedStatement ps = con.prepareStatement("SELECT asset_id, status FROM DIGITAL_ASSET WHERE asset_id IN (1,2,3,4,5)");
             var rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.println("Asset " + rs.getInt("asset_id") + ": " + rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        try (Connection con = createNewConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM AUDIT_LOG ORDER BY timestamp DESC LIMIT 5");
             var rs = ps.executeQuery()) {
            System.out.println("\nRecent Audit Logs:");
            while (rs.next()) {
                System.out.println(rs.getString("action_type") + " on " + rs.getString("entity_name") + " " + rs.getInt("entity_id") + " by " + rs.getString("actor_role"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}