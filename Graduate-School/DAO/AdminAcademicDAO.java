package dao;

import model.Account;
import util.DBUtil;
import util.RrnPasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 관리자 학적/계정 관리 DAO.
 *
 * ERD 기준
 * --------------------------------------------------
 * account
 *   account_id      : 내부 PK
 *   login_id        : 로그인 ID (학생=학번, 교수=교번)
 *   password_hash
 *   role
 *   name
 *   email
 *   phone
 *   is_deleted
 *
 * student_profile
 *   account_id      : account.account_id FK
 *   student_number  : 학번
 *   grad_school_id
 *   dept_id
 *   major_id
 *   program_type
 *   status
 *
 * professor
 *   professor_id    : 교수 내부 PK
 *   account_id      : account.account_id FK
 *   dept_id
 *
 * 계정 생성과 학생/교수 생성을 하나의 Transaction으로 처리한다.
 */
public class AdminAcademicDAO {

    private final AccountDAO accountDAO = new AccountDAO();

    // =========================================================
    // 대학원 / 학사단위 / 전공 기본 조회
    // =========================================================

    /**
     * 학사단위(dept_id)에 연결된 대학원 ID 조회.
     */
    public int getGradSchoolIdByDeptId(int deptId) {

        if (deptId <= 0) {
            return 0;
        }

        String sql =
                "SELECT grad_school_id " +
                "FROM department " +
                "WHERE dept_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, deptId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("grad_school_id");
                }
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] getGradSchoolIdByDeptId error: "
                    + e.getMessage());
        }

        return 0;
    }


    /**
     * 대학원명으로 grad_school_id 조회.
     */
    public Integer getGradSchoolIdByName(String gradSchoolName) {

        if (!hasText(gradSchoolName)) {
            return null;
        }

        String sql =
                "SELECT grad_school_id " +
                "FROM grad_school " +
                "WHERE name = ? " +
                "AND is_active = 1";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(
                    1,
                    gradSchoolName.trim());

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? rs.getInt("grad_school_id")
                        : null;
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] getGradSchoolIdByName error: "
                    + e.getMessage());

            return null;
        }
    }

    /**
     * 학사단위명으로 dept_id 조회.
     */
    public Integer getDeptIdByDeptName(String deptName) {

        if (!hasText(deptName)) {
            return null;
        }

        String sql =
                "SELECT dept_id " +
                "FROM department " +
                "WHERE dept_name = ? " +
                "AND is_active = 1";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(
                    1,
                    deptName.trim());

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? rs.getInt("dept_id")
                        : null;
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] getDeptIdByDeptName error: "
                    + e.getMessage());

            return null;
        }
    }


    /**
     * 대학원 + 학사단위명으로 dept_id 조회.
     *
     * 같은 이름의 학사단위가 여러 대학원에 존재할 가능성을 고려한다.
     */
    public Integer getDeptId(
            Integer gradSchoolId,
            String deptName) {

        if (!hasText(deptName)) {
            return null;
        }

        StringBuilder sql =
                new StringBuilder();

        sql.append(
                "SELECT dept_id " +
                "FROM department " +
                "WHERE dept_name = ? " +
                "AND is_active = 1 ");

        if (gradSchoolId != null
                && gradSchoolId > 0) {

            sql.append(
                    "AND grad_school_id = ? ");
        }

        sql.append(
                "ORDER BY dept_id " +
                "LIMIT 1");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(
                             sql.toString())) {

            int idx = 1;

            ps.setString(
                    idx++,
                    deptName.trim());

            if (gradSchoolId != null
                    && gradSchoolId > 0) {

                ps.setInt(
                        idx,
                        gradSchoolId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? rs.getInt("dept_id")
                        : null;
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] getDeptId error: "
                    + e.getMessage());

            return null;
        }
    }
    /**
     * 전공명으로 major_id 조회.
     */
    public Integer getMajorIdByName(String majorName) {

        if (!hasText(majorName)) {
            return null;
        }

        String sql =
                "SELECT major_id " +
                "FROM major " +
                "WHERE major_name = ? " +
                "AND is_active = 1";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(
                    1,
                    majorName.trim());

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? rs.getInt("major_id")
                        : null;
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] getMajorIdByName error: "
                    + e.getMessage());

            return null;
        }
    }


    // =========================================================
    // 학번 / 교번 생성
    // =========================================================

    /**
     * 다음 학번 생성.
     *
     * 현재 규칙:
     * 입학년도 4자리 + 일련번호 4자리
     *
     * 예:
     * 20250001
     *
     * 추후 학사단위코드를 학번에 포함하는 규칙이 확정되면
     * 이 메서드만 수정하면 된다.
     */
    public String generateNextStudentNumber(int year) {

        String prefix =
                String.valueOf(year);

        String sql =
                "SELECT MAX(" +
                "CAST(SUBSTRING(student_number, 5) AS UNSIGNED)" +
                ") AS seq " +
                "FROM student_profile " +
                "WHERE student_number LIKE ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(
                    1,
                    prefix + "%");

            try (ResultSet rs = ps.executeQuery()) {

                int next = 1;

                if (rs.next()) {

                    int seq =
                            rs.getInt("seq");

                    if (!rs.wasNull()) {
                        next = seq + 1;
                    }
                }

                return prefix
                        + String.format(
                                "%04d",
                                next);
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] generateNextStudentNumber error: "
                    + e.getMessage());

            return prefix + "0001";
        }
    }


    /**
     * 다음 교수 교번 생성.
     *
     * account_id(PK)가 아니라 login_id를 기준으로 검색한다.
     *
     * 예:
     * P2026001
     */
    public String generateNextProfessorNumber() {

        int year =
                LocalDateTime.now().getYear();

        String prefix =
                "P" + year;

        String sql =
                "SELECT MAX(" +
                "CAST(SUBSTRING(login_id, 7) AS UNSIGNED)" +
                ") AS seq " +
                "FROM account " +
                "WHERE role = 'PROFESSOR' " +
                "AND login_id LIKE ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(
                    1,
                    prefix + "%");

            try (ResultSet rs = ps.executeQuery()) {

                int next = 1;

                if (rs.next()) {

                    int seq =
                            rs.getInt("seq");

                    if (!rs.wasNull()) {
                        next = seq + 1;
                    }
                }

                return prefix
                        + String.format(
                                "%03d",
                                next);
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] generateNextProfessorNumber error: "
                    + e.getMessage());

            return prefix + "001";
        }
    }
    // =========================================================
    // 학생 등록
    // =========================================================

    /**
     * 학생 직접 등록.
     * 학번 자동 생성.
     */
    public String saveStudent(
            int year,
            String name,
            String password,
            int deptId,
            Integer majorId,
            String programType,
            String rrn) {

        return saveStudentWithNumberFull(
                null,
                year,
                name,
                password,
                deptId,
                majorId,
                null,
                programType,
                rrn,
                null,
                null,
                null);
    }


    /**
     * 학생 등록.
     * 원하는 학번을 지정할 수 있다.
     */
    public String saveStudentWithNumber(
            String desiredStudentNumber,
            int year,
            String name,
            String password,
            int deptId,
            Integer majorId,
            String programType,
            String rrn) {

        return saveStudentWithNumberFull(
                desiredStudentNumber,
                year,
                name,
                password,
                deptId,
                majorId,
                null,
                programType,
                rrn,
                null,
                null,
                null);
    }


    /**
     * 학생 등록 전체 버전.
     *
     * account 생성
     *        ↓
     * generated account_id 확보
     *        ↓
     * student_profile 생성
     *
     * 하나라도 실패하면 rollback.
     */
    public String saveStudentWithNumberFull(
            String desiredStudentNumber,
            int year,
            String name,
            String password,
            int deptId,
            Integer majorId,
            Integer gradSchoolId,
            String programType,
            String rrn,
            String gender,
            String phone,
            String email) {

        if (!hasText(name)) {
            return null;
        }

        if (deptId <= 0) {
            return null;
        }

        String studentNumber;

        if (hasText(desiredStudentNumber)) {

            studentNumber =
                    desiredStudentNumber.trim();

            if (accountDAO.findById(
                    studentNumber) != null) {

                return null;
            }

        } else {

            studentNumber =
                    generateNextStudentNumber(
                            year);
        }

        if (accountDAO.findById(
                studentNumber) != null) {

            return null;
        }

        String finalPassword =
                password == null
                        ? ""
                        : password.trim();

        if (finalPassword.isEmpty()) {

            String fromRrn =
                    RrnPasswordUtil
                            .initialPasswordFromRrn(
                                    rrn);

            if (fromRrn == null) {
                return null;
            }

            finalPassword = fromRrn;
        }

        int gsId =
                gradSchoolId != null
                && gradSchoolId > 0
                        ? gradSchoolId
                        : getGradSchoolIdByDeptId(
                                deptId);

        if (gsId <= 0) {
            return null;
        }

        String pt =
                hasText(programType)
                        ? programType.trim()
                        : "석사";

        Connection conn = null;

        try {

            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. account 생성
            Long accountId =
                    insertAccountReturnId(
                            conn,
                            studentNumber,
                            finalPassword,
                            "STUDENT",
                            name.trim(),
                            email,
                            phone);

            if (accountId == null) {

                conn.rollback();
                return null;
            }

            // 2. student_profile 생성
            String sql =
                    "INSERT INTO student_profile (" +
                    "account_id, " +
                    "student_number, " +
                    "grad_school_id, " +
                    "dept_id, " +
                    "major_id, " +
                    "program_type, " +
                    "status" +
                    ") VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')";

            try (PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setLong(
                        1,
                        accountId);

                ps.setString(
                        2,
                        studentNumber);

                ps.setInt(
                        3,
                        gsId);

                ps.setInt(
                        4,
                        deptId);

                if (majorId == null) {
                    ps.setNull(
                            5,
                            java.sql.Types.INTEGER);
                } else {
                    ps.setInt(
                            5,
                            majorId);
                }

                ps.setString(
                        6,
                        pt);

                if (ps.executeUpdate() <= 0) {

                    conn.rollback();
                    return null;
                }
            }

            /*
             * rrn/gender가 최종 ERD에 존재하면 별도 UPDATE.
             *
             * 현재 프로젝트에서 해당 컬럼을 사용하는 기존 코드가 있으므로
             * 컬럼이 존재하는 DB에서는 저장하고,
             * 없는 경우 학생/계정 생성 자체는 실패시키지 않는다.
             */
            updateStudentOptionalFields(
                    conn,
                    accountId,
                    rrn,
                    gender);

            conn.commit();

            return studentNumber;

        } catch (SQLException e) {

            rollbackQuietly(conn);

            System.err.println(
                    "[AdminAcademicDAO] saveStudentWithNumberFull error: "
                    + e.getMessage());

            return null;

        } finally {

            closeTransactionConnection(conn);
        }
    }


    /**
     * 학생 기존 정보 수정.
     *
     * student_number로 학생을 찾은 뒤
     * account와 student_profile을 함께 변경한다.
     */
    public boolean updateStudentFull(
            String studentNumber,
            String name,
            int deptId,
            Integer gradSchoolId,
            Integer majorId,
            String programType,
            String rrn,
            String gender,
            String phone,
            String email) {

        if (!hasText(studentNumber)
                || deptId <= 0) {

            return false;
        }

        int gsId =
                gradSchoolId != null
                && gradSchoolId > 0
                        ? gradSchoolId
                        : getGradSchoolIdByDeptId(
                                deptId);

        if (gsId <= 0) {
            return false;
        }

        String pt =
                hasText(programType)
                        ? programType.trim()
                        : "석사";

        Connection conn = null;

        try {

            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            Long accountId =
                    findStudentAccountId(
                            conn,
                            studentNumber.trim());

            if (accountId == null) {

                conn.rollback();
                return false;
            }

            String updateAccount =
                    "UPDATE account SET " +
                    "name = ?, " +
                    "phone = ?, " +
                    "email = ? " +
                    "WHERE account_id = ?";

            try (PreparedStatement ps =
                         conn.prepareStatement(
                                 updateAccount)) {

                ps.setString(
                        1,
                        name == null
                                ? ""
                                : name.trim());

                setNullableString(
                        ps,
                        2,
                        phone);

                setNullableString(
                        ps,
                        3,
                        email);

                ps.setLong(
                        4,
                        accountId);

                ps.executeUpdate();
            }

            String updateStudent =
                    "UPDATE student_profile SET " +
                    "dept_id = ?, " +
                    "grad_school_id = ?, " +
                    "major_id = ?, " +
                    "program_type = ? " +
                    "WHERE account_id = ?";

            try (PreparedStatement ps =
                         conn.prepareStatement(
                                 updateStudent)) {

                ps.setInt(
                        1,
                        deptId);

                ps.setInt(
                        2,
                        gsId);

                if (majorId == null) {
                    ps.setNull(
                            3,
                            java.sql.Types.INTEGER);
                } else {
                    ps.setInt(
                            3,
                            majorId);
                }

                ps.setString(
                        4,
                        pt);

                ps.setLong(
                        5,
                        accountId);

                if (ps.executeUpdate() <= 0) {

                    conn.rollback();
                    return false;
                }
            }

            updateStudentOptionalFields(
                    conn,
                    accountId,
                    rrn,
                    gender);

            conn.commit();

            return true;

        } catch (SQLException e) {

            rollbackQuietly(conn);

            System.err.println(
                    "[AdminAcademicDAO] updateStudentFull error: "
                    + e.getMessage());

            return false;

        } finally {

            closeTransactionConnection(conn);
        }
    }

    /**
     * 학번 존재 여부.
     */
    public boolean existsStudentByNumber(
            String studentNumber) {

        if (!hasText(studentNumber)) {
            return false;
        }

        String sql =
                "SELECT 1 " +
                "FROM student_profile " +
                "WHERE student_number = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(
                    1,
                    studentNumber.trim());

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] existsStudentByNumber error: "
                    + e.getMessage());

            return false;
        }
    }


    // =========================================================
    // 교수 등록
    // =========================================================

    /**
     * 교수 직접 등록.
     * 교번 자동 생성.
     */
    public String saveProfessor(
            String name,
            String password,
            int deptId) {

        return saveProfessorWithNumberFull(
                null,
                name,
                password,
                deptId,
                null,
                null);
    }


    /**
     * 교수 일괄등록용.
     *
     * 지정 교번 사용 가능.
     * email / phone 저장 가능.
     */
    public String saveProfessorWithNumberFull(
            String desiredProfessorNumber,
            String name,
            String password,
            int deptId,
            String phone,
            String email) {

        if (!hasText(name)
                || deptId <= 0) {

            return null;
        }

        String professorNumber;

        if (hasText(desiredProfessorNumber)) {

            professorNumber =
                    desiredProfessorNumber.trim();

        } else {

            professorNumber =
                    generateNextProfessorNumber();
        }

        if (accountDAO.findById(
                professorNumber) != null) {

            return null;
        }

        String finalPassword =
                password == null
                        ? ""
                        : password.trim();

        if (finalPassword.isEmpty()) {

            finalPassword =
                    professorNumber.length() >= 6
                            ? professorNumber.substring(
                                    professorNumber.length() - 6)
                            : professorNumber;
        }

        Connection conn = null;

        try {

            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. account 생성
            Long accountId =
                    insertAccountReturnId(
                            conn,
                            professorNumber,
                            finalPassword,
                            "PROFESSOR",
                            name.trim(),
                            email,
                            phone);

            if (accountId == null) {

                conn.rollback();
                return null;
            }

            // 2. professor 생성
            String sql =
                    "INSERT INTO professor (" +
                    "account_id, " +
                    "dept_id, " +
                    "is_advisor" +
                    ") VALUES (?, ?, 0)";

            try (PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setLong(
                        1,
                        accountId);

                ps.setInt(
                        2,
                        deptId);

                if (ps.executeUpdate() <= 0) {

                    conn.rollback();
                    return null;
                }
            }

            conn.commit();

            return professorNumber;

        } catch (SQLException e) {

            rollbackQuietly(conn);

            System.err.println(
                    "[AdminAcademicDAO] saveProfessorWithNumberFull error: "
                    + e.getMessage());

            return null;

        } finally {

            closeTransactionConnection(conn);
        }
    }

    // =========================================================
    // 학생 목록
    // =========================================================

    /**
     * 관리자용 학생 목록.
     */
    public List<Map<String, Object>> listStudents(
            String deptName,
            String keyword,
            String programType) {

        StringBuilder sql =
                new StringBuilder();

        sql.append(
                "SELECT " +
                "sp.account_id, " +
                "sp.student_number, " +
                "sp.program_type, " +
                "sp.status, " +
                "a.login_id, " +
                "a.name, " +
                "a.email, " +
                "a.phone, " +
                "a.is_deleted, " +
                "d.dept_name, " +
                "g.name AS grad_school_name " +
                "FROM student_profile sp " +
                "JOIN account a " +
                "ON sp.account_id = a.account_id " +
                "LEFT JOIN department d " +
                "ON sp.dept_id = d.dept_id " +
                "LEFT JOIN grad_school g " +
                "ON sp.grad_school_id = g.grad_school_id " +
                "WHERE 1 = 1 ");

        List<Object> params =
                new ArrayList<>();

        if (hasText(deptName)) {

            sql.append(
                    "AND d.dept_name LIKE ? ");

            params.add(
                    "%"
                    + deptName.trim()
                    + "%");
        }

        if (hasText(keyword)) {

            sql.append(
                    "AND (" +
                    "a.name LIKE ? " +
                    "OR sp.student_number LIKE ? " +
                    "OR a.login_id LIKE ?" +
                    ") ");

            String like =
                    "%"
                    + keyword.trim()
                    + "%";

            params.add(like);
            params.add(like);
            params.add(like);
        }

        if (hasText(programType)) {

            sql.append(
                    "AND sp.program_type = ? ");

            params.add(
                    programType.trim());
        }

        sql.append(
                "ORDER BY sp.student_number DESC");

        List<Map<String, Object>> list =
                new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(
                             sql.toString())) {

            bindParams(
                    ps,
                    params);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> m =
                            new LinkedHashMap<>();

                    // 실제 내부 PK
                    m.put(
                            "accountPk",
                            rs.getLong("account_id"));

                    // 호환용 accountId = 로그인 ID
                    m.put(
                            "accountId",
                            rs.getString("login_id"));

                    m.put(
                            "loginId",
                            rs.getString("login_id"));

                    m.put(
                            "studentNumber",
                            rs.getString("student_number"));

                    m.put(
                            "studentId",
                            rs.getString("student_number"));

                    m.put(
                            "name",
                            rs.getString("name"));

                    m.put(
                            "deptName",
                            rs.getString("dept_name"));

                    m.put(
                            "gradSchoolName",
                            rs.getString("grad_school_name"));

                    m.put(
                            "programType",
                            rs.getString("program_type"));

                    m.put(
                            "status",
                            rs.getString("status"));

                    m.put(
                            "email",
                            rs.getString("email"));

                    m.put(
                            "phone",
                            rs.getString("phone"));

                    m.put(
                            "accountActive",
                            rs.getInt("is_deleted") == 0);

                    list.add(m);
                }
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] listStudents error: "
                    + e.getMessage());
        }

        return list;
    }

    /**
     * 학생 학적 엑셀 다운로드용.
     */
    public List<Map<String, Object>>
    listStudentsForExcel() {

        String sql =
                "SELECT " +
                "sp.account_id, " +
                "sp.student_number, " +
                "sp.program_type, " +
                "sp.status, " +
                "a.login_id, " +
                "a.name, " +
                "a.phone, " +
                "a.email, " +
                "d.dept_name, " +
                "g.name AS grad_school_name, " +
                "m.major_name " +
                "FROM student_profile sp " +
                "JOIN account a " +
                "ON sp.account_id = a.account_id " +
                "LEFT JOIN department d " +
                "ON sp.dept_id = d.dept_id " +
                "LEFT JOIN grad_school g " +
                "ON sp.grad_school_id = g.grad_school_id " +
                "LEFT JOIN major m " +
                "ON sp.major_id = m.major_id " +
                "ORDER BY sp.student_number ASC";

        List<Map<String, Object>> list =
                new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> m =
                        new LinkedHashMap<>();

                m.put(
                        "studentNumber",
                        nvl(
                                rs.getString(
                                        "student_number")));

                m.put(
                        "gradSchoolName",
                        nvl(
                                rs.getString(
                                        "grad_school_name")));

                m.put(
                        "programType",
                        nvl(
                                rs.getString(
                                        "program_type")));

                m.put(
                        "deptName",
                        nvl(
                                rs.getString(
                                        "dept_name")));

                m.put(
                        "majorName",
                        nvl(
                                rs.getString(
                                        "major_name")));

                m.put(
                        "name",
                        nvl(
                                rs.getString(
                                        "name")));

                m.put(
                        "phone",
                        nvl(
                                rs.getString(
                                        "phone")));

                m.put(
                        "email",
                        nvl(
                                rs.getString(
                                        "email")));

                m.put(
                        "rrn",
                        "");

                m.put(
                        "gender",
                        "");

                list.add(m);
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] listStudentsForExcel error: "
                    + e.getMessage());
        }

        fillExcelRrnGender(
                list);

        return list;
    }


    // =========================================================
    // 교수 목록
    // =========================================================

    /**
     * 관리자용 교수 목록.
     */
    public List<Map<String, Object>>
    listProfessors(
            String deptName,
            String keyword) {

        StringBuilder sql =
                new StringBuilder();

        sql.append(
                "SELECT " +
                "p.professor_id, " +
                "p.account_id, " +
                "a.login_id, " +
                "a.name, " +
                "a.email, " +
                "a.phone, " +
                "a.is_deleted, " +
                "d.dept_name, " +
                "g.name AS grad_school_name, " +
                "(" +
                "SELECT COUNT(*) " +
                "FROM course c " +
                "WHERE c.professor_id = p.professor_id" +
                ") AS course_count " +
                "FROM professor p " +
                "JOIN account a " +
                "ON p.account_id = a.account_id " +
                "LEFT JOIN department d " +
                "ON p.dept_id = d.dept_id " +
                "LEFT JOIN grad_school g " +
                "ON d.grad_school_id = g.grad_school_id " +
                "WHERE 1 = 1 ");

        List<Object> params =
                new ArrayList<>();

        if (hasText(deptName)) {

            sql.append(
                    "AND d.dept_name LIKE ? ");

            params.add(
                    "%"
                    + deptName.trim()
                    + "%");
        }

        if (hasText(keyword)) {

            sql.append(
                    "AND (" +
                    "a.name LIKE ? " +
                    "OR a.login_id LIKE ?" +
                    ") ");

            String like =
                    "%"
                    + keyword.trim()
                    + "%";

            params.add(like);
            params.add(like);
        }

        sql.append(
                "ORDER BY a.login_id DESC");

        List<Map<String, Object>> list =
                new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(
                             sql.toString())) {

            bindParams(
                    ps,
                    params);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> m =
                            new LinkedHashMap<>();

                    m.put(
                            "professorId",
                            rs.getInt(
                                    "professor_id"));

                    m.put(
                            "accountPk",
                            rs.getLong(
                                    "account_id"));

                    // 기존 화면 호환
                    m.put(
                            "accountId",
                            rs.getString(
                                    "login_id"));

                    m.put(
                            "loginId",
                            rs.getString(
                                    "login_id"));

                    m.put(
                            "name",
                            rs.getString(
                                    "name"));

                    m.put(
                            "deptName",
                            rs.getString(
                                    "dept_name"));

                    m.put(
                            "gradSchoolName",
                            rs.getString(
                                    "grad_school_name"));

                    m.put(
                            "email",
                            rs.getString(
                                    "email"));

                    m.put(
                            "phone",
                            rs.getString(
                                    "phone"));

                    m.put(
                            "courseCount",
                            rs.getInt(
                                    "course_count"));

                    m.put(
                            "accountActive",
                            rs.getInt(
                                    "is_deleted") == 0);

                    list.add(m);
                }
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] listProfessors error: "
                    + e.getMessage());
        }

        return list;
    }

    // =========================================================
    // 대학원 / 학사단위 / 전공 목록 관리
    // =========================================================

    /**
     * 전체 활성 학사단위 목록.
     */
    public List<Map<String, Object>>
    listDepartments() {

        String sql =
                "SELECT " +
                "d.dept_id, " +
                "d.dept_name, " +
                "d.dept_code, " +
                "d.grad_school_id, " +
                "g.name AS grad_name " +
                "FROM department d " +
                "LEFT JOIN grad_school g " +
                "ON d.grad_school_id = g.grad_school_id " +
                "WHERE d.is_active = 1 " +
                "ORDER BY g.name, d.dept_name";

        List<Map<String, Object>> list =
                new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> m =
                        new LinkedHashMap<>();

                m.put(
                        "deptId",
                        rs.getInt(
                                "dept_id"));

                m.put(
                        "deptName",
                        rs.getString(
                                "dept_name"));

                m.put(
                        "deptCode",
                        rs.getString(
                                "dept_code"));

                m.put(
                        "gradName",
                        rs.getString(
                                "grad_name"));

                m.put(
                        "gradSchoolId",
                        rs.getInt(
                                "grad_school_id"));

                list.add(m);
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] listDepartments error: "
                    + e.getMessage());
        }

        return list;
    }


    /**
     * 대학원 목록.
     */
    public List<Map<String, Object>>
    listGradSchools() {

        return listGradSchools(
                false);
    }


    public List<Map<String, Object>>
    listGradSchools(
            boolean includeInactive) {

        String sql =
                includeInactive
                        ? "SELECT grad_school_id, name, is_active " +
                          "FROM grad_school " +
                          "ORDER BY name"
                        : "SELECT grad_school_id, name, is_active " +
                          "FROM grad_school " +
                          "WHERE is_active = 1 " +
                          "ORDER BY name";

        List<Map<String, Object>> list =
                new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> m =
                        new LinkedHashMap<>();

                m.put(
                        "gradSchoolId",
                        rs.getInt(
                                "grad_school_id"));

                m.put(
                        "name",
                        rs.getString(
                                "name"));

                m.put(
                        "isActive",
                        rs.getInt(
                                "is_active"));

                list.add(m);
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] listGradSchools error: "
                    + e.getMessage());
        }

        return list;
    }


    public Integer insertGradSchool(
            String name) {

        if (!hasText(name)) {
            return null;
        }

        String sql =
                "INSERT INTO grad_school " +
                "(name, is_active) " +
                "VALUES (?, 1)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(
                    1,
                    name.trim());

            if (ps.executeUpdate() <= 0) {
                return null;
            }

            try (ResultSet rs =
                         ps.getGeneratedKeys()) {

                return rs.next()
                        ? rs.getInt(1)
                        : null;
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] insertGradSchool error: "
                    + e.getMessage());

            return null;
        }
    }


    public boolean updateGradSchool(
            int gradSchoolId,
            String name,
            int isActive) {

        if (gradSchoolId <= 0
                || !hasText(name)) {

            return false;
        }

        String sql =
                "UPDATE grad_school SET " +
                "name = ?, " +
                "is_active = ? " +
                "WHERE grad_school_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setString(
                    1,
                    name.trim());

            ps.setInt(
                    2,
                    isActive == 1
                            ? 1
                            : 0);

            ps.setInt(
                    3,
                    gradSchoolId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] updateGradSchool error: "
                    + e.getMessage());

            return false;
        }
    }


    /**
     * 전공 목록.
     */
    public List<Map<String, Object>>
    listMajors(
            Integer deptId) {

        StringBuilder sql =
                new StringBuilder();

        sql.append(
                "SELECT " +
                "m.major_id, " +
                "m.major_name, " +
                "m.dept_id, " +
                "d.dept_name, " +
                "g.name AS grad_name " +
                "FROM major m " +
                "JOIN department d " +
                "ON m.dept_id = d.dept_id " +
                "LEFT JOIN grad_school g " +
                "ON d.grad_school_id = g.grad_school_id " +
                "WHERE m.is_active = 1 ");

        if (deptId != null
                && deptId > 0) {

            sql.append(
                    "AND m.dept_id = ? ");
        }

        sql.append(
                "ORDER BY " +
                "g.name, " +
                "d.dept_name, " +
                "m.major_name");

        List<Map<String, Object>> list =
                new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(
                             sql.toString())) {

            if (deptId != null
                    && deptId > 0) {

                ps.setInt(
                        1,
                        deptId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> m =
                            new LinkedHashMap<>();

                    m.put(
                            "majorId",
                            rs.getInt(
                                    "major_id"));

                    m.put(
                            "majorName",
                            rs.getString(
                                    "major_name"));

                    m.put(
                            "deptId",
                            rs.getInt(
                                    "dept_id"));

                    m.put(
                            "deptName",
                            rs.getString(
                                    "dept_name"));

                    m.put(
                            "gradName",
                            rs.getString(
                                    "grad_name"));

                    list.add(m);
                }
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] listMajors error: "
                    + e.getMessage());
        }

        return list;
    }


    /**
     * 학사단위 추가.
     */
    public Integer insertDepartment(
            int gradSchoolId,
            String deptName,
            String deptCode) {

        if (gradSchoolId <= 0
                || !hasText(deptName)) {

            return null;
        }

        String name =
                deptName.trim();

        String code;

        if (hasText(deptCode)) {

            code =
                    deptCode.trim();

        } else {

            String compact =
                    name.replaceAll(
                            "\\s+",
                            "");

            code =
                    compact.substring(
                            0,
                            Math.min(
                                    20,
                                    compact.length()));
        }

        String sql =
                "INSERT INTO department (" +
                "grad_school_id, " +
                "dept_name, " +
                "dept_code, " +
                "is_active" +
                ") VALUES (?, ?, ?, 1)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(
                    1,
                    gradSchoolId);

            ps.setString(
                    2,
                    name);

            ps.setString(
                    3,
                    code);

            if (ps.executeUpdate() <= 0) {
                return null;
            }

            try (ResultSet rs =
                         ps.getGeneratedKeys()) {

                return rs.next()
                        ? rs.getInt(1)
                        : null;
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] insertDepartment error: "
                    + e.getMessage());

            return null;
        }
    }


    /**
     * 전공 추가.
     */
    public Integer insertMajor(
            int deptId,
            String majorName) {

        if (deptId <= 0
                || !hasText(majorName)) {

            return null;
        }

        String sql =
                "INSERT INTO major (" +
                "dept_id, " +
                "major_name, " +
                "is_active" +
                ") VALUES (?, ?, 1)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(
                    1,
                    deptId);

            ps.setString(
                    2,
                    majorName.trim());

            if (ps.executeUpdate() <= 0) {
                return null;
            }

            try (ResultSet rs =
                         ps.getGeneratedKeys()) {

                return rs.next()
                        ? rs.getInt(1)
                        : null;
            }

        } catch (SQLException e) {

            System.err.println(
                    "[AdminAcademicDAO] insertMajor error: "
                    + e.getMessage());

            return null;
        }
    }

    // =========================================================
    // 내부 공통 메서드
    // =========================================================

    /**
     * account 생성 후 내부 PK(account_id)를 반환한다.
     *
     * 반드시 외부 Connection을 사용해서
     * student/professor INSERT와 같은 transaction에 묶는다.
     */
    private Long insertAccountReturnId(
            Connection conn,
            String loginId,
            String password,
            String role,
            String name,
            String email,
            String phone)
            throws SQLException {

        String sql =
                "INSERT INTO account (" +
                "login_id, " +
                "password_hash, " +
                "role, " +
                "name, " +
                "email, " +
                "phone, " +
                "is_deleted" +
                ") VALUES (?, ?, ?, ?, ?, ?, 0)";

        try (PreparedStatement ps =
                     conn.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(
                    1,
                    loginId);

            ps.setString(
                    2,
                    password);

            ps.setString(
                    3,
                    normalizeRole(
                            role));

            ps.setString(
                    4,
                    name);

            setNullableString(
                    ps,
                    5,
                    email);

            setNullableString(
                    ps,
                    6,
                    phone);

            if (ps.executeUpdate() <= 0) {
                return null;
            }

            try (ResultSet rs =
                         ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        return null;
    }


    /**
     * 학번으로 내부 account_id 조회.
     */
    private Long findStudentAccountId(
            Connection conn,
            String studentNumber)
            throws SQLException {

        String sql =
                "SELECT account_id " +
                "FROM student_profile " +
                "WHERE student_number = ?";

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setString(
                    1,
                    studentNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getLong(
                            "account_id");
                }
            }
        }

        return null;
    }


    /**
     * rrn / gender가 실제 DB에 존재하는 경우만 반영.
     *
     * 현재 DB가 아직 교수님 작업 중인 상태이므로,
     * 컬럼이 없더라도 account/student 등록 자체는 유지한다.
     */
    private void updateStudentOptionalFields(
            Connection conn,
            long accountId,
            String rrn,
            String gender) {

        if (!hasText(rrn)
                && !hasText(gender)) {

            return;
        }

        String sql =
                "UPDATE student_profile SET " +
                "rrn = ?, " +
                "gender = ? " +
                "WHERE account_id = ?";

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            setNullableString(
                    ps,
                    1,
                    rrn);

            setNullableString(
                    ps,
                    2,
                    gender);

            ps.setLong(
                    3,
                    accountId);

            ps.executeUpdate();

        } catch (SQLException e) {

            /*
             * DB 최종 컬럼이 아직 없는 경우
             * 학생 생성 전체를 rollback하지 않는다.
             */
            System.out.println(
                    "[AdminAcademicDAO] rrn/gender optional columns skipped: "
                    + e.getMessage());
        }
    }


    /**
     * 학생 엑셀 다운로드 시 rrn / gender가 존재하면 채운다.
     */
    private void fillExcelRrnGender(
            List<Map<String, Object>> list) {

        if (list == null
                || list.isEmpty()) {

            return;
        }

        String sql =
                "SELECT " +
                "student_number, " +
                "rrn, " +
                "gender " +
                "FROM student_profile";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            Map<String, Map<String, Object>>
                    byNumber =
                    new LinkedHashMap<>();

            for (Map<String, Object> m : list) {

                Object sn =
                        m.get(
                                "studentNumber");

                if (sn != null) {

                    byNumber.put(
                            sn.toString(),
                            m);
                }
            }

            while (rs.next()) {

                String studentNumber =
                        rs.getString(
                                "student_number");

                Map<String, Object> m =
                        byNumber.get(
                                studentNumber);

                if (m != null) {

                    m.put(
                            "rrn",
                            nvl(
                                    rs.getString(
                                            "rrn")));

                    m.put(
                            "gender",
                            nvl(
                                    rs.getString(
                                            "gender")));
                }
            }

        } catch (SQLException e) {

            // optional 컬럼이 없는 경우 기본 빈값 유지
        }
    }


    private static void bindParams(
            PreparedStatement ps,
            List<Object> params)
            throws SQLException {

        for (int i = 0;
             i < params.size();
             i++) {

            ps.setObject(
                    i + 1,
                    params.get(i));
        }
    }


    private static void setNullableString(
            PreparedStatement ps,
            int index,
            String value)
            throws SQLException {

        if (!hasText(value)) {

            ps.setNull(
                    index,
                    java.sql.Types.VARCHAR);

        } else {

            ps.setString(
                    index,
                    value.trim());
        }
    }


    private static void rollbackQuietly(
            Connection conn) {

        if (conn == null) {
            return;
        }

        try {
            conn.rollback();
        } catch (SQLException ignored) {
        }
    }


    private static void closeTransactionConnection(
            Connection conn) {

        if (conn == null) {
            return;
        }

        try {

            conn.setAutoCommit(
                    true);

        } catch (SQLException ignored) {
        }

        try {

            conn.close();

        } catch (SQLException ignored) {
        }
    }


    private static String normalizeRole(
            String role) {

        if (role == null) {
            return null;
        }

        String r =
                role.trim()
                        .toUpperCase();

        if ("STUDENT".equals(r)
                || "PROFESSOR".equals(r)
                || "ADMIN".equals(r)) {

            return r;
        }

        if ("학생".equals(role.trim())) {
            return "STUDENT";
        }

        if ("교수".equals(role.trim())) {
            return "PROFESSOR";
        }

        if ("관리자".equals(role.trim())) {
            return "ADMIN";
        }

        return r;
    }


    private static boolean hasText(
            String value) {

        return value != null
                && !value.trim().isEmpty();
    }


    private static String nvl(
            String value) {

        return value == null
                ? ""
                : value.trim();
    }
}