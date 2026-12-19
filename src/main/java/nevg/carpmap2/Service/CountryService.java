package nevg.carpmap2.Service;

import nevg.carpmap2.Models.DTO.Reservoirs.CountryDTO;

import java.util.List;

public interface CountryService {

    void addFirstCountry();

    List<CountryDTO> getAllCountry();
}
