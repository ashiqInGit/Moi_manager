package model.entries;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MoiEntry {
    @JsonProperty("entry_id")
    private Long id;

    @JsonProperty("event_id")
    private Long eventId;

    private String name;

    private String phone;

    @JsonProperty("moi_type")
    private Integer moiType;

    private Double amount;

    private String notes;

    @JsonProperty("created_at")
    private String createdAt;
}
