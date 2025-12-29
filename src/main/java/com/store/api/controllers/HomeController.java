package com.store.api.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * HomeController - Handles requests to the home page and basic routes
 *
 * This controller demonstrates Spring MVC concepts:
 * - @Controller annotation marks this as a Spring MVC controller bean
 * - @GetMapping maps HTTP GET requests to handler methods
 * - Model is used to pass data from controller to view (Thymeleaf template)
 *
 * As shown in the course:
 * - Controllers handle incoming HTTP requests
 * - They can return view names (server-side rendering)
 * - Or return data directly (for APIs - covered in later sections)
 */
@Controller
public class HomeController {

    /**
     * Handle requests to the home page
     *
     * @return The name of the view template to render (index.html)
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * Handle requests to /hello endpoint
     * Demonstrates passing data to the view using Model
     *
     * @param name  Optional name parameter from query string
     * @param model Spring MVC Model to pass data to the view
     * @return The name of the view template to render
     */
    @GetMapping("/hello")
    public String hello(
            @RequestParam(value = "name", defaultValue = "World") String name,
            Model model) {
        model.addAttribute("name", name);
        return "hello";
    }
}
