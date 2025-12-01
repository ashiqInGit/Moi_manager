package model.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class User {
    @JsonProperty("user_id")
    private Long userId;
    private String name;
    private int role;
    private String email;
    private String phone;
    @JsonProperty("role_formatted")
    private String roleFormatted;
}
