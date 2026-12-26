package nevg.carpmap2.Repository;

import nevg.carpmap2.Models.Entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {

    @org.springframework.data.jpa.repository.Query("""
            select count(c) from Country c
            where (:id is null or c.id <> :id)
              and (lower(c.country) = lower(:name) or upper(c.countryCode) = upper(:code))
            """)
    long countConflicts(Long id, String name, String code);

    @org.springframework.data.jpa.repository.Query("""
            select c from Country c where exists (select r.id from Reservoir r where r.country = c)
            order by c.country
            """)
    java.util.List<Country> withReservoirs();

    Optional<Country> findByCountry(String country);
}

