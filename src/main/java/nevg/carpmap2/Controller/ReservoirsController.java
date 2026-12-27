package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.DiagramInfoDTO;
import nevg.carpmap2.Models.DTO.InfoReservoirDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.*;
import nevg.carpmap2.Models.DTO.SearchDTO;
import nevg.carpmap2.Service.*;
import nevg.carpmap2.Utility.GetReservoirView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.dao.DataAccessException;
import nevg.carpmap2.Models.Enums.ReservoirType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.ModelAndView;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;


@Controller
@RequestMapping("/reservoirs/")
public class ReservoirsController {

    private static final List<Integer> DIAGRAM_PERIODS = List.of(3, 6, 12, 16);

    private final CountryService countryService;
    private final ReservoirsService reservoirsService;
    private final FishService fishService;
    private final PictureService pictureService;
    private final GetReservoirView getReservoirView;
    private final IpAddressService ipAddressService;
    private final InformationService informationService;

    public ReservoirsController(CountryService countryService, ReservoirsService reservoirsService,
                                FishService fishService, PictureService pictureService,
                                GetReservoirView getReservoirView, IpAddressService ipAddressService,
                                InformationService informationService) {
        this.countryService = countryService;
        this.reservoirsService = reservoirsService;
        this.fishService = fishService;
        this.pictureService = pictureService;
        this.getReservoirView = getReservoirView;
        this.ipAddressService = ipAddressService;
        this.informationService = informationService;
    }

    @GetMapping("reservoirsByType/{type}")
    public ModelAndView reservoirsByType(
            @PageableDefault(size = 9, sort = "name") Pageable pageable, @PathVariable String type,
            HttpServletRequest request) {
        ipAddressService.checkIpAddressAndAddToDB(request.getRemoteAddr());
        switch (type) {
            case "ALL" -> {
                ModelAndView modelAndView = new ModelAndView(
                        "redirect:/reservoirs/reservoirsByType/reservoirs");
                modelAndView.setStatus(HttpStatus.MOVED_PERMANENTLY);
                System.out.println("CONTROLLER : SEARCH " + type + " REDIRECT TO reservoirs");
                return modelAndView;
            }
            case "ЧАСТЕН" -> {
                ModelAndView modelAndView = new ModelAndView(
                        "redirect:/reservoirs/reservoirsByType/private_reservoir");
                modelAndView.setStatus(HttpStatus.MOVED_PERMANENTLY);
                System.out.println("CONTROLLER : SEARCH " + type + " REDIRECT TO private_reservoir");
                return modelAndView;
            }
            case "СВОБОДЕН" -> {
                ModelAndView modelAndView = new ModelAndView(
                        "redirect:/reservoirs/reservoirsByType/free_reservoir");
                modelAndView.setStatus(HttpStatus.MOVED_PERMANENTLY);
                System.out.println("CONTROLLER : SEARCH " + type + " REDIRECT TO free_reservoir");
                return modelAndView;
            }
        }
        return getReservoirView.getReservoirs(type, pageable, request);
    }

    @GetMapping("add/reservoirAdd")
    public ModelAndView reservoirsAdd() {
        return addForm(countryService.getAllCountry(), fishService.getAllFishName());
    }

    @PostMapping("add/reservoirAdd")
    public ModelAndView reservoirsAdd(@Valid ReservoirsAddDTO form, BindingResult errors,
                                      @AuthenticationPrincipal UserDetails userDetails,
                                      RedirectAttributes redirect) {
        List<CountryDTO> countries = countryService.getAllCountry();
        List<FishNameDTO> fish = fishService.getAllFishName();

        if (!errors.hasFieldErrors("country") && countries.stream().noneMatch(c -> c.getCountry().equals(form.getCountry()))) {
            errors.rejectValue("country", "unknown", "Изберете държава от списъка.");
        }
        if (!errors.hasFieldErrors("fishName") && Arrays.stream(form.getFishName())
                .anyMatch(name -> fish.stream().noneMatch(f -> f.getFishName().equals(name)))) {
            errors.rejectValue("fishName", "unknown", "Изберете само видове риби от списъка.");
        }
        if (form.getReservoirType() == ReservoirType.ВСИЧКИ) {
            errors.rejectValue("reservoirType", "invalid", "Изберете тип водоем.");
        }
        if (!form.hasValidMapUrl()) {
            errors.rejectValue("iFrameMap", "invalid", "Въведете валиден HTTPS адрес за вграждане на карта.");
        }
        if (!errors.hasFieldErrors("name") && (reservoirsService.checkNameExisting(form.getName())
                || reservoirsService.isReservoirUrlTaken(form.getName()))) {
            errors.rejectValue("name", "duplicate", "Вече има водоем с това име или уеб адрес. Изберете друго име.");
        }

        if (!errors.hasErrors()) {
            try {
                if (reservoirsService.addReservoirs(form, userDetails)) {
                    redirect.addFlashAttribute("reservoirNotice", "Водоемът „" + form.getName() + "“ е добавен успешно.");
                    return new ModelAndView("redirect:/");
                }
            } catch (DataAccessException ex) {
                org.slf4j.LoggerFactory.getLogger(ReservoirsController.class).error("Грешка при добавяне на водоем", ex);
            }
            errors.reject("save", "Записът не беше успешен. Опитайте отново.");
        }
        return addForm(countries, fish);
    }

    @GetMapping("{urlName}")
    public ModelAndView details(@PathVariable("urlName") String urlName,
                                HttpServletRequest request,
                                @RequestParam(name = "months", defaultValue = "3") int months,
                                @RequestParam(name = "diagramOnly", defaultValue = "false") boolean diagramOnly) {
        if (!diagramOnly) {
            ipAddressService.checkIpAddressAndAddToDB(request.getRemoteAddr());
        }
        String detailsTemplate = "reservoirsDetailsNew";
        ModelAndView modelAndView = new ModelAndView(
                diagramOnly ? detailsTemplate + " :: waterLevelDiagram" : detailsTemplate);
        ReservoirsDetailsDTO reservoirsDetailsDTO = reservoirsService.getDetailsByUrlName(urlName);

        if (reservoirsDetailsDTO == null) {
            if (urlName.equals("reservoirsAll")) {
                ModelAndView modelAndView1 = new ModelAndView("redirect:/reservoirs/reservoirsByType/reservoirs");
                modelAndView1.setStatus(HttpStatus.MOVED_PERMANENTLY);
                return modelAndView1;
            }
            ReservoirIDDTO reservoirByID = reservoirsService.isReservoirId(urlName);
            if (reservoirByID != null) {
                ModelAndView modelAndView1 = new ModelAndView("redirect:/reservoirs/" + reservoirByID
                        .getUrlName());
                modelAndView1.setStatus(HttpStatus.MOVED_PERMANENTLY);
                System.out.println("CONTROLLER : USED ID FOR RESERVOIR: " + reservoirByID.getUrlName());
                return modelAndView1;
            }
            ModelAndView modelAndView1 = new ModelAndView("errors/errorFindPage");
            modelAndView1.setStatus(HttpStatus.NOT_FOUND);
            System.out.println("CONTROLLER : RESERVOIR WITH URL NAME " + urlName + " NOT FOUND");
            return modelAndView1;
        }

        String name = reservoirsDetailsDTO.getName();
        int diagramMonths = DIAGRAM_PERIODS.contains(months) ? months : 3;
        modelAndView.addObject("diagramMonths", diagramMonths);
        modelAndView.addObject("diagramPeriods", DIAGRAM_PERIODS);
        modelAndView.addObject("diagramUrlName", urlName);
        List<DiagramInfoDTO> diagramInfo = informationService.getDiagramInformation(name, diagramMonths);

        if (diagramInfo != null) {
            int W = 720, H = 280, padL = 40, padR = 50, padT = 20, padB = 36;
            List<Double> total = diagramInfo.stream().map(DiagramInfoDTO::getTotalVolume).toList();
            List<Double> useful = diagramInfo.stream().map(DiagramInfoDTO::getUsefulVolume).toList();

            String pointsTotal = buildPolylinePoints(total, W, H, padL, padR, padT, padB);
            String pointsUseful = buildPolylinePoints(useful, W, H, padL, padR, padT, padB);

            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yy");
            List<String> labels = diagramInfo.stream()
                    .map(d -> d.getDate().format(dateTimeFormatter))
                    .toList();

            modelAndView.addObject("name", name);
            modelAndView.addObject("diagramInfo", diagramInfo);
            modelAndView.addObject("labels", labels);
            modelAndView.addObject("pointsTotal", pointsTotal);
            modelAndView.addObject("pointsUseful", pointsUseful);
            modelAndView.addObject("W", W);
            modelAndView.addObject("H", H);
            modelAndView.addObject("padL", padL);
            modelAndView.addObject("padR", padR);
            modelAndView.addObject("padT", padT);
            modelAndView.addObject("padB", padB);
        }

        if (diagramOnly) {
            return modelAndView;
        }

        modelAndView.addObject("details", reservoirsDetailsDTO);
        modelAndView.addObject("currentUrl", request.getRequestURI());
        modelAndView.addObject("pictures", pictureService.getAllReservoirPictureByName(name));
        modelAndView.addObject("info", informationService.getInfoReservoir(name));
        return modelAndView;

    }

    private static String buildPolylinePoints(List<Double> values,
                                              int W, int H,
                                              int padL, int padR, int padT, int padB) {
        int n = values.size();
        if (n < 2) return "";
        double width = W - padL - padR;
        double height = H - padT - padB;
        double stepX = width / (n - 1);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            double v = values.get(i) == null ? 0d : Math.max(0, Math.min(100, values.get(i)));
            double x = padL + i * stepX;
            double y = padT + (100 - v) * (height / 100.0); // 0% долу, 100% горе
            if (i > 0) sb.append(' ');
            sb.append(String.format(java.util.Locale.US, "%.2f,%.2f", x, y));
        }
        return sb.toString();
    }


    private ModelAndView addForm(List<CountryDTO> countries, List<FishNameDTO> fish) {
        return new ModelAndView("reservoirsAdd")
                .addObject("allCountry", countries)
                .addObject("fishNames", fish);
    }

    @ModelAttribute
    ReservoirsAddDTO reservoirsAddDTO() {
        return new ReservoirsAddDTO();
    }

    @ModelAttribute
    SearchDTO searchDTO() {
        return new SearchDTO();
    }
}
