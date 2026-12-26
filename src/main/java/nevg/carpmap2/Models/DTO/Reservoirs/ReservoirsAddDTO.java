package nevg.carpmap2.Models.DTO.Reservoirs;

import nevg.carpmap2.Models.Enums.ReservoirType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

public class ReservoirsAddDTO {

    @NotEmpty(message = "Reservoirs country must not be empty")
    @Size(min = 3, max = 80, message = "Country for Reservoirs length must be between 3 and 80 character!")
    private String country;


    @NotEmpty(message = "Reservoirs city must not be empty")
    @Size(min = 3, max = 40, message = "City for Reservoirs length must be between 3 and 20 character!")
    private String city;


    @NotEmpty(message = "Reservoirs name must not be empty")
    @Size(min = 3, max = 40, message = "Name for Reservoirs length must be between 3 and 40 character!")
    private String name;

    private String latitude;

    private String longitude;

    private String iFrameMap;

    @NotNull
    private ReservoirType reservoirType;


    @PastOrPresent
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @NotNull(message = "Date must not be empty")
    private LocalDateTime createDate;


    @NotEmpty(message = "Reservoirs information must not be empty")
    @Size(min = 3, max = 240, message = "information for Reservoirs length must be between 3 and 20 character!")
    private String information;


    @NotEmpty(message = "Reservoirs description must not be empty")
    @Size(min = 3, max = 5000, message = "Description for Reservoirs length must be between 3 and 20 character!")
    private String description;

    @NotEmpty(message = "Select at least 1 type of fish")
    private String[] fishName;

    private MultipartFile image;


    public ReservoirsAddDTO() {
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getiFrameMap() {
        return iFrameMap;
    }

    public void setiFrameMap(String iFrameMap) {
        this.iFrameMap = iFrameMap;
    }

    public ReservoirType getReservoirType() {
        return reservoirType;
    }

    public void setReservoirType(ReservoirType reservoirType) {
        this.reservoirType = reservoirType;
    }

    public LocalDateTime getCreateDate() {
        return createDate;
    }

    public void setCreateDate(LocalDateTime createDate) {
        this.createDate = createDate;
    }

    public String getInformation() {
        return information;
    }

    public void setInformation(String information) {
        this.information = information;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String[] getFishName() {
        return fishName;
    }

    public void setFishName(String[] fishName) {
        this.fishName = fishName;
    }

    public MultipartFile getImage() {
        return image;
    }

    public void setImage(MultipartFile image) {
        this.image = image;
    }
}
