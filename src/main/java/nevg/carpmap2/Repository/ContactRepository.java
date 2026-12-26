package nevg.carpmap2.Repository;

import nevg.carpmap2.Models.Entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.Optional;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {

    Page<Contact> findByDeleted(boolean deleted, Pageable pageable);
    long countByDeleted(boolean deleted);
    long countByDeletedFalseAndIsReadFalse();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Contact> findLockedById(Long id);
}
