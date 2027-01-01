package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.Entity.Country;
import nevg.carpmap2.Repository.CountryRepository;
import nevg.carpmap2.Service.LlmsService;
import nevg.carpmap2.Service.PublicPageCatalog.Page;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class LlmsControllerTest {
    private Page page(String path) {
        return new Page(path, LocalDate.now(), false, 1);
    }

    @Test
    void servesUtf8FromMemoryAndReplacesTheSnapshotOnRefresh() throws Exception {
        var countries = mock(CountryRepository.class);
        var country = new Country();
        country.setCountry("Румъния");
        country.setCountryCode("RO");
        when(countries.withReservoirs()).thenReturn(List.of(country));
        var llms = new LlmsService(countries);
        var mvc = MockMvcBuilders.standaloneSetup(new LlmsController(llms)).build();
        mvc.perform(get("/llms.txt")).andExpect(status().isServiceUnavailable());
        llms.refresh(List.of(page("/reservoirs/iskar"), page("/reservoirs/dospat"),
                page("/reservoirs/reservoirsByType/reservoirs"), page("/fish-list-type/fishing-type"),
                page("/fish-list-type/sharan"), page("/fish-list-type/som")));
        for (int i = 0; i < 2; i++) {
            mvc.perform(get("/llms.txt")).andExpect(status().isOk())
                    .andExpect(content().contentType("text/plain;charset=UTF-8"))
                    .andExpect(content().string(allOf(startsWith("# CarpMap.bg"), containsString("Румъния"),
                            containsString("?country=RO"), containsString("?country=ALL"),
                            containsString("2 водоема"), containsString("2 вида риби"),
                            containsString("/reservoirs/iskar)"), containsString("/fish-list-type/sharan)"),
                            not(containsString("/reservoirs/batak")), not(containsString("{{")))));
        }
        verify(countries, times(1)).withReservoirs();
        llms.refresh(List.of(page("/reservoirs/batak")));
        mvc.perform(get("/llms.txt")).andExpect(content().string(allOf(
                containsString("/reservoirs/batak)"), not(containsString("/reservoirs/iskar)")))));
    }
}
