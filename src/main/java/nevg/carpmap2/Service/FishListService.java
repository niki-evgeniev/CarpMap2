package nevg.carpmap2.Service;

import nevg.carpmap2.Models.DTO.Fish.AddFishDTO;
import nevg.carpmap2.Models.DTO.Fish.FishDetailsDTO;
import nevg.carpmap2.Models.DTO.Fish.FishListAllDTO;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;

public interface FishListService {

    boolean checkName(String fishName);

    void addFishList(AddFishDTO addFishDTO, UserDetails userDetails);

    Page<FishListAllDTO> getAll(Pageable pageable);

    FishDetailsDTO getFishListDetails(String urlName);

    void deleteFishListDetails(String urlName);

    Page<FishListAllDTO> searchFish(String fishType, Pageable pageable);
}
