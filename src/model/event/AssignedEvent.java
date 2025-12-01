package model.event;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignedEvent {
    private Long userId;
    private Long eventId;
    private String assignedAt;
}
