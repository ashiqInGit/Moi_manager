package model.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Event {

    private Long id;
    private String title;
    private String eventType;
    private String hostName;
    private String venue;
    private String address;
    @JsonProperty("created_by")
    private Long createdBy;
    @JsonProperty("created_at")
    private String createdAt;
}
