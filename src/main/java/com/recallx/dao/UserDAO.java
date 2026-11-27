package com.recallx.dao;

import com.recallx.model.Admin;
import com.recallx.model.Student;
import com.recallx.model.User;
import com.recallx.util.DatabaseConnection;
import com.recallx.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User authenticate(String email, String plainPassword) throws SQLException {
        String sql = "SELECT u.*, s.course, a.admin_role " +
                     "FROM users u " +
                     "LEFT JOIN student s ON u.user_id = s.user_id " +
                     "LEFT JOIN admin a ON u.user_id = a.user_id " +
                     "WHERE LOWER(u.email) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    if (!PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        return null;
                    }
                    String status = rs.getString("account_status");
                    if (!"Active".equalsIgnoreCase(status)) {
                        throw new IllegalStateException("Your account has been deactivated by an administrator.");
                    }
                    int userId = rs.getInt("user_id");
                    updateLastLogin(conn, userId);

                    if (rs.getString("admin_role") != null) {
                        return new Admin(userId, rs.getString("full_name"), rs.getString("email"),
                                storedHash, status, rs.getString("admin_role"));
                    } else {
                        return new Student(userId, rs.getString("full_name"), rs.getString("email"),
                                storedHash, status, rs.getString("course"));
                    }
                }
            }
        }
        return null;
    }

    private void updateLastLogin(Connection conn, int userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET last_login = NOW() WHERE user_id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    public boolean registerStudent(String fullName, String email, String course, String plainPassword) throws SQLException {
        String insertUser = "INSERT INTO users (full_name, email, password) VALUES (?, ?, ?) RETURNING user_id";
        String insertStudent = "INSERT INTO student (user_id, course) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUser = conn.prepareStatement(insertUser)) {
                psUser.setString(1, fullName.trim());
                psUser.setString(2, email.trim());
                psUser.setString(3, PasswordUtil.hashPassword(plainPassword));
                try (ResultSet rs = psUser.executeQuery()) {
                    if (rs.next()) {
                        int userId = rs.getInt(1);
                        try (PreparedStatement psStu = conn.prepareStatement(insertStudent)) {
                            psStu.setInt(1, userId);
                            psStu.setString(2, course.trim());
                            psStu.executeUpdate();
                        }
                    }
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void updateStudentProfile(Student student, String newPlainPassword) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (newPlainPassword != null && !newPlainPassword.isBlank()) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE users SET full_name = ?, email = ?, password = ? WHERE user_id = ?")) {
                        ps.setString(1, student.getFullName().trim());
                        ps.setString(2, student.getEmail().trim());
                        ps.setString(3, PasswordUtil.hashPassword(newPlainPassword));
                        ps.setInt(4, student.getUserId());
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE users SET full_name = ?, email = ? WHERE user_id = ?")) {
                        ps.setString(1, student.getFullName().trim());
                        ps.setString(2, student.getEmail().trim());
                        ps.setInt(3, student.getUserId());
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps2 = conn.prepareStatement("UPDATE student SET course = ? WHERE user_id = ?")) {
                    ps2.setString(1, student.getCourse().trim());
                    ps2.setInt(2, student.getUserId());
                    ps2.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Student> getAllStudents(String search) throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT u.user_id, u.full_name, u.email, u.account_status, u.date_registered, s.course " +
                     "FROM users u JOIN student s ON u.user_id = s.user_id " +
                     "WHERE LOWER(u.full_name) LIKE LOWER(?) OR LOWER(u.email) LIKE LOWER(?) " +
                     "ORDER BY u.date_registered DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String q = "%" + (search == null ? "" : search.trim()) + "%";
            ps.setString(1, q);
            ps.setString(2, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Student st = new Student();
                    st.setUserId(rs.getInt("user_id"));
                    st.setFullName(rs.getString("full_name"));
                    st.setEmail(rs.getString("email"));
                    st.setAccountStatus(rs.getString("account_status"));
                    st.setCourse(rs.getString("course"));
                    Timestamp ts = rs.getTimestamp("date_registered");
                    if (ts != null) st.setDateRegistered(ts.toLocalDateTime());
                    list.add(st);
                }
            }
        }
        return list;
    }

    public void updateAccountStatus(int userId, String status) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE users SET account_status = ? WHERE user_id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void deleteStudentAccount(int userId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }
}
