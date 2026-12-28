package nevg.carpmap2.Controller;

import jakarta.validation.Valid;
import nevg.carpmap2.Models.DTO.Fish.EditFishDTO;
import nevg.carpmap2.Service.Impl.FishEditor;
import org.springframework.dao.DataAccessException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.UncheckedIOException;

@Controller
@RequestMapping("/admin/fish/{slug}/edit")
@PreAuthorize("hasRole('ADMIN')")
public class FishEditController {
    private final FishEditor editor;

    public FishEditController(FishEditor editor) {
        this.editor = editor;
    }

    @GetMapping
    public String edit(@PathVariable String slug, Model model) {
        var item = editor.find(slug);
        model.addAttribute("fishForm", new EditFishDTO(item.getName(), item.getLatinName(), item.getDescription(), null));
        model.addAttribute("cover", item.getImageUrl());
        model.addAttribute("slug", slug);
        return "fishEdit";
    }

    @PostMapping
    public String save(@PathVariable String slug, @Valid @ModelAttribute("fishForm") EditFishDTO form,
                       BindingResult errors, Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                if (editor.update(slug, form)) {
                    redirect.addAttribute("slug", slug);
                    redirect.addFlashAttribute("editNotice", "Промените са запазени успешно.");
                    return "redirect:/fish-list-type/{slug}";
                }
                errors.rejectValue("name", "duplicate", "Вече има риба с това име.");
            } catch (IllegalArgumentException | UncheckedIOException ex) {
                errors.rejectValue("mainImage", "invalid", "Изберете валидна JPG или PNG снимка до 40 мегапиксела.");
            } catch (DataAccessException ex) {
                org.slf4j.LoggerFactory.getLogger(FishEditController.class).error("Fish update failed", ex);
                errors.reject("save", "Промените не бяха записани. Опитайте отново.");
            }
        }
        model.addAttribute("slug", slug);
        model.addAttribute("cover", editor.find(slug).getImageUrl());
        return "fishEdit";
    }
}
