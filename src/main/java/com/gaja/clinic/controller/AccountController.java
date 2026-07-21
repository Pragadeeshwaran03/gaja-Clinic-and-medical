package com.gaja.clinic.controller;

import com.gaja.clinic.dto.LoginDto;
import com.gaja.clinic.security.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequestMapping("/account")
public class AccountController {

    @GetMapping("/login")
    public String login(
            @RequestParam(value = "returnUrl", required = false) String returnUrl,
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            @AuthenticationPrincipal CustomUserDetails user,
            Model model) {

        if (user != null) {
            return "redirect:" + roleHomePath(user.getRoleName());
        }

        LoginDto loginDto = new LoginDto();
        loginDto.setReturnUrl(returnUrl);
        model.addAttribute("loginDto", loginDto);

        if (error != null) {
            model.addAttribute("errorMessage", "Invalid email/username or password.");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "You have been logged out.");
        }

        return "account/login";
    }

    /**
     * Prevents HTTP 405 when a browser re-POSTs to the login page URL.
     * Actual sign-in is processed by Spring Security at POST /account/authenticate.
     */
    @PostMapping("/login")
    public RedirectView rejectLoginPost(@AuthenticationPrincipal CustomUserDetails user) {
        String target = user != null ? roleHomePath(user.getRoleName()) : "/account/login";
        RedirectView view = new RedirectView(target);
        view.setStatusCode(HttpStatus.SEE_OTHER);
        view.setHttp10Compatible(false);
        return view;
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "account/access-denied";
    }

    private String roleHomePath(String roleName) {
        return switch (roleName) {
            case "MainAdmin" -> "/main-admin/home";
            case "Doctor" -> "/doctor/patient/create";
            case "Pharmacy" -> "/pharmacy/prescription";
            default -> "/";
        };
    }
}
