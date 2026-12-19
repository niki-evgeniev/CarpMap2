package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Reservoirs.CountryDTO;
import nevg.carpmap2.Models.Entity.Country;
import nevg.carpmap2.Repository.CountryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CountryServiceImplTest {

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private CountryServiceImpl countryService;

    @BeforeEach
    void setUp() {
        countryService = new CountryServiceImpl(countryRepository, modelMapper);
    }

    @Test
    void testAddFirstCountry_WhenNoCountriesExist() {
        when(countryRepository.count()).thenReturn(0L);

        countryService.addFirstCountry();

        verify(countryRepository, times(2)).save(any(Country.class));
    }

    @Test
    void testAddFirstCountry_ShouldSaveDefaultCountries_WhenNoCountriesExist() {
        when(countryRepository.count()).thenReturn(0L);
        ArgumentCaptor<Country> countryCaptor = ArgumentCaptor.forClass(Country.class);

        countryService.addFirstCountry();

        verify(countryRepository, times(2)).save(countryCaptor.capture());
        List<Country> savedCountries = countryCaptor.getAllValues();

        assertEquals("Bulgaria", savedCountries.get(0).getCountry());
        assertEquals("BG", savedCountries.get(0).getCountryCode());
        assertEquals("Germany", savedCountries.get(1).getCountry());
        assertEquals("GN", savedCountries.get(1).getCountryCode());
    }

    @Test
    void testAddFirstCountry_WhenCountriesExist() {
        when(countryRepository.count()).thenReturn(1L);

        countryService.addFirstCountry();

        verify(countryRepository, never()).save(any(Country.class));
    }

    @Test
    void testGetAllCountry() {
        Country country1 = new Country();
        country1.setCountry("Bulgaria");
        country1.setCountryCode("BG");

        Country country2 = new Country();
        country2.setCountry("Germany");
        country2.setCountryCode("GN");

        List<Country> countryList = Arrays.asList(country1, country2);
        when(countryRepository.findAll()).thenReturn(countryList);

        CountryDTO countryDTO1 = new CountryDTO();
        countryDTO1.setCountry("Bulgaria");

        CountryDTO countryDTO2 = new CountryDTO();
        countryDTO2.setCountry("Germany");

        when(modelMapper.map(country1, CountryDTO.class)).thenReturn(countryDTO1);
        when(modelMapper.map(country2, CountryDTO.class)).thenReturn(countryDTO2);

        List<CountryDTO> result = countryService.getAllCountry();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Bulgaria", result.get(0).getCountry());

        verify(countryRepository, times(1)).findAll();
        verify(modelMapper, times(2)).map(any(Country.class), eq(CountryDTO.class));
    }

    @Test
    void testGetAllCountry_ShouldReturnEmptyList_WhenNoCountriesExist() {
        when(countryRepository.findAll()).thenReturn(List.of());

        List<CountryDTO> result = countryService.getAllCountry();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(countryRepository).findAll();
        verify(modelMapper, never()).map(any(Country.class), eq(CountryDTO.class));
    }
}
