package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Reservoirs.CountryDTO;
import nevg.carpmap2.Models.Entity.Country;
import nevg.carpmap2.Repository.CountryRepository;
import nevg.carpmap2.Service.CountryService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static nevg.carpmap2.Cammon.SuccessfulMessages.*;

@Service
public class CountryServiceImpl implements CountryService {

    private final CountryRepository countryRepository;
    private final ModelMapper modelMapper;

    public CountryServiceImpl(CountryRepository countryRepository, ModelMapper modelMapper) {
        this.countryRepository = countryRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public void addFirstCountry() {
        if (countryRepository.count() == 0) {
            Country bulgariaCountry = new Country();
            bulgariaCountry.setCountry("Bulgaria");
            bulgariaCountry.setCountryCode("BG");
            countryRepository.save(bulgariaCountry);
            System.out.printf(SUCCESSFUL_REGISTER_COUNTRY,
                    bulgariaCountry.getCountry(), bulgariaCountry.getCountryCode());
            Country germanyCountry = new Country();
            germanyCountry.setCountry("Germany");
            germanyCountry.setCountryCode("GN");
            countryRepository.save(germanyCountry);
            System.out.printf(SUCCESSFUL_REGISTER_COUNTRY,
                    germanyCountry.getCountry(), germanyCountry.getCountryCode());
        }
    }

    @Override
    public List<CountryDTO> getAllCountry() {
        List<Country> all = countryRepository.findAll();
        List<CountryDTO> allCountryDTO = new ArrayList<>();

        for (Country country : all) {
            CountryDTO map = modelMapper.map(country, CountryDTO.class);
            allCountryDTO.add(map);
        }
        return allCountryDTO;
    }
}
