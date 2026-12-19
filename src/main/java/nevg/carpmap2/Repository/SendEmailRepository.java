package nevg.carpmap2.Repository;

import nevg.carpmap2.Models.Entity.SendEmail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SendEmailRepository extends JpaRepository<SendEmail, Long> {
}
