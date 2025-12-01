package controller;

import core.api.RequestManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.json.JSONObject;
import service.EventsService;

@Path("/events")
public class EventsController {

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllEvents() {
        return new EventsService().getAllEvents();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createEvent(@Context HttpServletRequest request) {
        String payload = RequestManager.getRequestPayload(request);
        JSONObject eventData = new JSONObject(payload);

        // TODO: Get userId from JWT token in Authorization header
        Long userId = eventData.optLong("user_id", 1L);

        return new EventsService().createEvent(eventData, userId);
    }

    @GET
    @Path("/{eventId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getEventById(@PathParam("eventId") String eventId) {
        try {
            Long eventIdLong = Long.parseLong(eventId);
            return new EventsService().getEventById(eventIdLong);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid event ID format\"}")
                    .build();
        }
    }

    // NEW API — Get Events by User ID
    @GET
    @Path("/user/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getEventsByUser(@PathParam("userId") String userId) {
        try {
            Long userIdLong = Long.parseLong(userId);
            return new EventsService().getEventsByUser(userIdLong);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid user ID format\"}")
                    .build();
        }
    }

    @PUT
    @Path("/{eventId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateEvent(
            @Context HttpServletRequest request,
            @PathParam("eventId") String eventId
    ) {
        try {
            String payload = RequestManager.getRequestPayload(request);
            Long eventIdLong = Long.parseLong(eventId);

            return new EventsService().updateEvent(eventIdLong, new JSONObject(payload));
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid event ID format\"}")
                    .build();
        }
    }

    @DELETE
    @Path("/{eventId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteEvent(@PathParam("eventId") String eventId) {
        try {
            Long eventIdLong = Long.parseLong(eventId);
            return new EventsService().deleteEvent(eventIdLong);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid event ID format\"}")
                    .build();
        }
    }

    @POST
    @Path("/{eventId}/assign")
    @Produces(MediaType.APPLICATION_JSON)
    public Response assignUsersToEvent(@PathParam("eventId") Long eventId, @Context HttpServletRequest request) {
        String payload = RequestManager.getRequestPayload(request);
        JSONObject body = new JSONObject(payload);
        return new EventsService().addAssineesToEvent(eventId, body);
    }

    @GET
    @Path("/export/event/{eventId}")
    @Produces("application/pdf")
    public Response exportEventWithEntriesPdf(@PathParam("eventId") String eventId) {
        try {
            Long id = Long.parseLong(eventId);
            return new EventsService().exportEventEntries(id);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid event ID format\"}")
                    .build();
        }
    }
}