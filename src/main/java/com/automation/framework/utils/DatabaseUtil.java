package com.automation.framework.utils;

import com.automation.framework.config.ConfigLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC database utility.
 * Connection details are loaded from the active environment properties file.
 *
 * Required keys in <env>.properties:
 *   db.url       = jdbc:mysql://localhost:3306/mydb
 *   db.username  = root
 *   db.password  = secret
 *
 * Usage:
 *   List<Map<String, String>> rows = DatabaseUtil.query("SELECT * FROM users WHERE id=1");
 *   int count = DatabaseUtil.queryInt("SELECT COUNT(*) FROM orders");
 *   DatabaseUtil.execute("UPDATE users SET status='active' WHERE id=1");
 */
public class DatabaseUtil {

    private static final Logger log = LogManager.getLogger(DatabaseUtil.class);

    private DatabaseUtil() {}

    /** Execute a SELECT and return rows as a list of column-name → value maps. */
    public static List<Map<String, String>> query(String sql) {
        List<Map<String, String>> results = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();

            while (rs.next()) {
                Map<String, String> row = new LinkedHashMap<>();
                for (int i = 1; i <= cols; i++) {
                    row.put(meta.getColumnLabel(i), rs.getString(i));
                }
                results.add(row);
            }
            log.info("Query returned {} row(s): {}", results.size(), sql);
        } catch (SQLException e) {
            throw new RuntimeException("Query failed: " + sql, e);
        }
        return results;
    }

    /** Execute a SELECT that returns a single integer (e.g. COUNT). */
    public static int queryInt(String sql) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException("queryInt failed: " + sql, e);
        }
        return 0;
    }

    /** Execute a single string value query. */
    public static String queryString(String sql) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getString(1);
        } catch (SQLException e) {
            throw new RuntimeException("queryString failed: " + sql, e);
        }
        return null;
    }

    /** Execute an INSERT / UPDATE / DELETE. Returns affected row count. */
    public static int execute(String sql) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            int rows = stmt.executeUpdate();
            log.info("Executed ({} row(s) affected): {}", rows, sql);
            return rows;
        } catch (SQLException e) {
            throw new RuntimeException("Execute failed: " + sql, e);
        }
    }

    private static Connection getConnection() throws SQLException {
        ConfigLoader cfg = ConfigLoader.getInstance();
        String url  = cfg.get("db.url");
        String user = cfg.get("db.username");
        String pass = cfg.get("db.password");

        if (url.isBlank()) {
            throw new IllegalStateException("db.url not configured in environment properties.");
        }
        return DriverManager.getConnection(url, user, pass);
    }
}
