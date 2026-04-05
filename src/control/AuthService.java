package control;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import utils.DBConnection;

public class AuthService {

    public static LoginResult login(String username, String password) {
        String sql = "SELECT Role, PersonID, IsActive FROM Users WHERE Username=? AND [Password]=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String isActiveValue = String.valueOf(rs.getObject("IsActive")).trim().toLowerCase();

                    boolean isActive =
                            isActiveValue.equals("true") ||
                            isActiveValue.equals("yes") ||
                            isActiveValue.equals("-1") ||
                            isActiveValue.equals("1");

                    if (!isActive) {
                        return new LoginResult(false, null, -1);
                    }

                    String role = rs.getString("Role");
                    int personId = rs.getInt("PersonID");

                    return new LoginResult(true, role, personId);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new LoginResult(false, null, -1);
    }
}