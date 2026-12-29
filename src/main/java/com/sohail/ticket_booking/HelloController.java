package com.sohail.ticket_booking;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {          

    @GetMapping("/hello")
    public String hello() {
        return "Spring is running!";
    }
}