package dao;

import model.Account;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    private static final String ACCOUNT_COLUMNS =
            "account_id, login_id, password_hash, role, name, email, phone, " +
            "last_login_at, created_at, updated_at, is_deleted";

    /**
     * 로그인 검증
     * 최종 DB 기준:
     * - login_id
     * - password_hash
     * - is_deleted = 0
     *
     * 현재 테스트 단계에서는 password_hash에 평문 '1234'를 넣고 비교 가능
     */
    public Account validateAccount(String loginId, String password) {
        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM account " +
                     "WHERE login_id = ? AND password_hash = ? AND is_deleted = 0";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, loginId);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Account account = mapAccount(rs);
                updateLastLoginAt(account.getLoginId());
                return account;
            }

            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
    }

    /**
     * login_id로 단일 조회
     * 기존 코드 호환을 위해 메서드명은 findById 유지
     */
    public Account findById(String loginId) {
        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM account " +
                     "WHERE login_id = ? AND is_deleted = 0";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, loginId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapAccount(rs);
            }

            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
    }
    /**
     * account_id(PK)로 단일 조회
     */
    public Account findByAccountId(Long accountId) {
        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM account " +
                     "WHERE account_id = ? AND is_deleted = 0";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, accountId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapAccount(rs);
            }

            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
    }

    /**
     * 전체 계정 목록
     */
    public List<Account> listAll() {
        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM account " +
                     "WHERE is_deleted = 0 ORDER BY created_at DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        List<Account> list = new ArrayList<>();

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                list.add(mapAccount(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }

        return list;
    }

    /**
     * 계정 생성
     */
    public int insert(Account account) {
        String sql = "INSERT INTO account " +
                     "(login_id, password_hash, role, name, email, phone, is_deleted) " +
                     "VALUES (?, ?, ?, ?, ?, ?, 0)";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, account.getLoginId());
            pstmt.setString(2, account.getPasswordHash());
            pstmt.setString(3, normalizeRole(account.getRole()));
            pstmt.setString(4, account.getName());
            pstmt.setString(5, emptyToNull(account.getEmail()));
            pstmt.setString(6, emptyToNull(account.getPhone()));

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            DBUtil.close(pstmt, conn);
        }
    }
