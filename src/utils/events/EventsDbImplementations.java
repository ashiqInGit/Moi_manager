package utils.events;

import model.entries.MoiEntry;
import model.event.Event;
import dao.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventsDbImplementations {

    public static Event createEvent(Event event) throws Exception {
        String sql = "INSERT INTO events (TITLE, EVENT_TYPE, HOST_NAME, VENUE, ADDRESS, CREATED_BY, CREATED_AT) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW())";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, event.getTitle());
            stmt.setString(2, event.getEventType());
            stmt.setString(3, event.getHostName());
            stmt.setString(4, event.getVenue());
            stmt.setString(5, event.getAddress());
            stmt.setLong(6, event.getCreatedBy());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        event.setId(generatedKeys.getLong(1));
                    }
                }
            }

            return event;
        }
    }

    public static Event getEventById(Long id) throws Exception {
        String sql = "SELECT * FROM events WHERE ID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapResultSetToEvent(rs);
            }
        }

        return null;
    }

    public static List<Event> getAllEvents() throws Exception {
        String sql = "SELECT * FROM events ORDER BY CREATED_AT DESC";
        List<Event> events = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                events.add(mapResultSetToEvent(rs));
            }
        }

        return events;
    }

    public static List<Event> getEventsByUser(Long userId) throws Exception {
        String sql = "SELECT * FROM events WHERE CREATED_BY = ? ORDER BY CREATED_AT DESC";
        List<Event> events = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(mapResultSetToEvent(rs));
                }
            }
        }

        return events;
    }

    public static Event updateEvent(Event event) throws Exception {
        String sql = "UPDATE events SET TITLE = ?, EVENT_TYPE = ?, HOST_NAME = ?, VENUE = ?, ADDRESS = ? " +
                "WHERE ID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, event.getTitle());
            stmt.setString(2, event.getEventType());
            stmt.setString(3, event.getHostName());
            stmt.setString(4, event.getVenue());
            stmt.setString(5, event.getAddress());
            stmt.setLong(6, event.getId());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) return event;

            throw new Exception("Event not found or update failed");
        }
    }

    public static boolean deleteEvent(Long id) throws Exception {
        String sql = "DELETE FROM events WHERE ID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private static Event mapResultSetToEvent(ResultSet rs) throws SQLException {
        Event event = new Event();
        event.setId(rs.getLong("ID"));
        event.setTitle(rs.getString("TITLE"));
        event.setEventType(rs.getString("EVENT_TYPE"));
        event.setHostName(rs.getString("HOST_NAME"));
        event.setVenue(rs.getString("VENUE"));
        event.setAddress(rs.getString("ADDRESS"));
        event.setCreatedBy(rs.getLong("CREATED_BY"));
        event.setCreatedAt(rs.getString("CREATED_AT"));
        return event;
    }


    public static List<MoiEntry> getMoiEntriesByEvent(Long eventId) throws Exception {
        String sql = "SELECT * FROM entries WHERE event_id = ? ORDER BY created_at ASC";
        List<MoiEntry> entries = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    entries.add(mapResultSetToMoiEntry(rs));
                }
            }
        }
        return entries;
    }

    private static MoiEntry mapResultSetToMoiEntry(ResultSet rs) throws SQLException {
        MoiEntry entry = new MoiEntry();
        entry.setId(rs.getLong("id"));
        entry.setEventId(rs.getLong("event_id"));
        entry.setName(rs.getString("name"));
        entry.setPhone(rs.getString("phone"));
        entry.setMoiType(rs.getInt("moi_type"));
        entry.setAmount(Double.valueOf(String.valueOf(rs.getBigDecimal("amount"))));
        entry.setNotes(rs.getString("notes"));
        entry.setCreatedAt(rs.getString("created_at"));
        return entry;
    }
}
