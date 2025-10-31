package com.yunus.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {


    @RequestMapping("/hello")
    @PreAuthorize("hasRole('ADMIN')")
    public String hello() {
        return "Hello Admin";
    }


    @RequestMapping("/hello2")
    @PreAuthorize("hasRole('MANAGER')")
    public String hello2() {
        return "Hello MANAGER ";
    }
}


