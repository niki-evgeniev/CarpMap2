package nevg.carpmap2.Models.DTO.Reservoirs;

import java.util.List;

public class EditGalleryDTO {

    Long id;

    List<ReservoirPostGalleryDTO> imageDiskUrl;

    public EditGalleryDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<ReservoirPostGalleryDTO> getImageDiskUrl() {
        return imageDiskUrl;
    }

    public void setImageDiskUrl(List<ReservoirPostGalleryDTO> imageDiskUrl) {
        this.imageDiskUrl = imageDiskUrl;
    }
}
