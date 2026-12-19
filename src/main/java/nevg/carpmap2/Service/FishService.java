package nevg.carpmap2.Service;

import nevg.carpmap2.Models.DTO.Fish.FishListAllDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.FishNameDTO;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.data.domain.Page;

import java.util.List;

public interface FishService {

    void addFishType();

    List<FishNameDTO> getAllFishName();

    List<FishNameDTO> getNonExistingFishType(List<String> fishName);

}
