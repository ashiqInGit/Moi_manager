package controller;

import Common.ApiEndpointConstant.UsersEndpoint;
import core.api.RequestManager;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.json.JSONObject;
import service.UsersService;
import jakarta.servlet.http.HttpServletRequest;

@Path(UsersEndpoint.USERS_ENDPOINT)
public class UserController {

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUsers(){
        return new UsersService().getAllUsers();  // Changed from getUsers() to getAllUsers()
    }

    @POST
    @Path("/")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addUser(@Context HttpServletRequest request) {
        String payload = RequestManager.getRequestPayload(request);
        return new UsersService().addUser(new JSONObject(payload));
    }

    @PUT
    @Path("/{userId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateUser(
            @Context HttpServletRequest request,
            @PathParam("userId") String userId
    ) {
        try {
            String payload = RequestManager.getRequestPayload(request);
            Long userIdLong = Long.parseLong(userId);  // Convert String to Long
            return new UsersService().updateUser(userIdLong, new JSONObject(payload));  // Swapped order
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid user ID format\"}")
                    .build();
        }
    }

    @DELETE
    @Path("/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteUser(@PathParam("userId") String userId) {
        try {
            Long userIdLong = Long.parseLong(userId);  // Convert String to Long
            return new UsersService().deleteUser(userIdLong);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid user ID format\"}")
                    .build();
        }
    }

    @GET
    @Path("/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUserById(@PathParam("userId") String userId){
        try {
            Long userIdLong = Long.parseLong(userId);  // Convert String to Long
            return new UsersService().getUserById(userIdLong);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid user ID format\"}")
                    .build();
        }
    }
}