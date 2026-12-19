package nevg.carpmap2.Service;

import nevg.carpmap2.Models.DTO.Profile.ProfileAllDTO;
import nevg.carpmap2.Models.DTO.Users.ErrorRegister;
import nevg.carpmap2.Models.DTO.Users.RegisterDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UsersService {

    void addAdminIfNotExist();

    List<ErrorRegister> registerNewUser(RegisterDTO registerDTO);
}
