package nevg.carpmap2.Repository;

import nevg.carpmap2.Models.Entity.FishList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FishListRepository extends JpaRepository<FishList, Long> {

    Optional<FishList> findByName(String name);

    Optional<FishList> findByUrlName(String urlName);

    Page<FishList> findAllByNameContaining(String name, Pageable pageable);

    Page<FishList> findAllByUrlNameContaining(String name, Pageable pageable);


    @Modifying
    @Query("UPDATE FishList f SET f.countVisitors = f.countVisitors + 1 WHERE f.urlName = :urlName")
    int incrementCountVisitors(@Param("urlName") String urlName);
}
