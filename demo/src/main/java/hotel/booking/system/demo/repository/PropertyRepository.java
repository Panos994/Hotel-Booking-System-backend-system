package hotel.booking.system.demo.repository;

import hotel.booking.system.demo.entity.Property;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PropertyRepository extends JpaRepository<Property, UUID> {
    Page<Property> findByOwner_Id(UUID ownerId, Pageable pageable);
    List<Property> findByLocationIgnoreCase(String location);


    @Lock(LockModeType.OPTIMISTIC)
    @Query("SELECT p FROM Property p WHERE p.id = :id")
    Optional<Property> findByIdWithLock(UUID id);

}
