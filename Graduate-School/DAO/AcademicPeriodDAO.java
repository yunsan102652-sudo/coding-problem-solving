package dao;

import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 학사 일정(academic_calendar) 기반 기간 체크 DAO
 */
public class AcademicPeriodDAO {

    private static final String[] EVENT_LABELS = {
        "ENROLLMENT", "수강신청",
        "CORRECTION", "수강정정",
        "GRADE_INPUT", "성적입력",
        "GRADE_VIEW", "성적확인",
        "MIDTERM", "중간고사",
        "FINAL", "기말고사",
        "OBJECTION", "성적정정및 확인",
        "SUPPLEMENT", "보충기간",
        "SEMESTER_START", "개강",
        "SEMESTER_END", "종강",
        "VACATION", "방학",
        "GRADUATION", "졸업심사",
        "ETC", "기타"
    };
    /**
     * 해당 학기/유형의 기간 내인지 체크
     * - academic_calendar에 동일 event_type 행이 여러 개 있으면, 하나라도 기간 내면 true
     */
    public boolean isWithinPeriod(int year, int semester, String eventType, LocalDate date) {
        if (eventType == null || eventType.trim().isEmpty()) return false;
        if (date == null) date = LocalDate.now();

        String sql =
            "SELECT 1 " +
            "FROM academic_calendar " +
            "WHERE year=? AND semester=? AND event_type=? AND is_active=1 " +
            "  AND start_date <= ? AND end_date >= ? " +
            "LIMIT 1";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, semester);
            ps.setString(3, eventType.trim());
            ps.setDate(4, java.sql.Date.valueOf(date));
            ps.setDate(5, java.sql.Date.valueOf(date));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("[" + LocalDateTime.now() + "] ERROR: 기간 체크 실패 - " + eventType);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 오늘 기준 해당 학기에서 활성인 일정 목록 조회 (배너 표시용)
     * eventTypes에 해당하는 것만, 오늘이 start~end 안에 있는 행을 반환
     */
    public List<Map<String, String>> getActivePeriods(int year, int semester, LocalDate date, String... eventTypes) {
        if (date == null) date = LocalDate.now();
        List<Map<String, String>> list = new ArrayList<>();
        if (eventTypes == null || eventTypes.length == 0) return list;

        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < eventTypes.length; i++) {
            if (i > 0) placeholders.append(",");
            placeholders.append("?");
        }
        String sql =
            "SELECT event_type, title, " +
            "       DATE_FORMAT(start_date,'%Y-%m-%d') AS start_date, " +
            "       DATE_FORMAT(end_date,'%Y-%m-%d') AS end_date " +
            "FROM academic_calendar " +
            "WHERE year=? AND semester=? AND is_active=1 " +
            "  AND start_date <= ? AND end_date >= ? " +
            "  AND event_type IN (" + placeholders + ") " +
            "ORDER BY event_type";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, semester);
            ps.setDate(3, java.sql.Date.valueOf(date));
            ps.setDate(4, java.sql.Date.valueOf(date));
            for (int i = 0; i < eventTypes.length; i++) {
                ps.setString(5 + i, eventTypes[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    String eventType = rs.getString("event_type");
                    row.put("eventType", eventType);
                    row.put("label", getLabel(eventType));
                    row.put("title", rs.getString("title"));
                    row.put("startDate", rs.getString("start_date"));
                    row.put("endDate", rs.getString("end_date"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("[" + LocalDateTime.now() + "] ERROR: 활성 기간 목록 조회 실패");
            e.printStackTrace();
        }
        return list;
    }
    /**
     * 해당 날짜가 포함되는 학사일정 전부 (출석부 등에서 기간 뱃지 표시용)
     */
    public List<Map<String, String>> getEventsForDate(int year, int semester, LocalDate date) {
        if (date == null) date = LocalDate.now();
        List<Map<String, String>> list = new ArrayList<>();
        String sql =
            "SELECT event_type, title, " +
            "       DATE_FORMAT(start_date,'%Y-%m-%d') AS start_date, " +
            "       DATE_FORMAT(end_date,'%Y-%m-%d') AS end_date " +
            "FROM academic_calendar " +
            "WHERE year=? AND semester=? AND is_active=1 " +
            "  AND start_date <= ? AND end_date >= ? " +
            "ORDER BY start_date, event_type";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, semester);
            ps.setDate(3, java.sql.Date.valueOf(date));
            ps.setDate(4, java.sql.Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    String eventType = rs.getString("event_type");
                    row.put("eventType", eventType);
                    row.put("label", getLabel(eventType));
                    row.put("title", rs.getString("title"));
                    row.put("startDate", rs.getString("start_date"));
                    row.put("endDate", rs.getString("end_date"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("[" + LocalDateTime.now() + "] ERROR: 일자별 학사일정 조회 실패");
            e.printStackTrace();
        }
        return list;
    }

    private String getLabel(String eventType) {
        if (eventType == null) return eventType;
        for (int i = 0; i < EVENT_LABELS.length - 1; i += 2) {
            if (eventType.equals(EVENT_LABELS[i])) return EVENT_LABELS[i + 1];
        }
        return eventType;
    }
}
