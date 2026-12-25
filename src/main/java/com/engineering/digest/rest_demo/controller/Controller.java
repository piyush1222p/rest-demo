package com.engineering.digest.rest_demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {
    @GetMapping("/home")
    public String index(){
        return "Deployment Confirms Author aka Piyush Shukla";
    }

    @GetMapping("/number")
    public int number(){
        return 1;
    }
}
