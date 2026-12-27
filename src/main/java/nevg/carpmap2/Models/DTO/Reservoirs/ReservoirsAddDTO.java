package nevg.carpmap2.Models.DTO.Reservoirs;

import nevg.carpmap2.Models.Enums.ReservoirType;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.net.URI;

public class ReservoirsAddDTO {

    @NotBlank(message = "Изберете държава.")
    @Size(min = 3, max = 80, message = "Името на държавата трябва да е между 3 и 80 знака.")
    private String country;

    @NotBlank(message = "Въведете населено място.")
    @Size(min = 3, max = 40, message = "Населеното място трябва да е между 3 и 40 знака.")
    private String city;

    @NotBlank(message = "Въведете име на водоема.")
    @Size(min = 3, max = 40, message = "Името трябва да е между 3 и 40 знака.")
    @Pattern(regexp = "[\\p{L}\\p{N}][\\p{L}\\p{N} .()’'–-]*", message = "Започнете с буква или цифра и използвайте само букви, цифри, интервали, точки, скоби, тирета и апострофи.")
    private String name;

    @Pattern(regexp = "(?:[+-]?(?:[0-8]?\\d(?:\\.\\d+)?|90(?:\\.0+)?))?", message = "Въведете число от −90 до 90.")
    @Size(max = 32, message = "Съкратете координатата до 32 знака.")
    private String latitude;

    @Pattern(regexp = "(?:[+-]?(?:(?:1[0-7]\\d|\\d{1,2})(?:\\.\\d+)?|180(?:\\.0+)?))?", message = "Въведете число от −180 до 180.")
    @Size(max = 32, message = "Съкратете координатата до 32 знака.")
    private String longitude;

    private String iFrameMap;

    public boolean hasValidMapUrl() {
        if (iFrameMap == null || iFrameMap.isEmpty()) return true;
        try {
            URI uri = URI.create(iFrameMap);
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    @NotNull(message = "Изберете тип водоем.")
    private ReservoirType reservoirType;

    @PastOrPresent(message = "Датата и часът не могат да бъдат в бъдещето.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @NotNull(message = "Въведете дата и час.")
    private LocalDateTime createDate;

    @NotBlank(message = "Въведете кратка информация.")
    @Size(min = 3, max = 240, message = "Кратката информация трябва да е между 3 и 240 знака.")
    private String information;

    @NotBlank(message = "Въведете описание.")
    @Size(min = 3, max = 5000, message = "Описанието трябва да е между 3 и 5000 знака.")
    private String description;

    @NotEmpty(message = "Изберете поне един вид риба.")
    private String[] fishName;

    private MultipartFile image;


    public ReservoirsAddDTO() {
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country == null ? null : country.strip();
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city == null ? null : city.strip();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.strip();
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude == null ? null : latitude.strip().replace(',', '.');
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude == null ? null : longitude.strip().replace(',', '.');
    }

    public String getiFrameMap() {
        return iFrameMap;
    }

    public void setiFrameMap(String iFrameMap) {
        this.iFrameMap = iFrameMap == null ? null : iFrameMap.strip();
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
        this.information = information == null ? null : information.strip();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? null : description.strip();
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
