package com.chacaroja.books.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {

    @GetMapping("/api/first")
    public String firstApi() {
        return "Hello from the API!";
    }
}
