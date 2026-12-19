package nevg.carpmap2.Models.DTO.Reservoirs;

public class ReservoirPostGalleryDTO {

    private String id;

    private Long idPic;

    private String imageDiskUrl;

    public ReservoirPostGalleryDTO() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getIdPic() {
        return idPic;
    }

    public void setIdPic(Long idPic) {
        this.idPic = idPic;
    }

    public String getImageDiskUrl() {
        return imageDiskUrl;
    }

    public void setImageDiskUrl(String imageDiskUrl) {
        this.imageDiskUrl = imageDiskUrl;
    }
}
