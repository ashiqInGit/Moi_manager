package controller;

import core.api.RequestManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.json.JSONObject;
import service.MoiEntriesService;

@Path("/moi-entries")
public class MoiEntriesController {

    @POST
    @Path("/")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addMoiEntry(@Context HttpServletRequest request) {
        String payload = RequestManager.getRequestPayload(request);
        JSONObject entryData = new JSONObject(payload);
        
        // TODO: Get userId from JWT token in Authorization header
        Long userId = entryData.optLong("recorded_by", 1L);
        
        return new MoiEntriesService().addMoiEntry(entryData, userId);
    }

    @GET
    @Path("/event/{eventId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMoiEntriesByEvent(@PathParam("eventId") String eventId) {
        try {
            Long eventIdLong = Long.parseLong(eventId);
            return new MoiEntriesService().getMoiEntriesByEvent(eventIdLong);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid event ID format\"}")
                    .build();
        }
    }

    @GET
    @Path("/{moiId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMoiEntryById(@PathParam("moiId") String moiId) {
        try {
            Long moiIdLong = Long.parseLong(moiId);
            return new MoiEntriesService().getMoiEntryById(moiIdLong);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid moi ID format\"}")
                    .build();
        }
    }

    @GET
    @Path("/summary/{eventId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getEventSummary(@PathParam("eventId") String eventId) {
        try {
            Long eventIdLong = Long.parseLong(eventId);
            return new MoiEntriesService().getEventSummary(eventIdLong);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid event ID format\"}")
                    .build();
        }
    }

    @DELETE
    @Path("/{moiId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteMoiEntry(@PathParam("moiId") String moiId) {
        try {
            Long moiIdLong = Long.parseLong(moiId);
            return new MoiEntriesService().deleteMoiEntry(moiIdLong);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid moi ID format\"}")
                    .build();
        }
    }
}