package nevg.carpmap2.Repository;

import nevg.carpmap2.Models.DTO.ReservoirRepositoryDTO;
import nevg.carpmap2.Models.Entity.Reservoir;
import nevg.carpmap2.Models.Enums.ReservoirType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ReservoirRepository extends JpaRepository<Reservoir, Long> {

    interface SitemapEntry {
        String getUrlName();
        ReservoirType getReservoirType();
        LocalDateTime getModifiedDate();
        LocalDateTime getCreateDate();
    }

    List<SitemapEntry> findAllProjectedBy();

    @Query("""
            select r from Reservoir r left join r.country c
            where (:code is null or c.countryCode = :code)
              and (:kind is null or r.reservoirType = :kind)
              and (:term = '' or locate(lower(:term), lower(r.name)) > 0
                   or locate(lower(:term), lower(r.urlName)) > 0)
            """)
    Page<Reservoir> catalog(String code, ReservoirType kind, String term, Pageable pageable);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reservoir r where r.id = :id")
    Optional<Reservoir> findForEdit(Long id);

    @Query("select count(r) from Reservoir r where r.id <> :id and (r.mainUrlFromDisk in :paths or r.mainUrlImage in :paths)")
    long countOtherImageUses(Long id, List<String> paths);

    Optional<Reservoir> findByName(String name);

    Optional<Reservoir> findByUrlName(String name);

    Page<Reservoir> findAllByName(String name, Pageable pageable);

    Page<Reservoir> findAllByNameContaining(String name, Pageable pageable);

    Page<Reservoir> findAllByUrlNameContaining(String name, Pageable pageable);

    Page<Reservoir> findAllByReservoirType(ReservoirType reservoirType, Pageable pageable);

    @Query("SELECT r.mainUrlImage FROM Reservoir r")
    List<String> findAllMainUrlImages();

    @Query("SELECT new nevg.carpmap2.Models.DTO.ReservoirRepositoryDTO(r.name, r.mainUrlImage, r.urlName) FROM Reservoir r" )
    List<ReservoirRepositoryDTO> findAllNameAndImageUrl();

    Optional<Reservoir> findFirstBy();

    @Query("SELECT new nevg.carpmap2.Models.DTO.ReservoirRepositoryDTO(r.name, r.mainUrlFromDisk, r.urlName) FROM Reservoir r" )
    List<ReservoirRepositoryDTO> findAllNameAndImageUrlFromDisk();

}

