package nevg.carpmap2.Repository;

import nevg.carpmap2.Models.Entity.Picture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PictureRepository extends JpaRepository<Picture, Long> {

    List<Picture> findAllByReservoirId(Long id);

    List<Picture> findAllByReservoirIdAndLoadFromDisk(Long id, boolean load);
}
