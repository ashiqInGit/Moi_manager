package controller;

import Common.ApiEndpointConstant;
import core.dbmigrations.MigrationHandler;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;


@Path(ApiEndpointConstant.DevAdminController.DEV_ADMIN_ENDPOINT)
public class DevAdminController {

    @GET
    @Path(ApiEndpointConstant.DevAdminController.META_MIGRATION_ENDPOINT)
    @Produces("application/json")
    public static Response setupDB(){
        boolean addedSchema =  MigrationHandler.runMetaMigrations();
        if(!addedSchema){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Failed to setup DB schema").build();
        }
        return Response.status(Response.Status.OK).entity("DB tables added successfully").build();
    }
}
