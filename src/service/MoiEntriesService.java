package service;

import core.ResponseWrapper;
import jakarta.ws.rs.core.Response;
import model.entries.MoiEntry;
import org.json.JSONObject;
import utils.moi.MoiEntriesDbImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MoiEntriesService {

    public Response addMoiEntry(JSONObject entryData, Long userId) {
        try {
            if (!entryData.has("event_id") || !entryData.has("amount")) {
                return ResponseWrapper.error(Response.Status.BAD_REQUEST,
                        "Missing required fields: event_id, amount");
            }

            MoiEntry entry = new MoiEntry();
            entry.setEventId(entryData.getLong("event_id"));
            entry.setName(entryData.optString("name", ""));
            entry.setPhone(entryData.optString("phone", ""));
            entry.setMoiType(entryData.has("moi_type") ? entryData.getInt("moi_type") : null);
            entry.setAmount(entryData.getDouble("amount"));
            entry.setNotes(entryData.optString("notes", ""));

            MoiEntry createdEntry = MoiEntriesDbImpl.addEntry(entry);

            return ResponseWrapper.success(Response.Status.CREATED,
                    "MOI Entry added successfully",
                    createdEntry,
                    "moi_entry");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(Response.Status.BAD_REQUEST,
                    "Failed to add MOI entry: " + e.getMessage());
        }
    }

    public Response getMoiEntriesByEvent(Long eventId) {
        try {
            List<MoiEntry> entries = MoiEntriesDbImpl.getEntriesByEvent(eventId);
            return ResponseWrapper.success(Response.Status.OK,
                    "Entries retrieved successfully",
                    entries,
                    "entries");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(Response.Status.INTERNAL_SERVER_ERROR,
                    "Failed to retrieve entries: " + e.getMessage());
        }
    }

    public Response getMoiEntryById(Long entryId) {
        try {
            MoiEntry entry = MoiEntriesDbImpl.getEntryById(entryId);
            if (entry == null) {
                return ResponseWrapper.error(Response.Status.NOT_FOUND,
                        "MOI entry not found");
            }
            return ResponseWrapper.success(Response.Status.OK,
                    "Entry retrieved successfully",
                    entry,
                    "moi_entry");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(Response.Status.INTERNAL_SERVER_ERROR,
                    "Failed to retrieve entry: " + e.getMessage());
        }
    }

    public Response deleteMoiEntry(Long entryId) {
        try {
            boolean deleted = MoiEntriesDbImpl.deleteEntry(entryId);
            if (!deleted) {
                return ResponseWrapper.error(Response.Status.NOT_FOUND,
                        "MOI entry not found");
            }
            return ResponseWrapper.success(Response.Status.OK,
                    "Entry deleted successfully",
                    null,
                    null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(Response.Status.INTERNAL_SERVER_ERROR,
                    "Failed to delete entry: " + e.getMessage());
        }
    }

    public Response getEventSummary(Long eventId) {
        try {
            double totalAmount = MoiEntriesDbImpl.getEventSummary(eventId);

            // Use a plain Map instead of JSONObject
            Map<String, Object> summary = new HashMap<>();
            summary.put("event_id", eventId);
            summary.put("total_amount", totalAmount);

            return ResponseWrapper.success(
                    Response.Status.OK,
                    "Event summary retrieved successfully",
                    summary,
                    "summary"
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(Response.Status.INTERNAL_SERVER_ERROR,
                    "Failed to get event summary: " + e.getMessage());
        }
    }
}
