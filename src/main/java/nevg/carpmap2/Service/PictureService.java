package nevg.carpmap2.Service;

import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirEditGalleryDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirPicturesDTO;
import nevg.carpmap2.Models.Entity.Reservoir;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PictureService {

    List<ReservoirPicturesDTO> getAllReservoirPicture(Long id);

    void saveImages(List<String> pictureLink, Reservoir addNewReservoirs);

    void deleteAllListOfPicture(Long reservoirId);

    List<ReservoirEditGalleryDTO> findAllPicture(Long id);

    List<ReservoirPicturesDTO> getAllReservoirPictureByName(String name);

    String uploadImages(Long id, List<MultipartFile> pictures);

    String deleteImage(Long id, Long idRes);
}
