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
