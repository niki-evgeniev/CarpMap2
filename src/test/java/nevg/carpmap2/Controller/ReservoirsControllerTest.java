package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.DiagramInfoDTO;
import nevg.carpmap2.Models.DTO.InfoReservoirDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.CountryDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.FishNameDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirIDDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirPicturesDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirsAddDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirsDetailsDTO;
import nevg.carpmap2.Models.DTO.SearchDTO;
import nevg.carpmap2.Service.CountryService;
import nevg.carpmap2.Service.FishService;
import nevg.carpmap2.Service.InformationService;
import nevg.carpmap2.Service.IpAddressService;
import nevg.carpmap2.Service.PictureService;
import nevg.carpmap2.Service.ReservoirsService;
import nevg.carpmap2.Utility.GetReservoirView;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;
import org.springframework.web.servlet.ModelAndView;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservoirsControllerTest {

    @Mock
    private CountryService countryService;

    @Mock
    private ReservoirsService reservoirsService;

    @Mock
    private FishService fishService;

    @Mock
    private PictureService pictureService;

    @Mock
    private GetReservoirView getReservoirView;

    @Mock
    private IpAddressService ipAddressService;

    @Mock
    private InformationService informationService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private ReservoirsController reservoirsController;

    @Test
    void reservoirsByType_ShouldRedirectToAllReservoirs_WhenTypeIsAll() {
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");

        ModelAndView result = reservoirsController.reservoirsByType(Pageable.unpaged(), "ALL", request);

        assertEquals("redirect:/reservoirs/reservoirsByType/reservoirs", result.getViewName());
        assertEquals(HttpStatus.MOVED_PERMANENTLY, result.getStatus());
        verify(ipAddressService).checkIpAddressAndAddToDB("127.0.0.1");
        verify(getReservoirView, never()).getReservoirs("ALL", Pageable.unpaged(), request);
    }

    @Test
    void reservoirsByType_ShouldDelegateToGetReservoirView_WhenTypeIsNotSpecial() {
        ModelAndView expected = new ModelAndView("reservoirs");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(getReservoirView.getReservoirs("reservoirs", Pageable.unpaged(), request)).thenReturn(expected);

        ModelAndView result = reservoirsController.reservoirsByType(Pageable.unpaged(), "reservoirs", request);

        assertSame(expected, result);
        verify(ipAddressService).checkIpAddressAndAddToDB("127.0.0.1");
        verify(getReservoirView).getReservoirs("reservoirs", Pageable.unpaged(), request);
    }

    @Test
    void reservoirsAddGet_ShouldReturnReservoirsAddViewWithCountriesAndFishNames() {
        List<CountryDTO> countries = List.of(new CountryDTO());
        List<FishNameDTO> fishNames = List.of(new FishNameDTO());
        when(countryService.getAllCountry()).thenReturn(countries);
        when(fishService.getAllFishName()).thenReturn(fishNames);

        ModelAndView result = reservoirsController.reservoirsAdd();

        assertEquals("reservoirsAdd", result.getViewName());
        assertSame(countries, result.getModel().get("allCountry"));
        assertSame(fishNames, result.getModel().get("fishNames"));
    }

    @Test
    void reservoirsAddPost_ShouldRedirectHome_WhenValidAndReservoirIsAdded() {
        ReservoirsAddDTO addDTO = new ReservoirsAddDTO();
        addDTO.setName("Test Reservoir");
        when(reservoirsService.checkNameExisting("Test Reservoir")).thenReturn(false);
        var bindingResult = new BeanPropertyBindingResult(addDTO, "reservoirsAddDTO");
        addDTO.setCountry("България");
        addDTO.setFishName(new String[]{"Шаран"});
        CountryDTO country = new CountryDTO();
        country.setCountry("България");
        FishNameDTO carp = new FishNameDTO();
        carp.setFishName("Шаран");
        when(countryService.getAllCountry()).thenReturn(List.of(country));
        when(fishService.getAllFishName()).thenReturn(List.of(carp));
        when(reservoirsService.addReservoirs(addDTO, userDetails)).thenReturn(true);

        var redirect = new RedirectAttributesModelMap();
        ModelAndView result = reservoirsController.reservoirsAdd(addDTO, bindingResult, userDetails, redirect);

        assertEquals("redirect:/", result.getViewName());
        assertEquals("Водоемът „Test Reservoir“ е добавен успешно.", redirect.getFlashAttributes().get("reservoirNotice"));
        verify(reservoirsService).addReservoirs(addDTO, userDetails);
    }

    @Test
    void reservoirsAddPost_ShouldReturnForm_WhenReservoirNameExists() {
        ReservoirsAddDTO addDTO = new ReservoirsAddDTO();
        addDTO.setName("Existing Reservoir");
        CountryDTO country = new CountryDTO();
        country.setCountry("България");
        List<CountryDTO> countries = List.of(country);
        FishNameDTO carp = new FishNameDTO();
        carp.setFishName("Шаран");
        List<FishNameDTO> fishNames = List.of(carp);
        when(reservoirsService.checkNameExisting("Existing Reservoir")).thenReturn(true);
        var bindingResult = new BeanPropertyBindingResult(addDTO, "reservoirsAddDTO");
        addDTO.setCountry("България");
        addDTO.setFishName(new String[]{"Шаран"});
        when(countryService.getAllCountry()).thenReturn(countries);
        when(fishService.getAllFishName()).thenReturn(fishNames);

        var redirect = new RedirectAttributesModelMap();
        ModelAndView result = reservoirsController.reservoirsAdd(addDTO, bindingResult, userDetails, redirect);

        assertEquals("reservoirsAdd", result.getViewName());
        assertEquals("duplicate", bindingResult.getFieldError("name").getCode());
        assertSame(countries, result.getModel().get("allCountry"));
        assertSame(fishNames, result.getModel().get("fishNames"));
        verify(reservoirsService, never()).addReservoirs(addDTO, userDetails);
    }

    @Test
    void skipsWaterRequestsForUnlistedReservoirsEvenWhenChangingPeriod() {
        var details = new ReservoirsDetailsDTO();
        details.setName("Hermes Periș");
        when(reservoirsService.getDetailsByUrlName("hermes")).thenReturn(details);

        var page = reservoirsController.details("hermes", request, 3, false);
        assertSame(details, page.getModel().get("details"));
        verify(pictureService).getAllReservoirPictureByName("Hermes Periș");
        reservoirsController.details("hermes", request, 12, true);
        org.mockito.Mockito.verifyNoInteractions(informationService);
    }

    @Test
    void usesOriginalApiSpellingOnlyForWaterRequests() {
        var details = new ReservoirsDetailsDTO();
        details.setName("Цанков Камък");
        when(reservoirsService.getDetailsByUrlName("tsankov")).thenReturn(details);

        reservoirsController.details("tsankov", request, 6, false);
        verify(informationService).getDiagramInformation("Цанков камък", 6);
        verify(informationService).getInfoReservoir("Цанков камък");
        verify(pictureService).getAllReservoirPictureByName("Цанков Камък");
    }

    @Test
    void details_ShouldReturnDetailsViewWithPicturesInfoAndDiagramModel_WhenReservoirExists() {
        ReservoirsDetailsDTO detailsDTO = new ReservoirsDetailsDTO();
        detailsDTO.setName("Искър");
        List<ReservoirPicturesDTO> pictures = List.of(new ReservoirPicturesDTO());
        InfoReservoirDTO info = new InfoReservoirDTO();
        DiagramInfoDTO firstDiagram = createDiagram(LocalDate.of(2026, 6, 1), 10.0, 20.0);
        DiagramInfoDTO secondDiagram = createDiagram(LocalDate.of(2026, 6, 2), 50.0, 80.0);
        List<DiagramInfoDTO> diagram = List.of(firstDiagram, secondDiagram);

        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(reservoirsService.getDetailsByUrlName("test-reservoir")).thenReturn(detailsDTO);
        when(pictureService.getAllReservoirPictureByName("Искър")).thenReturn(pictures);
        when(informationService.getInfoReservoir("Искър")).thenReturn(info);
        when(informationService.getDiagramInformation("Искър", 3)).thenReturn(diagram);

        ModelAndView result = reservoirsController.details("test-reservoir", request, 3, false);

        assertEquals("reservoirsDetailsNew", result.getViewName());
        assertSame(detailsDTO, result.getModel().get("details"));
        assertSame(pictures, result.getModel().get("pictures"));
        assertSame(info, result.getModel().get("info"));
        assertSame(diagram, result.getModel().get("diagramInfo"));
        assertEquals(List.of("01.06.26", "02.06.26"), result.getModel().get("labels"));
        assertEquals("Искър", result.getModel().get("name"));
        assertTrue(result.getModel().containsKey("pointsTotal"));
        assertTrue(result.getModel().containsKey("pointsUseful"));
        verify(ipAddressService).checkIpAddressAndAddToDB("127.0.0.1");
    }

    @Test
    void details_ShouldRenderTheSelectedPeriodAndItsPointsInTheDiagramFragment() {
        ReservoirsDetailsDTO details = new ReservoirsDetailsDTO();
        details.setName("Искър");
        when(reservoirsService.getDetailsByUrlName("test-reservoir")).thenReturn(details);
        when(informationService.getDiagramInformation("Искър", 16)).thenReturn(List.of(
                createDiagram(LocalDate.of(2026, 1, 13), 50.0, 60.0),
                createDiagram(LocalDate.of(2026, 12, 14), 70.0, 80.0)));

        ModelAndView result = reservoirsController.details("test-reservoir", request, 16, true);
        assertEquals("reservoirsDetailsNew :: waterLevelDiagram", result.getViewName());
        verify(pictureService, never()).getAllReservoirPictureByName("Искър");
        verify(informationService, never()).getInfoReservoir("Искър");

        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        MockServletContext servletContext = new MockServletContext();
        JakartaServletWebApplication web = JakartaServletWebApplication.buildApplication(servletContext);
        WebContext context = new WebContext(
                web.buildExchange(new MockHttpServletRequest(servletContext), new MockHttpServletResponse()),
                Locale.forLanguageTag("bg"), result.getModel());
        String html = engine.process("reservoirsDetailsNew", Set.of("waterLevelDiagram"), context);

        assertTrue(html.contains("?months=3#water-level-diagram"));
        assertTrue(html.contains("?months=6#water-level-diagram"));
        assertTrue(html.contains("?months=12#water-level-diagram"));
        assertTrue(html.contains("?months=16#water-level-diagram\" aria-current=\"true\""));
        assertTrue(html.contains("13.01.26"));
        assertTrue(html.contains("14.12.26"));
    }

    @Test
    void details_ShouldRenderNewTemplateWithAndWithoutWaterData() {
        ReservoirsDetailsDTO details = new ReservoirsDetailsDTO();
        details.setName("Искър");
        details.setUrlName("test-reservoir");
        details.setReservoirType(nevg.carpmap2.Models.Enums.ReservoirType.СВОБОДЕН);
        details.setFishNames("Шаран, Амур");
        details.setUrlImage("/images/reservoir.jpg");
        details.setElevationMeters(220);
        details.setId(1L);

        InfoReservoirDTO info = new InfoReservoirDTO();
        info.setFillPercentage("61.44");
        info.setVolumePercentage("24.5");
        info.setTotalVolume("205.569");
        info.setAllAvailableVolume("126.31");
        info.setAvailableVolume("106.306");
        info.setMinimumFlowVolume("20.0");
        info.setAddedDate(LocalDate.of(2026, 12, 18));

        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(reservoirsService.getDetailsByUrlName("test-reservoir")).thenReturn(details);
        when(pictureService.getAllReservoirPictureByName("Искър")).thenReturn(List.of());
        when(informationService.getInfoReservoir("Искър")).thenReturn(info, (InfoReservoirDTO) null);
        when(informationService.getDiagramInformation("Искър", 3)).thenReturn(List.of());

        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        MockServletContext servletContext = new MockServletContext();
        JakartaServletWebApplication web = JakartaServletWebApplication.buildApplication(servletContext);

        ModelAndView result = reservoirsController.details("test-reservoir", request, 3, false);
        WebContext context = new WebContext(
                web.buildExchange(new MockHttpServletRequest(servletContext), new MockHttpServletResponse()),
                Locale.forLanguageTag("bg"), result.getModel());
        String html = engine.process(result.getViewName(), context);

        assertTrue(html.contains("reservoirsDetailsNew.css"));
        assertTrue(html.contains("value=\"61.44\""));
        assertTrue(html.contains("value=\"24.5\""));
        assertTrue(html.contains("Критично ниско ниво"));
        assertTrue(html.contains(">Шаран</li>"));
        assertTrue(html.contains(">Амур</li>"));

        ModelAndView emptyResult = reservoirsController.details("test-reservoir", request, 3, false);
        WebContext emptyContext = new WebContext(
                web.buildExchange(new MockHttpServletRequest(servletContext), new MockHttpServletResponse()),
                Locale.forLanguageTag("bg"), emptyResult.getModel());
        String emptyHtml = engine.process(emptyResult.getViewName(), emptyContext);
        assertTrue(emptyHtml.contains("Все още няма налични данни"));
        assertTrue(emptyHtml.contains("Няма добавени снимки."));
    }

    @Test
    void details_ShouldRedirectToReservoirsByType_WhenUrlNameIsReservoirsAllAndDetailsMissing() {
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(reservoirsService.getDetailsByUrlName("reservoirsAll")).thenReturn(null);

        ModelAndView result = reservoirsController.details("reservoirsAll", request, 3, false);

        assertEquals("redirect:/reservoirs/reservoirsByType/reservoirs", result.getViewName());
        verify(reservoirsService, never()).isReservoirId("reservoirsAll");
    }

    @Test
    void details_ShouldRedirectToCanonicalUrl_WhenUrlNameIsReservoirId() {
        ReservoirIDDTO reservoirIDDTO = new ReservoirIDDTO();
        reservoirIDDTO.setUrlName("canonical-url");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(reservoirsService.getDetailsByUrlName("123")).thenReturn(null);
        when(reservoirsService.isReservoirId("123")).thenReturn(reservoirIDDTO);

        ModelAndView result = reservoirsController.details("123", request, 3, false);

        assertEquals("redirect:/reservoirs/canonical-url", result.getViewName());
        assertEquals(HttpStatus.MOVED_PERMANENTLY, result.getStatus());
    }

    @Test
    void details_ShouldReturnNotFoundView_WhenDetailsMissingAndUrlIsNotId() {
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(reservoirsService.getDetailsByUrlName("missing")).thenReturn(null);
        when(reservoirsService.isReservoirId("missing")).thenReturn(null);

        ModelAndView result = reservoirsController.details("missing", request, 3, false);

        assertEquals("errors/errorFindPage", result.getViewName());
        assertEquals(HttpStatus.NOT_FOUND, result.getStatus());
    }

    @Test
    void modelAttributes_ShouldCreateEmptyDtos() {
        assertInstanceOf(ReservoirsAddDTO.class, reservoirsController.reservoirsAddDTO());
        assertInstanceOf(SearchDTO.class, reservoirsController.searchDTO());
    }

    private static DiagramInfoDTO createDiagram(LocalDate date, Double totalVolume, Double usefulVolume) {
        DiagramInfoDTO diagramInfoDTO = new DiagramInfoDTO();
        diagramInfoDTO.setDate(date);
        diagramInfoDTO.setTotalVolume(totalVolume);
        diagramInfoDTO.setUsefulVolume(usefulVolume);
        return diagramInfoDTO;
    }
}
