package core.api;

import jakarta.servlet.http.HttpServletRequest;

public class RequestManager {

    public static String getRequestPayload(HttpServletRequest request){
        try (java.io.BufferedReader reader = request.getReader()) {
            String payload = reader.lines()
                    .collect(java.util.stream.Collectors.joining(System.lineSeparator()));
            return payload.isEmpty() ? "" : payload;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}
