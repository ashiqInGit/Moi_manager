package utils.users;

import dao.DBConnection;
import model.user.User;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.PreparedStatement;
import service.AuthService;
import utils.PasswordUtil;
import java.util.ArrayList;
import java.util.List;

public class UsersDbImplementations {
    
    public static User addUser(User user, String passwordHash) throws Exception {
        String sql = "INSERT INTO users (name, email, PHONE, role, password_hash, status, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, 1, NOW())";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPhone());
            stmt.setInt(4, user.getRole());
            stmt.setString(5, passwordHash);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user.setUserId(generatedKeys.getLong(1));
                    }
                }
            }
            
            return user;
        }
    }
    
    public static User getUserByEmail(String email) throws Exception {
        String sql = "SELECT ID, name, email, PHONE, role FROM users WHERE email = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getLong("ID"));
                    user.setName(rs.getString("name"));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("PHONE"));
                    user.setRole(rs.getInt("role"));
                    return user;
                }
            }
        }
        
        return null;
    }
    
    public static User getUserById(Long userId) throws Exception {
        String sql = "SELECT ID, name, email, PHONE, role FROM users WHERE ID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getLong("ID"));
                    user.setName(rs.getString("name"));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("PHONE"));
                    user.setRole(rs.getInt("role"));
                    return user;
                }
            }
        }
        
        return null;
    }
    
    public static List<User> getAllUsers() throws Exception {
        String sql = "SELECT ID, name, email, PHONE, role FROM users ORDER BY created_at DESC";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getLong("ID"));
                user.setName(rs.getString("name"));
                user.setEmail(rs.getString("email"));
                user.setPhone(rs.getString("PHONE"));
                user.setRole(rs.getInt("role"));
                user.setRoleFormatted(AuthService.convertRoleToString(rs.getInt("role")));
                users.add(user);
            }
        }
        
        return users;
    }
    
    public static boolean verifyPassword(String email, String password) throws Exception {
        String sql = "SELECT password_hash FROM users WHERE email = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    return PasswordUtil.verifyPassword(password, storedHash);
                }
            }
        }
        
        return false;
    }
    
    public static User updateUser(User user) throws Exception {
        String sql = "UPDATE users SET name = ?, email = ?, PHONE = ?, role = ? WHERE ID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPhone());
            stmt.setInt(4, user.getRole());
            stmt.setLong(5, user.getUserId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                return user;
            }
            
            throw new Exception("User not found or update failed");
        }
    }
    
    public static boolean updatePassword(Long userId, String passwordHash) throws Exception {
        String sql = "UPDATE users SET password_hash = ? WHERE ID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, passwordHash);
            stmt.setLong(2, userId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    public static boolean deleteUser(Long userId) throws Exception {
        String sql = "DELETE FROM users WHERE ID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
}