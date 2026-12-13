package poem;

import java.sql.*;
import java.util.*;
import java.io.*;

public final class DB {
    static final Properties P = new Properties();
    static {
        try (InputStream in = DB.class.getResourceAsStream("/db.properties")) {
            if (in != null)
                P.load(in);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection open() throws SQLException {
        return DriverManager.getConnection(P.getProperty("url"), P.getProperty("user"), P.getProperty("password"));
    }

    static PreparedStatement statement(Connection c, String sql, Object... a) throws SQLException {
        PreparedStatement s = c.prepareStatement(sql);
        for (int i = 0; i < a.length; i++)
            s.setObject(i + 1, a[i]);
        return s;
    }

    public static List<Map<String, Object>> q(String sql, Object... a) throws SQLException {
        try (Connection c = open(); PreparedStatement s = statement(c, sql, a); ResultSet r = s.executeQuery()) {
            List<Map<String, Object>> l = new ArrayList<>();
            ResultSetMetaData m = r.getMetaData();
            while (r.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= m.getColumnCount(); i++)
                    row.put(m.getColumnLabel(i), r.getObject(i));
                l.add(row);
            }
            return l;
        }
    }

    public static int x(String sql, Object... a) throws SQLException {
        try (Connection c = open(); PreparedStatement s = statement(c, sql, a)) {
            return s.executeUpdate();
        }
    }

    public static Map<String, Object> one(String sql, Object... a) throws SQLException {
        List<Map<String, Object>> l = q(sql, a);
        return l.isEmpty() ? null : l.get(0);
    }
}
