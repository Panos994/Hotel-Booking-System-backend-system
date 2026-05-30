package hotel.booking.system.demo.controller;

import hotel.booking.system.demo.dto.CreateUserRequestDTO;
import hotel.booking.system.demo.dto.CreateUserResponseDTO;
import hotel.booking.system.demo.entity.Role;
import hotel.booking.system.demo.entity.User;
import hotel.booking.system.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<CreateUserResponseDTO> register(@Valid @RequestBody CreateUserRequestDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(dto));
    }

    @PatchMapping("/{userId}/role")
    public ResponseEntity<Void> assignRole(@PathVariable UUID userId, @RequestParam Role role){
        userService.assignRole(userId, role);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<CreateUserResponseDTO> getUserByEmail(@RequestParam String email){
        User user = userService.findByEmail(email);
        return ResponseEntity.ok(CreateUserResponseDTO.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .build());
    }
}
