package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.Entity.Country;
import nevg.carpmap2.Repository.CountryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
public class CountryController {
    private final CountryRepository countries;

    public CountryController(CountryRepository countries) {
        this.countries = countries;
    }

    @GetMapping("/admin/countries")
    public ModelAndView form() {
        return new ModelAndView("admin-countries", "countries", countries.findAll(Sort.by("country")));
    }

    @PostMapping("/admin/countries")
    public synchronized ModelAndView add(@RequestParam String name, @RequestParam String code, RedirectAttributes flash) {
        name = name.strip().replaceAll("\\s+", " ");
        code = code.strip().toUpperCase(Locale.ROOT);
        String error;
        if (name.length() < 3 || name.length() > 80 || !name.matches("[\\p{L}\\p{M} .’'-]+")
                || !name.matches(".*\\p{L}.*")) {
            error = "Въведете име на държава от 3 до 80 знака.";
        } else if (!code.matches("[A-Z]{2}")) {
            error = "Кодът трябва да е от две латински букви.";
        } else if (countries.existsByCountryIgnoreCaseOrCountryCodeIgnoreCase(name, code)) {
            error = "Вече има държава с това име или код.";
        } else {
            var country = new Country();
            country.setCountry(name);
            country.setCountryCode(code);
            countries.saveAndFlush(country);
            flash.addFlashAttribute("notice", "Добавена държава: " + name);
            return new ModelAndView("redirect:/admin/countries");
        }
        return form().addObject("errorMessage", error).addObject("name", name).addObject("code", code);
    }
}
