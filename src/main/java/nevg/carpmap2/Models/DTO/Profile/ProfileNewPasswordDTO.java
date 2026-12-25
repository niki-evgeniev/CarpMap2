package nevg.carpmap2.Models.DTO.Profile;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class ProfileNewPasswordDTO {

    private Long id;

    @NotEmpty(message = "Въведете парола.")
    @Size(min = 1, max = 50)
    private String currentPassword;

    @NotEmpty(message = "Въведете парола.")
    @Size(min = 5, max = 50, message = "Паролата трябва да съдържа между 5 и 50 знака.")
    private String newPassword;

    @NotEmpty(message = "Въведете парола.")
    @Size(min = 5, max = 50, message = "Паролата трябва да съдържа между 5 и 50 знака.")
    private String confirmNewPassword;

    public ProfileNewPasswordDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getConfirmNewPassword() {
        return confirmNewPassword;
    }

    public void setConfirmNewPassword(String confirmNewPassword) {
        this.confirmNewPassword = confirmNewPassword;
    }
}
