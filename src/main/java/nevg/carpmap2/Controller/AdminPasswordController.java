package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin/profiles/{id}/password")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPasswordController {
    private static final Logger log = LoggerFactory.getLogger(AdminPasswordController.class);
    private final UserRepository users;
    private final PasswordEncoder passwords;

    public AdminPasswordController(UserRepository users, PasswordEncoder passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    private User target(long id, Principal principal, Model model) {
        User user = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (user.getUsername().equalsIgnoreCase(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        model.addAttribute("targetId", id);
        model.addAttribute("targetName", user.getUsername());
        return user;
    }

    @GetMapping
    public String form(@PathVariable long id, Principal principal, Model model) {
        target(id, principal, model);
        return "admin-password";
    }

    @PostMapping
    @Transactional
    public String reset(@PathVariable long id, Principal principal, Model model, RedirectAttributes flash,
                        @RequestParam String adminPassword, @RequestParam String newPassword,
                        @RequestParam String confirmation) {
        User user = target(id, principal, model);
        User admin = users.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        if (newPassword.isBlank() || newPassword.length() < 8 || newPassword.length() > 50) {
            model.addAttribute("problem", "Новата парола трябва да съдържа от 8 до 50 знака.");
        } else if (!newPassword.equals(confirmation)) {
            model.addAttribute("problem", "Новата парола и потвърждението не съвпадат.");
        } else if (!passwords.matches(adminPassword, admin.getPassword())) {
            model.addAttribute("problem", "Грешна администраторска парола.");
        } else {
            user.setPassword(passwords.encode(newPassword));
            user.setModified(LocalDateTime.now());
            users.save(user);
            log.info("Administrator {} reset password for user {}", admin.getId(), id);
            flash.addFlashAttribute("passwordNotice", "Паролата на " + user.getUsername() + " е сменена.");
            return "redirect:/admin/profiles";
        }
        return "admin-password";
    }
}
