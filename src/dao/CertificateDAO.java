package dao;

import database.DBConnection;
import model.Certificate;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * CertificateDAO - Handles all database operations
 * for Certificate Request, Approval, and Verification
 */
public class CertificateDAO {

    /**
     * Submit a new certificate request
     */
    public static boolean submitRequest(String userId, String certName) {
        String sql = "INSERT INTO certificates(user_id, certificate_name, request_date, status, verified) "
                   + "VALUES (?, ?, ?, 'PENDING', FALSE)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, userId);
            ps.setString(2, certName);
            ps.setDate(3, Date.valueOf(LocalDate.now()));

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error submitting certificate request: " + e.getMessage());
            return false;
        }
    }

    /**
     * List all pending certificate requests (for admin)
     */
    public static List<Certificate> listPending() {
        List<Certificate> list = new ArrayList<>();
        String sql = "SELECT * FROM certificates WHERE status = 'PENDING'";

        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Certificate cert = new Certificate();
                cert.setId(rs.getInt("id"));
                cert.setUserId(rs.getString("user_id"));
                cert.setCertificateName(rs.getString("certificate_name"));
                cert.setRequestDate(rs.getDate("request_date").toLocalDate());
                cert.setStatus(rs.getString("status"));
                list.add(cert);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error fetching pending certificates: " + e.getMessage());
        }
        return list;
    }

    /**
     * Approve a certificate request and generate a unique verification code
     */
    public static String approveRequest(int id) {
        String code = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        String sql = "UPDATE certificates "
                   + "SET verification_code = ?, issue_date = ?, status = 'APPROVED', verified = TRUE "
                   + "WHERE id = ? AND status = 'PENDING'";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, code);
            ps.setDate(2, Date.valueOf(LocalDate.now()));
            ps.setInt(3, id);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Certificate approved. Code: " + code);
                return code;
            } else {
                System.out.println("⚠️ No matching pending certificate found for ID: " + id);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error approving certificate: " + e.getMessage());
        }
        return null;
    }

    /**
     * Verify a certificate using verification code
     */
    public static boolean verifyCode(String code) {
        String sql = "SELECT id FROM certificates WHERE verification_code = ? AND status = 'APPROVED'";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("✅ Verification successful for code: " + code);
                    return true;
                } else {
                    System.out.println("❌ Invalid or unapproved verification code: " + code);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error verifying code: " + e.getMessage());
        }
        return false;
    }
}
