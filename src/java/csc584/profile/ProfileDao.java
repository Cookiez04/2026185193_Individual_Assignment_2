package csc584.profile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import org.apache.derby.jdbc.ClientDriver;
import org.apache.derby.jdbc.EmbeddedDriver;

final class ProfileDao {
    private static final String COLUMNS = "student_id, full_name, age, programme, hobby, interest";
    private final Driver driver;
    private final String url;
    private final boolean embedded;

    ProfileDao() throws IOException, SQLException {
        String networkUrl = System.getProperty("student.profiles.jdbcUrl");
        embedded = networkUrl == null || networkUrl.trim().isEmpty();
        if (embedded) {
            Path directory = Paths.get(System.getProperty("user.home"), ".csc584");
            Files.createDirectories(directory);
            url = "jdbc:derby:" + directory.resolve("student_profiles");
            driver = new EmbeddedDriver();
        } else {
            url = networkUrl;
            driver = new ClientDriver();
        }
        try (Connection connection = driver.connect(url + ";create=true", new Properties());
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE profiles ("
                    + "student_id VARCHAR(20) PRIMARY KEY, full_name VARCHAR(100) NOT NULL, "
                    + "age SMALLINT NOT NULL CHECK (age BETWEEN 1 AND 120), "
                    + "programme VARCHAR(100) NOT NULL, hobby VARCHAR(100) NOT NULL, "
                    + "interest VARCHAR(100) NOT NULL)");
        } catch (SQLException e) {
            if (!"X0Y32".equals(e.getSQLState())) {
                throw e;
            }
        }
    }

    void insert(ProfileBean profile) throws SQLException {
        String sql = "INSERT INTO profiles (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindProfile(statement, profile);
            statement.executeUpdate();
        }
    }

    boolean update(String studentId, ProfileBean profile) throws SQLException {
        String sql = "UPDATE profiles SET student_id = ?, full_name = ?, age = ?, "
                + "programme = ?, hobby = ?, interest = ? WHERE student_id = ?";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindProfile(statement, profile);
            statement.setString(7, studentId);
            return statement.executeUpdate() == 1;
        }
    }

    boolean delete(String studentId) throws SQLException {
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM profiles WHERE student_id = ?")) {
            statement.setString(1, studentId);
            return statement.executeUpdate() == 1;
        }
    }

    private void bindProfile(PreparedStatement statement, ProfileBean profile) throws SQLException {
        statement.setString(1, profile.getStudentId());
        statement.setString(2, profile.getFullName());
        statement.setInt(3, profile.getAge());
        statement.setString(4, profile.getProgramme());
        statement.setString(5, profile.getHobby());
        statement.setString(6, profile.getInterest());
    }

    ProfileBean find(String studentId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM profiles WHERE student_id = ?";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? readProfile(rows) : null;
            }
        }
    }

    List<ProfileBean> list(String search, String programme, String hobby) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM profiles"
                + " WHERE (LOCATE(?, LOWER(full_name)) > 0 OR LOCATE(?, LOWER(student_id)) > 0)"
                + " AND LOCATE(?, LOWER(programme)) > 0 AND LOCATE(?, LOWER(hobby)) > 0"
                + " ORDER BY LOWER(full_name), student_id";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            String term = search.toLowerCase(Locale.ROOT);
            statement.setString(1, term);
            statement.setString(2, term);
            statement.setString(3, programme.toLowerCase(Locale.ROOT));
            statement.setString(4, hobby.toLowerCase(Locale.ROOT));
            try (ResultSet rows = statement.executeQuery()) {
                List<ProfileBean> profiles = new ArrayList<>();
                while (rows.next()) {
                    profiles.add(readProfile(rows));
                }
                return profiles;
            }
        }
    }

    void shutdown() throws SQLException {
        if (!embedded) {
            return;
        }
        try (Connection connection = driver.connect(url + ";shutdown=true", new Properties())) {
            // Derby reports a successful database shutdown with SQLState 08006.
        } catch (SQLException e) {
            if (!"08006".equals(e.getSQLState())) {
                throw e;
            }
        }
    }

    private Connection connect() throws SQLException {
        return driver.connect(url, new Properties());
    }

    private ProfileBean readProfile(ResultSet row) throws SQLException {
        ProfileBean profile = new ProfileBean();
        profile.setStudentId(row.getString("student_id"));
        profile.setFullName(row.getString("full_name"));
        profile.setAge(row.getInt("age"));
        profile.setProgramme(row.getString("programme"));
        profile.setHobby(row.getString("hobby"));
        profile.setInterest(row.getString("interest"));
        return profile;
    }
}
