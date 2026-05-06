package kz.testing.dao;

import kz.testing.model.Role;
import kz.testing.util.LogUtil;
import kz.testing.util.PasswordUtil;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.Objects;
import java.util.Properties;
import java.util.stream.Collectors;

/** SQLite дерекқорымен жұмыс: қосылу, кестелерді құру, бастапқы деректер. */
public final class Database {
    private static final String DEFAULT_DB_PATH = "knowledge_testing.db";

    private Database() {}

    /**
     * Сетевой режим:
     * - по умолчанию используется локальный файл knowledge_testing.db;
     * - если рядом с jar есть app.properties и там указан db.path,
     *   приложение подключится к этому файлу.
     *
     * Пример для двух компьютеров в одной сети:
     * db.path=\\\\192.168.1.10\\shared\\knowledge_testing.db
     */
    private static String resolveDbUrl() {
        Properties properties = new Properties();
        File config = new File("app.properties");
        if (config.exists()) {
            try (FileInputStream fis = new FileInputStream(config)) {
                properties.load(fis);
            } catch (IOException e) {
                LogUtil.getLogger().warning("app.properties оқылмады: " + e.getMessage());
            }
        }
        String path = properties.getProperty("db.path", DEFAULT_DB_PATH).trim();
        if (path.isEmpty()) path = DEFAULT_DB_PATH;
        LogUtil.getLogger().info("SQLite DB path: " + path);
        return "jdbc:sqlite:" + path;
    }

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(resolveDbUrl());
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA busy_timeout = 5000");
            st.execute("PRAGMA journal_mode = WAL");
        }
        return connection;
    }

    public static void initialize() {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            String sql = new BufferedReader(new InputStreamReader(
                    Objects.requireNonNull(Database.class.getResourceAsStream("/schema.sql")), StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));
            for (String part : sql.split(";")) {
                if (!part.trim().isEmpty()) statement.execute(part);
            }
            migrateUsersProfileColumns(connection);
            seedUsers(connection);
            seedGroups(connection);
            LogUtil.getLogger().info("Дерекқор дайындалды");
        } catch (Exception e) {
            LogUtil.getLogger().severe("Дерекқор қатесі: " + e.getMessage());
            throw new RuntimeException("Дерекқорды іске қосу қатесі", e);
        }
    }

    private static void migrateUsersProfileColumns(Connection connection) throws SQLException {
        addColumnIfMissing(connection, "users", "photo_path", "TEXT DEFAULT ''");
        addColumnIfMissing(connection, "users", "notes", "TEXT DEFAULT ''");
    }

    private static void addColumnIfMissing(Connection connection, String table, String column, String definition) throws SQLException {
        boolean exists = false;
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rs.next()) {
                if (column.equalsIgnoreCase(rs.getString("name"))) {
                    exists = true;
                    break;
                }
            }
        }
        if (!exists) {
            try (Statement st = connection.createStatement()) {
                st.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            }
        }
    }

    private static void seedUsers(Connection connection) throws SQLException {
        insertUserIfNotExists(connection, "admin", "admin123", "Бас әкімші", Role.ADMIN);
        insertUserIfNotExists(connection, "teacher", "teacher123", "Demo Оқытушы", Role.TEACHER);
        insertUserIfNotExists(connection, "student", "student123", "Demo Студент", Role.STUDENT);
        insertUserIfNotExists(connection, "student2", "student123", "Екінші Студент", Role.STUDENT);
    }

    private static void seedGroups(Connection connection) throws SQLException {
        int teacherId = getUserId(connection, "teacher");
        int student1 = getUserId(connection, "student");
        int student2 = getUserId(connection, "student2");
        int groupId = insertGroupIfNotExists(connection, "CS-101", "Демо топ / демо группа", teacherId);
        insertGroupStudentIfNotExists(connection, groupId, student1);
        insertGroupStudentIfNotExists(connection, groupId, student2);
    }

    private static int getUserId(Connection c, String username) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM users WHERE username=?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static int insertGroupIfNotExists(Connection c, String name, String description, int teacherId) throws SQLException {
        try (PreparedStatement check = c.prepareStatement("SELECT id FROM groups WHERE name=?")) {
            check.setString(1, name);
            ResultSet rs = check.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO groups(name,description,teacher_id) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setInt(3, teacherId);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : 0;
        }
    }

    private static void insertGroupStudentIfNotExists(Connection c, int groupId, int studentId) throws SQLException {
        if (groupId <= 0 || studentId <= 0) return;
        try (PreparedStatement ps = c.prepareStatement("INSERT OR IGNORE INTO group_students(group_id,student_id) VALUES(?,?)")) {
            ps.setInt(1, groupId);
            ps.setInt(2, studentId);
            ps.executeUpdate();
        }
    }

    private static void insertUserIfNotExists(Connection c, String username, String password, String fullName, Role role) throws SQLException {
        try (PreparedStatement check = c.prepareStatement("SELECT id FROM users WHERE username=?")) {
            check.setString(1, username);
            ResultSet rs = check.executeQuery();
            if (rs.next()) return;
        }
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO users(username,password_hash,full_name,role) VALUES(?,?,?,?)")) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            ps.setString(3, fullName);
            ps.setString(4, role.name());
            ps.executeUpdate();
        }
    }
}
