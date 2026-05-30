package hotel.booking.system.demo.service;

import hotel.booking.system.demo.dto.CreateUserRequestDTO;
import hotel.booking.system.demo.dto.CreateUserResponseDTO;
import hotel.booking.system.demo.entity.Role;
import hotel.booking.system.demo.entity.User;
import hotel.booking.system.demo.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public CreateUserResponseDTO createUser(CreateUserRequestDTO dto) {
        User user = new User();
        if(userRepository.existsByEmail(dto.getEmail())){
            throw new IllegalArgumentException("Email is already in use: " + dto.getEmail());
        }
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(Role.ROLE_USER);
        userRepository.save(user);

        return CreateUserResponseDTO.builder()
                .userId(user.getId())
                .role(user.getRole())
                .email(user.getEmail())
                .build();
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));
    }


    @PreAuthorize("hasRole('ADMIN')")
    public void assignRole(UUID userId, Role newRole) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
        user.setRole(newRole);
    }
}
