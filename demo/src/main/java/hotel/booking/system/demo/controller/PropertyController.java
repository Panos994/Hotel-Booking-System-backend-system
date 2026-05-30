package hotel.booking.system.demo.controller;

import hotel.booking.system.demo.dto.CreatePropertyRequestDTO;
import hotel.booking.system.demo.dto.CreatePropertyResponseDTO;
import hotel.booking.system.demo.dto.PageResponseDTO;
import hotel.booking.system.demo.entity.Property;
import hotel.booking.system.demo.security.CustomUserDetails;
import hotel.booking.system.demo.service.PropertyService;
import hotel.booking.system.demo.utils.PageMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {
    private final PropertyService propertyService;

    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @PostMapping
    public ResponseEntity<CreatePropertyResponseDTO> createProperty(@RequestBody CreatePropertyRequestDTO dto, @AuthenticationPrincipal CustomUserDetails user){
        return ResponseEntity.status(HttpStatus.CREATED).body(propertyService.createProperty(dto, user.getUser().getId()));
    }

    @GetMapping("/my")
    public ResponseEntity<PageResponseDTO<CreatePropertyResponseDTO>> getPropertyByOwner(@AuthenticationPrincipal CustomUserDetails user, Pageable pageable){
        Page<CreatePropertyResponseDTO> page = propertyService.getByOwner(user.getUser().getId(), pageable).map(this::mapToResponse);
        PageResponseDTO<CreatePropertyResponseDTO> res = PageMapper.toResponse(page);
        return ResponseEntity.ok().body(res);
    }

    private CreatePropertyResponseDTO mapToResponse(Property property) {
        return CreatePropertyResponseDTO.builder()
                .ownerId(property.getOwner().getId())
                .name(property.getName())
                .location(property.getLocation())
                .pricePerNight(property.getPricePerNight())
                .build();
    }
}
