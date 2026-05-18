package com.quizmindai.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * WebController minimal — sert uniquement les pages Thymeleaf si nécessaires.
 * Le frontend React prend en charge tout le routing côté client.
 */
@Controller
public class WebController {

    // Redirige la racine vers le frontend (index.html via React Router)
    @GetMapping("/app")
    public String app() {
        return "forward:/index.html";
    }
}
