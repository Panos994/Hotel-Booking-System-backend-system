package hotel.booking.system.demo.dto;

import hotel.booking.system.demo.entity.Role;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUserResponseDTO {
    private UUID userId;
    private String email;
    private Role role;
}
