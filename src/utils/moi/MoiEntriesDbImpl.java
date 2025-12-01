package utils.moi;

import dao.DBConnection;
import model.entries.MoiEntry;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MoiEntriesDbImpl {

    public static MoiEntry addEntry(MoiEntry entry) throws Exception {
        String sql = "INSERT INTO entries (event_id, name, phone, moi_type, amount, notes, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW())";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, entry.getEventId());
            stmt.setString(2, entry.getName());
            stmt.setString(3, entry.getPhone());
            stmt.setObject(4, entry.getMoiType(), Types.INTEGER);
            stmt.setObject(5, entry.getAmount(), Types.DECIMAL);
            stmt.setString(6, entry.getNotes());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) entry.setId(rs.getLong(1));
                }
            }

            return entry;
        }
    }

    public static MoiEntry getEntryById(Long id) throws Exception {
        String sql = "SELECT * FROM entries WHERE ID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        }

        return null;
    }

    public static List<MoiEntry> getEntriesByEvent(Long eventId) throws Exception {
        String sql = "SELECT * FROM entries WHERE EVENT_ID = ? ORDER BY CREATED_AT DESC";
        List<MoiEntry> entries = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) entries.add(mapResultSet(rs));
            }
        }

        return entries;
    }

    public static boolean deleteEntry(Long id) throws Exception {
        String sql = "DELETE FROM entries WHERE ID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public static double getEventSummary(Long eventId) throws Exception {
        String sql = "SELECT SUM(amount) AS total_amount FROM entries WHERE EVENT_ID = ?";
        double total = 0.0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) total = rs.getDouble("total_amount");
            }
        }

        return total;
    }

    private static MoiEntry mapResultSet(ResultSet rs) throws SQLException {
        MoiEntry entry = new MoiEntry();
        entry.setId(rs.getLong("ID"));
        entry.setEventId(rs.getLong("EVENT_ID"));
        entry.setName(rs.getString("NAME"));
        entry.setPhone(rs.getString("PHONE"));
        entry.setMoiType(rs.getInt("MOI_TYPE"));
        entry.setAmount(rs.getDouble("AMOUNT"));
        entry.setNotes(rs.getString("NOTES"));
        entry.setCreatedAt(rs.getString("CREATED_AT"));
        return entry;
    }
}
