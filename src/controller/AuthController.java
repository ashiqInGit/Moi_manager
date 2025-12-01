package controller;

import Common.ApiEndpointConstant.UsersEndpoint;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context; 
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import service.AuthService;
import core.api.RequestManager;
import org.json.JSONObject;
import jakarta.servlet.http.HttpServletRequest;




@Path("/auth")
public class AuthController {

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    @Path("hello")
    public String getAutContainer() {
        return "Auth Controller";
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        String payload = RequestManager.getRequestPayload(request);
        return new AuthService().login(new JSONObject(payload), request, response);
    }

    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(@Context HttpServletRequest request) {
        String payload = RequestManager.getRequestPayload(request);
        return new AuthService().register(new JSONObject(payload));
    }

}
