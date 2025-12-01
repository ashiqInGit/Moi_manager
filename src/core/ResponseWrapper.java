package core;

import Common.CommonConstants;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.Getter;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseWrapper {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    static {
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    private ResponseWrapper() {
    }

    public static Response success(Response.Status httpCode, String message, Object data, String entityName) {
        return build(httpCode, httpCode.getStatusCode(), message, data, entityName, MediaType.APPLICATION_JSON_TYPE);
    }

    public static Response error(Response.Status httpCode, String message) {
        return build(httpCode, httpCode.getStatusCode(), message, null, null, MediaType.APPLICATION_JSON_TYPE);
    }

    public static Response error(Response.Status httpCode, String message, Object data) {
        return build(httpCode, httpCode.getStatusCode(), message, data, null, MediaType.APPLICATION_JSON_TYPE);
    }

private static Response build(Response.Status httpCode, int code, String message,
                              Object data, String entityName, MediaType mediaType) {
    try {
        JSONObject responsePayload = new JSONObject();
        responsePayload.put(CommonConstants.RESPONSE_NODE_CODE, code);
        responsePayload.put(CommonConstants.RESPONSE_NODE_MESSAGE, message);

        if (data != null) {

            String jsonData = objectMapper.writeValueAsString(data);
            if (data instanceof List || jsonData.trim().startsWith("[")) {
                JSONArray jsonArray = new JSONArray(jsonData);
                responsePayload.put(
                        entityName != null ? entityName : CommonConstants.RESPONSE_NODE_DATA,
                        jsonArray
                );
            } else {
                JSONObject jsonObject = new JSONObject(jsonData);
                responsePayload.put(
                        entityName != null ? entityName : CommonConstants.RESPONSE_NODE_DATA,
                        jsonObject
                );
            }
        }

        return Response.status(httpCode)
                .type(mediaType)
                .entity(responsePayload.toString())
                .build();

    } catch (Exception e) {
        e.printStackTrace();

        JSONObject errorPayload = new JSONObject();
        errorPayload.put(CommonConstants.RESPONSE_NODE_CODE, 500);
        errorPayload.put(CommonConstants.RESPONSE_NODE_MESSAGE, "Failed to serialize response");

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(mediaType)
                .entity(errorPayload.toString())
                .build();
    }
}

}