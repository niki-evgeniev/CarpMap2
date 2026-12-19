package nevg.carpmap2.AppConfiguration;

import nevg.carpmap2.Models.DTO.Profile.ProfileInfoDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirsEditDTO;
import nevg.carpmap2.Models.Entity.Reservoir;
import nevg.carpmap2.Models.Entity.User;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.web.reactive.function.client.WebClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class AppConfigurationTest {

    private final AppConfiguration appConfiguration = new AppConfiguration();

    @Test
    void modelMapper_ShouldCreateModelMapperBean() {
        ModelMapper result = appConfiguration.modelMapper();

        assertNotNull(result);
    }

    @Test
    void modelMapper_ShouldMapReservoirEditDtoCityToReservoirCity() {
        ModelMapper modelMapper = appConfiguration.modelMapper();
        ReservoirsEditDTO editDTO = new ReservoirsEditDTO();
        editDTO.setCity("Sofia");
        editDTO.setName("Lake");
        editDTO.setLatitude("42.1");
        editDTO.setLongitude("23.1");

        Reservoir result = modelMapper.map(editDTO, Reservoir.class);

        assertEquals("Sofia", result.getCity());
        assertEquals("Lake", result.getName());
        assertEquals("42.1", result.getLatitude());
        assertEquals("23.1", result.getLongitude());
    }

    @Test
    void modelMapper_ShouldConvertMissingUserProfileFieldsToNone() {
        ModelMapper modelMapper = appConfiguration.modelMapper();
        User user = new User();
        user.setUsername("testUser");
        user.setCity(null);
        user.setCountry("");
        user.setTeam(null);
        user.setPhoneNumber("");

        ProfileInfoDTO result = modelMapper.map(user, ProfileInfoDTO.class);

        assertEquals("testUser", result.getUsername());
        assertEquals("none", result.getCity());
        assertEquals("none", result.getCountry());
        assertEquals("none", result.getTeam());
        assertEquals("none", result.getPhone());
    }

    @Test
    void modelMapper_ShouldKeepExistingUserProfileFields() {
        ModelMapper modelMapper = appConfiguration.modelMapper();
        User user = new User();
        user.setCity("Plovdiv");
        user.setCountry("Bulgaria");
        user.setTeam("Carp Team");
        user.setPhoneNumber("0888123456");

        ProfileInfoDTO result = modelMapper.map(user, ProfileInfoDTO.class);

        assertEquals("Plovdiv", result.getCity());
        assertEquals("Bulgaria", result.getCountry());
        assertEquals("Carp Team", result.getTeam());
        assertEquals("0888123456", result.getPhone());
    }

    @Test
    void webClient_ShouldCreateWebClientBean() {
        WebClient result = appConfiguration.webClient();

        assertNotNull(result);
        assertSame(WebClient.class, result.getClass().getInterfaces()[0]);
    }
}
