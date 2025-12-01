package service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import core.ResponseWrapper;
import jakarta.ws.rs.core.Response;
import model.entries.MoiEntry;
import model.event.Event;
import org.json.JSONObject;
import utils.events.AssignedEventsDbImplementations;
import utils.events.EventsDbImplementations;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

public class EventsService {

    public Response createEvent(JSONObject eventData, Long userId) {
        try {
            if (!eventData.has("title") || !eventData.has("event_type") ||
                    !eventData.has("host_name") || !eventData.has("venue")) {

                return ResponseWrapper.error(
                        Response.Status.BAD_REQUEST,
                        "Missing required fields: title, event_type, host_name, venue"
                );
            }

            Event event = new Event();
            event.setTitle(eventData.getString("title"));
            event.setEventType(eventData.getString("event_type"));
            event.setHostName(eventData.getString("host_name"));
            event.setVenue(eventData.getString("venue"));
            event.setAddress(eventData.optString("address", ""));
            event.setCreatedBy(eventData.optLong("created_by"));

            Event createdEvent = EventsDbImplementations.createEvent(event);

            if (eventData.has("assigned_users")) {
                List<Long> users = new ArrayList<>();
                eventData.getJSONArray("assigned_users").forEach(u -> users.add(Long.valueOf(u.toString())));

                AssignedEventsDbImplementations.assignUsersToEvent(users, createdEvent.getId());
            }

            return ResponseWrapper.success(
                    Response.Status.CREATED,
                    "Event created successfully",
                    createdEvent,
                    "event"
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(
                    Response.Status.BAD_REQUEST,
                    "Failed to create event: " + e.getMessage()
            );
        }
    }


    public Response getAllEvents() {
        try {
            List<Event> events = EventsDbImplementations.getAllEvents();
            return ResponseWrapper.success(
                    Response.Status.OK,
                    "Events retrieved successfully",
                    events,
                    "events"
            );
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(Response.Status.INTERNAL_SERVER_ERROR,"Failed to retrieve events: " + e.getMessage());
        }
    }

    public Response getEventById(Long eventId) {
        try {
            Event event = EventsDbImplementations.getEventById(eventId);

            if (event == null) {
                return ResponseWrapper.error(
                        Response.Status.NOT_FOUND,
                        "Event not found"
                );
            }

            return ResponseWrapper.success(
                    Response.Status.OK,
                    "Event retrieved successfully",
                    event,
                    "event"
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(
                    Response.Status.INTERNAL_SERVER_ERROR,
                    "Failed to retrieve event: " + e.getMessage()
            );
        }
    }

    public Response updateEvent(Long eventId, JSONObject eventData) {
        try {
            Event event = EventsDbImplementations.getEventById(eventId);
            if (event == null) {
                return ResponseWrapper.error(
                        Response.Status.NOT_FOUND,
                        "Event not found"
                );
            }

            if (eventData.has("title")) event.setTitle(eventData.getString("title"));
            if (eventData.has("event_type")) event.setEventType(eventData.getString("event_type"));
            if (eventData.has("host_name")) event.setHostName(eventData.getString("host_name"));
            if (eventData.has("venue")) event.setVenue(eventData.getString("venue"));
            if (eventData.has("address")) event.setAddress(eventData.getString("address"));

            Event updatedEvent = EventsDbImplementations.updateEvent(event);

            return ResponseWrapper.success(
                    Response.Status.OK,
                    "Event updated successfully",
                    updatedEvent,
                    "event"
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(
                    Response.Status.BAD_REQUEST,
                    "Failed to update event: " + e.getMessage()
            );
        }
    }

    public Response deleteEvent(Long eventId) {
        try {
            boolean deleted = EventsDbImplementations.deleteEvent(eventId);
            if (!deleted) {
                return ResponseWrapper.error(
                        Response.Status.NOT_FOUND,
                        "Event not found"
                );
            }

            return ResponseWrapper.success(
                    Response.Status.OK,
                    "Event deleted successfully",
                    null,
                    null
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(
                    Response.Status.INTERNAL_SERVER_ERROR,
                    "Failed to delete event: " + e.getMessage()
            );
        }
    }

    public Response getEventsByUser(Long userId) {
        try {
            List<Event> events = EventsDbImplementations.getEventsByUser(userId);

            return ResponseWrapper.success(
                    Response.Status.OK,
                    "Events retrieved successfully",
                    events,
                    "events"
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(
                    Response.Status.INTERNAL_SERVER_ERROR,
                    "Failed to retrieve events: " + e.getMessage()
            );
        }
    }

    public Response addAssineesToEvent(Long eventId, JSONObject body){
        if (!body.has("user_ids")) {
            return ResponseWrapper.error(Response.Status.BAD_REQUEST, "user_ids is required");
        }

        List<Long> userIds = new ArrayList<>();
        body.getJSONArray("user_ids").forEach(id -> userIds.add(Long.valueOf(id.toString())));
        try {
            AssignedEventsDbImplementations.assignUsersToEvent(userIds, eventId);
            return ResponseWrapper.success(Response.Status.OK, "Users assigned successfully", null, null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(Response.Status.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    public Response exportEventEntries(Long eventId) {
        try {
            Event event = EventsDbImplementations.getEventById(eventId);
            if (event == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\":\"Event not found\"}")
                        .build();
            }

            List<MoiEntry> entries = EventsDbImplementations.getMoiEntriesByEvent(eventId);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();

            // Event details
            Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
            document.add(new Paragraph("Event: " + event.getTitle(), titleFont));
            document.add(new Paragraph("Event Type: " + event.getEventType()));
            document.add(new Paragraph("Host: " + event.getHostName()));
            document.add(new Paragraph("Venue: " + event.getVenue()));
            document.add(new Paragraph("Address: " + event.getAddress()));
            document.add(new Paragraph("Created At: " + event.getCreatedAt()));
            document.add(new Paragraph(" ")); // empty line

            // Table for MOI entries
            PdfPTable table = new PdfPTable(5); // columns: Name, Phone, MOI Type, Amount, Notes
            table.setWidthPercentage(100);
            table.addCell("Name");
            table.addCell("Phone");
            table.addCell("MOI Type");
            table.addCell("Amount");
            table.addCell("Notes");

            for (MoiEntry entry : entries) {
                table.addCell(entry.getName() != null ? entry.getName() : "");
                table.addCell(entry.getPhone() != null ? entry.getPhone() : "");
                table.addCell(entry.getMoiType() != null ? entry.getMoiType().toString() : "");
                table.addCell(entry.getAmount() != null ? entry.getAmount().toString() : "");
                table.addCell(entry.getNotes() != null ? entry.getNotes() : "");
            }

            document.add(table);
            document.close();

            return Response.ok(baos.toByteArray(), "application/pdf")
                    .header("Content-Disposition", "attachment; filename=\"event_" + eventId + "_entries.pdf\"")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Failed to generate PDF: " + e.getMessage() + "\"}")
                    .build();
        }
    }


}
