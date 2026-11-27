package com.recallx.dao;

import com.recallx.model.AppInfo;
import com.recallx.model.Report;
import com.recallx.util.DatabaseConnection;

import java.sql.*;
import java.util.*;

public class AdminDAO {

    public Map<String, Object> getActivitySummary() throws SQLException {
        Map<String, Object> stats = new HashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement()) {
            stats.put("registeredStudents", getScalarInt(st, "SELECT COUNT(*) FROM student"));
            stats.put("activeStudents", getScalarInt(st, "SELECT COUNT(*) FROM users u JOIN student s ON u.user_id = s.user_id WHERE u.account_status = 'Active'"));
            stats.put("questionsCreated", getScalarInt(st, "SELECT COUNT(*) FROM question"));
            stats.put("quizzesTaken", getScalarInt(st, "SELECT COUNT(*) FROM quiz"));
            stats.put("avgScore", getScalarInt(st, "SELECT COALESCE(ROUND(AVG(percentage)), 0) FROM quiz_result"));
            stats.put("newRegistrations", getScalarInt(st, "SELECT COUNT(*) FROM users u JOIN student s ON u.user_id = s.user_id WHERE u.date_registered >= NOW() - INTERVAL '30 days'"));
            stats.put("pendingReports", getScalarInt(st, "SELECT COUNT(*) FROM report WHERE status = 'Pending'"));
        }
        return stats;
    }

    private int getScalarInt(Statement st, String sql) throws SQLException {
        try (ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<Report> getReports(String statusFilter) throws SQLException {
        List<Report> list = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name AS student_name FROM report r " +
                     "JOIN users u ON r.student_id = u.user_id " +
                     "WHERE (? = 'All' OR r.status = ?) ORDER BY r.date_reported DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusFilter);
            ps.setString(2, statusFilter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Report r = new Report();
                    r.setReportId(rs.getInt("report_id"));
                    int qId = rs.getInt("question_id");
                    r.setQuestionId(rs.wasNull() ? null : qId);
                    r.setStudentId(rs.getInt("student_id"));
                    r.setStudentName(rs.getString("student_name"));
                    r.setReason(rs.getString("reason"));
                    r.setQuestionSnapshot(rs.getString("question_snapshot"));
                    r.setStatus(rs.getString("status"));
                    Timestamp ts = rs.getTimestamp("date_reported");
                    if (ts != null) r.setDateReported(ts.toLocalDateTime());
                    list.add(r);
                }
            }
        }
        return list;
    }

    public void reviewReport(int reportId, int adminId, String newStatus, boolean deleteQuestion, Integer questionId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE report SET status = ?, reviewed_by = ?, date_reviewed = NOW() WHERE report_id = ?")) {
                    ps.setString(1, newStatus);
                    ps.setInt(2, adminId);
                    ps.setInt(3, reportId);
                    ps.executeUpdate();
                }
                if (deleteQuestion && questionId != null) {
                    try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM question WHERE question_id = ?")) {
                        psDel.setInt(1, questionId);
                        psDel.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<AppInfo> getAllAppInfo() throws SQLException {
        List<AppInfo> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM app_info ORDER BY info_id")) {
            while (rs.next()) {
                AppInfo info = new AppInfo();
                info.setInfoId(rs.getInt("info_id"));
                info.setInfoType(rs.getString("info_type"));
                info.setTitle(rs.getString("title"));
                info.setContent(rs.getString("content"));
                Timestamp ts = rs.getTimestamp("last_updated");
                if (ts != null) info.setLastUpdated(ts.toLocalDateTime());
                list.add(info);
            }
        }
        return list;
    }

    public void updateAppInfo(int infoId, int adminId, String title, String content) throws SQLException {
        String sql = "UPDATE app_info SET admin_id = ?, title = ?, content = ?, last_updated = NOW() WHERE info_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            ps.setString(2, title.trim());
            ps.setString(3, content.trim());
            ps.setInt(4, infoId);
            ps.executeUpdate();
        }
    }
}
