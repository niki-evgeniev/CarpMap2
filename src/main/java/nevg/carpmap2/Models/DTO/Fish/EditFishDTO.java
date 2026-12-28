package nevg.carpmap2.Models.DTO.Fish;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public record EditFishDTO(
        @NotBlank(message = "Въведете име на рибата.")
        @Size(min = 3, max = 50, message = "Името трябва да е между 3 и 50 знака.") String name,
        @Size(max = 255, message = "Латинското име може да съдържа до 255 знака.") String latinName,
        @NotBlank(message = "Въведете описание.")
        @Size(min = 3, max = 3000, message = "Описанието трябва да е между 3 и 3000 знака.") String description,
        MultipartFile mainImage) {
    public EditFishDTO {
        name = name == null ? "" : name.strip();
        latinName = latinName == null ? "" : latinName.strip();
        description = description == null ? "" : description.strip();
    }
}
