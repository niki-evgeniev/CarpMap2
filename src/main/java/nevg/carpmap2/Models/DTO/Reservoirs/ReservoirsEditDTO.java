package nevg.carpmap2.Models.DTO.Reservoirs;

import nevg.carpmap2.Models.Enums.ReservoirType;
import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

public class ReservoirsEditDTO {
    private Long id;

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

    public static boolean validLink(String iFrameMap) {
        if (iFrameMap == null || iFrameMap.isEmpty()) return true;
        try {
            URI uri = URI.create(iFrameMap);
            return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme())) && uri.getHost() != null && uri.getUserInfo() == null;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    @NotNull(message = "Изберете тип водоем.")
    private ReservoirType reservoirType;

    @NotBlank(message = "Въведете кратка информация.")
    @Size(min = 3, max = 240, message = "Кратката информация трябва да е между 3 и 240 знака.")
    private String information;

    @NotBlank(message = "Въведете описание.")
    @Size(min = 3, max = 5000, message = "Описанието трябва да е между 3 и 5000 знака.")
    private String description;

    @NotEmpty(message = "Изберете поне един вид риба.")
    private List<String> fishName;

    @Size(max = 60, message = "Телефонът може да съдържа до 60 знака.")
    @Pattern(regexp = "[0-9+() /,.-]*", message = "Въведете телефонен номер с цифри и разделители.")
    private String phone;

    @Size(max = 255, message = "Адресът може да съдържа до 255 знака.")
    private String facebookGroup;

    private Integer elevationMeters;
    private MultipartFile mainImage;
    private String mainUrlImage;
    private String mainUrlFromDisk;
    private String urlName;
    private LocalDateTime createDate;
    private LocalDateTime modifiedDate;

    public MultipartFile getMainImage() {
        return mainImage;
    }

    public void setMainImage(MultipartFile mainImage) {
        this.mainImage = mainImage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getMainUrlImage() {
        return mainUrlImage;
    }

    public void setMainUrlImage(String mainUrlImage) {
        this.mainUrlImage = mainUrlImage;
    }

    public String getMainUrlFromDisk() {
        return mainUrlFromDisk;
    }

    public void setMainUrlFromDisk(String mainUrlFromDisk) {
        this.mainUrlFromDisk = mainUrlFromDisk;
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

    public LocalDateTime getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(LocalDateTime modifiedDate) {
        this.modifiedDate = modifiedDate;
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

    public List<String> getFishName() {
        return fishName;
    }

    public void setFishName(List<String> fishName) {
        this.fishName = fishName;
    }

    public String getUrlName() {
        return urlName;
    }

    public void setUrlName(String urlName) {
        this.urlName = urlName;
    }

    public String getFacebookGroup() {
        return facebookGroup;
    }

    public void setFacebookGroup(String facebookGroup) {
        this.facebookGroup = facebookGroup == null ? null : facebookGroup.strip();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone == null ? null : phone.strip();
    }

    public Integer getElevationMeters() {
        return elevationMeters;
    }

    public void setElevationMeters(Integer elevationMeters) {
        this.elevationMeters = elevationMeters;
    }
}
