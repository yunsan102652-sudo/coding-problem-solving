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
