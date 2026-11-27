package com.recallx.dao;

import com.recallx.model.*;
import com.recallx.util.DatabaseConnection;

import java.sql.*;
import java.util.*;

public class StudyDAO {

    public List<Subject> getSubjectsByStudent(int studentId) throws SQLException {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT * FROM subject WHERE student_id = ? ORDER BY subject_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Subject(rs.getInt("subject_id"), studentId,
                            rs.getString("name"), rs.getString("description")));
                }
            }
        }
        return list;
    }

    public void addSubject(int studentId, String name, String desc) throws SQLException {
        String sql = "INSERT INTO subject (student_id, name, description) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, name.trim());
            ps.setString(3, desc != null ? desc.trim() : null);
            ps.executeUpdate();
        }
    }

    public void updateSubject(int subjectId, String name, String desc) throws SQLException {
        String sql = "UPDATE subject SET name = ?, description = ? WHERE subject_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, desc != null ? desc.trim() : null);
            ps.setInt(3, subjectId);
            ps.executeUpdate();
        }
    }

    public void deleteSubject(int subjectId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM subject WHERE subject_id = ?")) {
            ps.setInt(1, subjectId);
            ps.executeUpdate();
        }
    }

    public List<Topic> getTopicsBySubject(int subjectId) throws SQLException {
        List<Topic> list = new ArrayList<>();
        String sql = "SELECT t.*, COUNT(q.question_id) AS q_count " +
                     "FROM topic t LEFT JOIN question q ON t.topic_id = q.topic_id " +
                     "WHERE t.subject_id = ? GROUP BY t.topic_id ORDER BY t.topic_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Topic t = new Topic(rs.getInt("topic_id"), subjectId, rs.getString("title"));
                    t.setQuestionCount(rs.getInt("q_count"));
                    list.add(t);
                }
            }
        }
        return list;
    }

    public void addTopic(int subjectId, String title) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO topic (subject_id, title) VALUES (?, ?)")) {
            ps.setInt(1, subjectId);
            ps.setString(2, title.trim());
            ps.executeUpdate();
        }
    }

    public void updateTopic(int topicId, String title) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE topic SET title = ? WHERE topic_id = ?")) {
            ps.setString(1, title.trim());
            ps.setInt(2, topicId);
            ps.executeUpdate();
        }
    }

    public void deleteTopic(int topicId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM topic WHERE topic_id = ?")) {
            ps.setInt(1, topicId);
            ps.executeUpdate();
        }
    }

    public List<Question> getQuestions(int studentId, Integer subjectId, Integer topicId, String difficulty, String recallStatus, String keyword) throws SQLException {
        List<Question> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT q.*, t.title AS topic_title, s.name AS subject_name " +
            "FROM question q JOIN topic t ON q.topic_id = t.topic_id " +
            "JOIN subject s ON t.subject_id = s.subject_id WHERE s.student_id = ?"
        );
        List<Object> params = new ArrayList<>();
        params.add(studentId);

        if (subjectId != null && subjectId > 0) {
            sql.append(" AND s.subject_id = ?");
            params.add(subjectId);
        }
        if (topicId != null && topicId > 0) {
            sql.append(" AND t.topic_id = ?");
            params.add(topicId);
        }
        if (difficulty != null && !difficulty.equals("All")) {
            sql.append(" AND q.difficulty = ?");
            params.add(difficulty);
        }
        if (recallStatus != null && !recallStatus.equals("All")) {
            if (recallStatus.equals("Unpracticed")) {
                sql.append(" AND q.recall_status IS NULL");
            } else {
                sql.append(" AND q.recall_status = ?");
                params.add(recallStatus);
            }
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(q.question_text) LIKE LOWER(?) OR LOWER(q.answer) LIKE LOWER(?))");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
        }
        sql.append(" ORDER BY q.question_id DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Question q = new Question(
                            rs.getInt("question_id"),
                            rs.getInt("topic_id"),
                            rs.getString("question_text"),
                            rs.getString("answer"),
                            rs.getString("difficulty"),
                            rs.getString("recall_status")
                    );
                    q.setTopicTitle(rs.getString("topic_title"));
                    q.setSubjectName(rs.getString("subject_name"));
                    list.add(q);
                }
            }
        }
        return list;
    }

    public void addQuestion(int topicId, String qText, String ans, String difficulty) throws SQLException {
        String sql = "INSERT INTO question (topic_id, question_text, answer, difficulty) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, topicId);
            ps.setString(2, qText.trim());
            ps.setString(3, ans.trim());
            ps.setString(4, difficulty);
            ps.executeUpdate();
        }
    }

    public void updateQuestion(int questionId, int topicId, String qText, String ans, String difficulty) throws SQLException {
        String sql = "UPDATE question SET topic_id = ?, question_text = ?, answer = ?, difficulty = ? WHERE question_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, topicId);
            ps.setString(2, qText.trim());
            ps.setString(3, ans.trim());
            ps.setString(4, difficulty);
            ps.setInt(5, questionId);
            ps.executeUpdate();
        }
    }

    public void deleteQuestion(int questionId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM question WHERE question_id = ?")) {
            ps.setInt(1, questionId);
            ps.executeUpdate();
        }
    }

    public void saveRecallSession(RecallSession session, Map<Integer, String> results) throws SQLException {
        String insertSession = "INSERT INTO recall_session (student_id, remembered_count, review_count) VALUES (?, ?, ?) RETURNING session_id";
        String insertItem = "INSERT INTO recall_session_question (session_id, question_id, result) VALUES (?, ?, ?)";
        String updateQ = "UPDATE question SET recall_status = ? WHERE question_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insertSession)) {
                ps.setInt(1, session.getStudentId());
                ps.setInt(2, session.getRememberedCount());
                ps.setInt(3, session.getReviewCount());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int sessionId = rs.getInt(1);
                        try (PreparedStatement psItem = conn.prepareStatement(insertItem);
                             PreparedStatement psUpd = conn.prepareStatement(updateQ)) {
                            for (Map.Entry<Integer, String> entry : results.entrySet()) {
                                psItem.setInt(1, sessionId);
                                psItem.setInt(2, entry.getKey());
                                psItem.setString(3, entry.getValue());
                                psItem.addBatch();

                                psUpd.setString(1, entry.getValue());
                                psUpd.setInt(2, entry.getKey());
                                psUpd.addBatch();
                            }
                            psItem.executeBatch();
                            psUpd.executeBatch();
                        }
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public QuizResult saveQuizAndResult(int studentId, int subjectId, List<QuizAnswer> answers) throws SQLException {
        int score = (int) answers.stream().filter(QuizAnswer::isCorrect).count();
        int total = answers.size();
        int pct = total > 0 ? (int) Math.round(((double) score / total) * 100.0) : 0;

        String insertQuiz = "INSERT INTO quiz (student_id, subject_id) VALUES (?, ?) RETURNING quiz_id";
        String insertAns = "INSERT INTO quiz_answer (quiz_id, question_id, submitted_answer, is_correct) VALUES (?, ?, ?, ?)";
        String insertRes = "INSERT INTO quiz_result (quiz_id, score, total_items, percentage) VALUES (?, ?, ?, ?) RETURNING result_id";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psQ = conn.prepareStatement(insertQuiz)) {
                psQ.setInt(1, studentId);
                psQ.setInt(2, subjectId);
                try (ResultSet rs = psQ.executeQuery()) {
                    if (rs.next()) {
                        int quizId = rs.getInt(1);
                        try (PreparedStatement psA = conn.prepareStatement(insertAns)) {
                            for (QuizAnswer qa : answers) {
                                psA.setInt(1, quizId);
                                psA.setInt(2, qa.getQuestion().getQuestionId());
                                psA.setString(3, qa.getSubmittedAnswer());
                                psA.setBoolean(4, qa.isCorrect());
                                psA.addBatch();
                            }
                            psA.executeBatch();
                        }
                        try (PreparedStatement psR = conn.prepareStatement(insertRes)) {
                            psR.setInt(1, quizId);
                            psR.setInt(2, score);
                            psR.setInt(3, total);
                            psR.setInt(4, pct);
                            try (ResultSet rsR = psR.executeQuery()) {
                                QuizResult result = new QuizResult(quizId, score, total);
                                if (rsR.next()) result.setResultId(rsR.getInt(1));
                                conn.commit();
                                return result;
                            }
                        }
                    }
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
        return null;
    }

    public List<QuizResult> getQuizResultsByStudent(int studentId) throws SQLException {
        List<QuizResult> list = new ArrayList<>();
        String sql = "SELECT qr.*, s.name AS subject_name FROM quiz_result qr " +
                     "JOIN quiz q ON qr.quiz_id = q.quiz_id " +
                     "JOIN subject s ON q.subject_id = s.subject_id " +
                     "WHERE q.student_id = ? ORDER BY qr.date_saved DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    QuizResult r = new QuizResult();
                    r.setResultId(rs.getInt("result_id"));
                    r.setQuizId(rs.getInt("quiz_id"));
                    r.setSubjectName(rs.getString("subject_name"));
                    r.setScore(rs.getInt("score"));
                    r.setTotalItems(rs.getInt("total_items"));
                    r.setPercentage(rs.getInt("percentage"));
                    Timestamp ts = rs.getTimestamp("date_saved");
                    if (ts != null) r.setDateSaved(ts.toLocalDateTime());
                    list.add(r);
                }
            }
        }
        return list;
    }

    public List<QuizAnswer> getQuizAnswers(int quizId) throws SQLException {
        List<QuizAnswer> list = new ArrayList<>();
        String sql = "SELECT qa.*, COALESCE(q.question_text, '[Deleted Question]') AS q_text, COALESCE(q.answer, '') AS correct_ans " +
                     "FROM quiz_answer qa LEFT JOIN question q ON qa.question_id = q.question_id " +
                     "WHERE qa.quiz_id = ? ORDER BY qa.answer_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quizId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Question q = new Question();
                    q.setQuestionText(rs.getString("q_text"));
                    q.setAnswer(rs.getString("correct_ans"));
                    QuizAnswer qa = new QuizAnswer(q, rs.getString("submitted_answer"));
                    qa.setCorrect(rs.getBoolean("is_correct"));
                    list.add(qa);
                }
            }
        }
        return list;
    }

    public void submitReport(int studentId, int questionId, String reason, String questionSnapshot) throws SQLException {
        String sql = "INSERT INTO report (student_id, question_id, reason, question_snapshot) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, questionId);
            ps.setString(3, reason.trim());
            ps.setString(4, questionSnapshot);
            ps.executeUpdate();
        }
    }
}
