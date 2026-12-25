package nevg.carpmap2.Models.DTO.Profile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProfileEditDTO {

    private Long id;

    @NotBlank(message = "Полето е задължително.")
    @Size(max = 30, message = "Позволени са до 30 символа.")
    private String firstName;

    @NotBlank(message = "Полето е задължително.")
    @Size(max = 30, message = "Позволени са до 30 символа.")
    private String lastName;

    @Size(max = 240, message = "Позволени са до 240 символа.")
    private String about;

    @Size(max = 240, message = "Позволени са до 240 символа.")
    private String job;

    @Size(max = 50, message = "Позволени са до 50 символа.")
    private String team;

    @Size(max = 50, message = "Позволени са до 50 символа.")
    private String country;

    @Size(max = 50, message = "Позволени са до 50 символа.")
    private String city;

    @Size(max = 20, message = "Позволени са до 20 символа.")
    private String phoneNumber;

    @NotBlank(message = "Полето е задължително.")
    @Email(message = "Въведете валиден имейл.")
    @Size(max = 100, message = "Позволени са до 100 символа.")
    private String email;

    @Size(max = 200, message = "Позволени са до 200 символа.")
    private String facebook;

    @Size(max = 200, message = "Позволени са до 200 символа.")
    private String instagram;

    @Size(max = 200, message = "Позволени са до 200 символа.")
    private String linkedIn;

    @Size(max = 200, message = "Позволени са до 200 символа.")
    private String twitter;

    public ProfileEditDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAbout() {
        return about;
    }

    public void setAbout(String about) {
        this.about = about;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFacebook() {
        return facebook;
    }

    public void setFacebook(String facebook) {
        this.facebook = facebook;
    }

    public String getInstagram() {
        return instagram;
    }

    public void setInstagram(String instagram) {
        this.instagram = instagram;
    }

    public String getLinkedIn() {
        return linkedIn;
    }

    public void setLinkedIn(String linkedIn) {
        this.linkedIn = linkedIn;
    }

    public String getTwitter() {
        return twitter;
    }

    public void setTwitter(String twitter) {
        this.twitter = twitter;
    }
}
