package nevg.carpmap2.Repository;

import nevg.carpmap2.Models.Entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {

    long countAllByIsReadFalse();
}
