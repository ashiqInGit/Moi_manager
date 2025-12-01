package Common;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.ser.FilterProvider;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.json.JSONObject;

import java.util.logging.Level;

public class CommonUtils {

    public static <T> T jsonToObject(String json, Class<T> obj) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
            mapper.setPropertyNamingStrategy(new PropertyNamingStrategies.SnakeCaseStrategy());
            mapper.registerModule(new JavaTimeModule());
            return obj.cast(mapper.readValue(json, obj));
        } catch (Exception ex) {
            throw new RuntimeException("Failed to convert JSON to object", ex);
        }
    }

    public static String convertObjectToJSON(Object obj) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            mapper.registerModule(new JavaTimeModule());
            return mapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert object to json", e);
        }
    }

    public static JSONObject convertObjectToJSON(Object obj, FilterProvider filters) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return new JSONObject(mapper.writer(filters).writeValueAsString(obj));
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert object to json", e);
        }
    }

}
