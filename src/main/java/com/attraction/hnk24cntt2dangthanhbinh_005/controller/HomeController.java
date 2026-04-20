package com.attraction.hnk24cntt2dangthanhbinh_005.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/attraction";
    }
}

