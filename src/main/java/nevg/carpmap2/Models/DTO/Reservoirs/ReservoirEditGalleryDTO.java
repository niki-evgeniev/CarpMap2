package nevg.carpmap2.Models.DTO.Reservoirs;

public class ReservoirEditGalleryDTO {

    private Long id;

    private Long idPic;

    private String imageDiskUrl;

    public ReservoirEditGalleryDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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


