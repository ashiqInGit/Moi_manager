package utils.events;

import dao.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssignedEventsDbImplementations {

    /** Assign a single user to an event */
    public static boolean assignUserToEvent(Long userId, Long eventId) throws Exception {
        String sql = "INSERT IGNORE INTO assigned_events (USER_ID, EVENT_ID) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setLong(2, eventId);

            return stmt.executeUpdate() > 0;
        }
    }

    /** Bulk assign users to an event */
    public static void assignUsersToEvent(List<Long> userIds, Long eventId) throws Exception {
        if (userIds == null || userIds.isEmpty()) return;

        for (Long userId : userIds) {
            assignUserToEvent(userId, eventId);
        }
    }

    /** Remove assignment */
    public static boolean removeUserFromEvent(Long userId, Long eventId) throws Exception {
        String sql = "DELETE FROM assigned_events WHERE USER_ID = ? AND EVENT_ID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setLong(2, eventId);

            return stmt.executeUpdate() > 0;
        }
    }

    /** Get all events assigned to a user */
    public static List<Long> getAssignedEventsForUser(Long userId) throws Exception {
        String sql = "SELECT EVENT_ID FROM assigned_events WHERE USER_ID = ?";
        List<Long> events = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(rs.getLong("EVENT_ID"));
                }
            }
        }

        return events;
    }

    /** Get all users assigned to an event */
    public static List<Long> getAssignedUsersForEvent(Long eventId) throws Exception {
        String sql = "SELECT USER_ID FROM assigned_events WHERE EVENT_ID = ?";
        List<Long> users = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(rs.getLong("USER_ID"));
                }
            }
        }

        return users;
    }
}
