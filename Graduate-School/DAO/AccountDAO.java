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
    /**
     * 계정 수정
     */
    public int update(Account account) {
        String sql = "UPDATE account SET " +
                     "name = ?, role = ?, email = ?, phone = ? " +
                     "WHERE login_id = ? AND is_deleted = 0";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, account.getName());
            pstmt.setString(2, normalizeRole(account.getRole()));
            pstmt.setString(3, emptyToNull(account.getEmail()));
            pstmt.setString(4, emptyToNull(account.getPhone()));
            pstmt.setString(5, account.getLoginId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            DBUtil.close(pstmt, conn);
        }
    }

    /**
     * 본인 확인용 비밀번호 일치 여부
     */
    public boolean matchesPassword(String loginId, String password) {
        String sql = "SELECT 1 FROM account " +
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

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }
    }

    /**
     * 이름·이메일·전화 수정
     * 최종 DB에는 home_address 컬럼이 없으므로 homeAddress는 무시
     */
    public int updateContactInfo(String loginId, String name, String email, String phone, String homeAddress) {
        String sql = "UPDATE account SET " +
                     "name = ?, email = ?, phone = ? " +
                     "WHERE login_id = ? AND is_deleted = 0";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name == null ? "" : name.trim());
            pstmt.setString(2, emptyToNull(email));
            pstmt.setString(3, emptyToNull(phone));
            pstmt.setString(4, loginId);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            DBUtil.close(pstmt, conn);
        }
    }

    /**
     * 관리자: 계정 정보 수정
     */
    public int updateByAdmin(String loginId, String name, String email, String phone, String role, int isActive) {
        String sql = "UPDATE account SET " +
                     "name = ?, email = ?, phone = ?, role = ?, is_deleted = ? " +
                     "WHERE login_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name == null ? "" : name.trim());
            pstmt.setString(2, emptyToNull(email));
            pstmt.setString(3, emptyToNull(phone));
            pstmt.setString(4, normalizeRole(role));
            pstmt.setInt(5, isActive == 1 ? 0 : 1);
            pstmt.setString(6, loginId);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            DBUtil.close(pstmt, conn);
        }
    }

    /**
     * 계정 활성/비활성 처리
     * 기존 코드 호환용:
     * isActive = 1 → is_deleted = 0
     * isActive = 0 → is_deleted = 1
     */
    public int setActive(String loginId, int isActive) {
        String sql = "UPDATE account SET is_deleted = ? WHERE login_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, isActive == 1 ? 0 : 1);
            pstmt.setString(2, loginId);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            DBUtil.close(pstmt, conn);
        }
    }
    /**
     * 비밀번호 변경
     * 최종 DB에서는 password_hash 컬럼 사용
     */
    public int updatePassword(String loginId, String newPassword) {
        String sql = "UPDATE account SET password_hash = ? " +
                     "WHERE login_id = ? AND is_deleted = 0";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newPassword);
            pstmt.setString(2, loginId);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            DBUtil.close(pstmt, conn);
        }
    }

    /**
     * 계정 삭제
     * 실제 DELETE가 아니라 is_deleted = 1 처리
     */
    public int delete(String loginId) {
        String sql = "UPDATE account SET is_deleted = 1 WHERE login_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, loginId);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            DBUtil.close(pstmt, conn);
        }
    }

    /**
     * 특정 role의 첫 번째 계정 조회
     */
    public Account findFirstByRole(String role) {
        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM account " +
                     "WHERE role = ? AND is_deleted = 0 " +
                     "ORDER BY account_id ASC LIMIT 1";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, normalizeRole(role));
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
     * 관리자 목록: 학생·교수 등 role 필터
     */
    public List<Account> listByRoles(String... roles) {
        if (roles == null || roles.length == 0) {
            return new ArrayList<>();
        }

        StringBuilder ph = new StringBuilder();
        for (int i = 0; i < roles.length; i++) {
            if (i > 0) {
                ph.append(",");
            }
            ph.append("?");
        }

        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM account " +
                     "WHERE role IN (" + ph + ") AND is_deleted = 0 " +
                     "ORDER BY role, name";

        List<Account> list = new ArrayList<>();

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            for (int i = 0; i < roles.length; i++) {
                pstmt.setString(i + 1, normalizeRole(roles[i]));
            }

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
     * 로그인 시간 갱신
     */
    public int updateLastLoginAt(String loginId) {
        String sql = "UPDATE account SET last_login_at = NOW() " +
                     "WHERE login_id = ? AND is_deleted = 0";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, loginId);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            DBUtil.close(pstmt, conn);
        }
    }

    /**
     * ResultSet -> Account 매핑
     */
    private Account mapAccount(ResultSet rs) throws SQLException {
        Account a = new Account();

        long id = rs.getLong("account_id");
        if (!rs.wasNull()) {
            a.setAccountId(id);
        }

        a.setLoginId(rs.getString("login_id"));
        a.setPasswordHash(rs.getString("password_hash"));
        a.setRole(rs.getString("role"));
        a.setName(rs.getString("name"));

        String email = rs.getString("email");
        a.setEmail(rs.wasNull() ? null : email);

        String phone = rs.getString("phone");
        a.setPhone(rs.wasNull() ? null : phone);

        if (rs.getTimestamp("last_login_at") != null) {
            a.setLastLoginAt(rs.getTimestamp("last_login_at").toLocalDateTime());
        }

        if (rs.getTimestamp("created_at") != null) {
            a.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }

        if (rs.getTimestamp("updated_at") != null) {
            a.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }

        a.setIsDeleted(rs.getInt("is_deleted"));

        return a;
    }

    private static String emptyToNull(String s) {
        if (s == null) {
            return null;
        }

        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static String normalizeRole(String role) {
        if (role == null) {
            return null;
        }

        String r = role.trim().toUpperCase();

        if ("ADMIN".equals(r) || "PROFESSOR".equals(r) || "STUDENT".equals(r)) {
            return r;
        }

        if ("admin".equalsIgnoreCase(role)) {
            return "ADMIN";
        }

        if ("professor".equalsIgnoreCase(role)) {
            return "PROFESSOR";
        }

        if ("student".equalsIgnoreCase(role)) {
            return "STUDENT";
        }

        return r;
    }
    public Long insertReturnId(Connection conn, Account account) throws SQLException {
        String sql =
                "INSERT INTO account " +
                "(login_id, password_hash, role, name, email, phone, is_deleted) " +
                "VALUES (?, ?, ?, ?, ?, ?, 0)";

        try (PreparedStatement pstmt = conn.prepareStatement(
                sql,
                java.sql.Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, account.getLoginId());
            pstmt.setString(2, account.getPasswordHash());
            pstmt.setString(3, normalizeRole(account.getRole()));
            pstmt.setString(4, account.getName());
            pstmt.setString(5, emptyToNull(account.getEmail()));
            pstmt.setString(6, emptyToNull(account.getPhone()));

            int inserted = pstmt.executeUpdate();

            if (inserted <= 0) {
                return null;
            }

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        return null;
    }
}