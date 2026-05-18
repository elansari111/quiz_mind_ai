package com.quizmindai.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class WebAuthController {

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, 
                       @RequestParam String password,
                       RedirectAttributes redirectAttributes) {
        
        // Simple validation for demo users
        if ((email.equals("admin@quizmindai.com") && password.equals("admin123")) ||
            (email.equals("prof@quizmindai.com") && password.equals("prof123")) ||
            (email.equals("student@quizmindai.com") && password.equals("student123"))) {
            
            // Redirect based on user type
            if (email.equals("admin@quizmindai.com")) {
                return "redirect:/dashboard-prof";
            } else if (email.equals("prof@quizmindai.com")) {
                return "redirect:/dashboard-prof";
            } else {
                return "redirect:/dashboard-student";
            }
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid credentials");
            return "redirect:/login";
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String firstName,
                          @RequestParam String lastName,
                          @RequestParam String email,
                          @RequestParam String password,
                          RedirectAttributes redirectAttributes) {
        
        // Simple registration for demo
        redirectAttributes.addFlashAttribute("message", "Registration successful! Please login.");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout() {
        return "redirect:/login";
    }
}
