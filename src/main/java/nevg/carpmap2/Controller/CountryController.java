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

    private Country existing(Long id) {
        return countries.findById(id).orElseThrow(() ->
                new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
    }

    @GetMapping("/admin/countries")
    public ModelAndView form(@RequestParam(required = false) Long edit) {
        var view = list();
        if (edit != null) {
            var country = existing(edit);
            view.addObject("edit", edit).addObject("name", country.getCountry())
                    .addObject("code", country.getCountryCode());
        }
        return view;
    }

    private ModelAndView list() {
        return new ModelAndView("admin-countries", "countries", countries.findAll(Sort.by("country")));
    }

    @PostMapping("/admin/countries")
    public synchronized ModelAndView save(@RequestParam String name, @RequestParam String code,
                                          @RequestParam(required = false) Long edit, RedirectAttributes flash) {
        var country = edit == null ? new Country() : existing(edit);
        name = name.strip().replaceAll("\\s+", " ");
        code = code.strip().toUpperCase(Locale.ROOT);
        String error;
        if (name.length() < 3 || name.length() > 80 || !name.matches("[\\p{L}\\p{M} .’'-]+")
                || !name.matches(".*\\p{L}.*")) {
            error = "Въведете име на държава от 3 до 80 знака.";
        } else if (!code.matches("[A-Z]{2}")) {
            error = "Кодът трябва да е от две латински букви.";
        } else if (countries.countConflicts(edit, name, code) > 0) {
            error = "Вече има държава с това име или код.";
        } else {
            country.setCountry(name);
            country.setCountryCode(code);
            countries.saveAndFlush(country);
            flash.addFlashAttribute("notice", (edit == null ? "Добавена държава: " : "Промените са запазени: ") + name);
            return new ModelAndView("redirect:/admin/countries");
        }
        return list().addObject("edit", edit).addObject("errorMessage", error).addObject("name", name).addObject("code", code);
    }
}
