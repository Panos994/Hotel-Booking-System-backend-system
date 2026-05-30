package hotel.booking.system.demo.service;

import hotel.booking.system.demo.dto.CreatePropertyRequestDTO;
import hotel.booking.system.demo.dto.CreatePropertyResponseDTO;
import hotel.booking.system.demo.entity.Property;
import hotel.booking.system.demo.entity.User;
import hotel.booking.system.demo.repository.PropertyRepository;
import hotel.booking.system.demo.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PropertyService {
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;

    public PropertyService(PropertyRepository propertyRepository, UserRepository userRepository) {
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
    }
    @Transactional
    public CreatePropertyResponseDTO createProperty(CreatePropertyRequestDTO dto, UUID userId){
        Property property = new Property();
        User owner = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
        property.setName(dto.getName());
        property.setOwner(owner);
        property.setLocation(dto.getLocation());
        property.setPricePerNight(dto.getPricePerNight());
        propertyRepository.save(property);
        return CreatePropertyResponseDTO.builder()
                .ownerId(property.getOwner().getId())
                .name(property.getName())
                .location(property.getLocation())
                .pricePerNight(property.getPricePerNight())
                .build();
    }

    public Page<Property> getByOwner(UUID ownerId, Pageable pageable){
        return propertyRepository.findByOwner_Id(ownerId, pageable);
    }
}
