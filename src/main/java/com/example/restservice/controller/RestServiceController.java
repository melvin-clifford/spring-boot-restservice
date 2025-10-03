package com.example.restservice.controller;

import com.example.restservice.request.GreetingRequest;
import com.example.restservice.response.Greeting;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.atomic.AtomicLong;

@RestController
public class RestServiceController {
    private static final String template = "Hello, %s!";
    private final AtomicLong counter = new AtomicLong();

    @GetMapping("/greeting")
    public Greeting greeting(@RequestParam(defaultValue = "World") String name) {
        return new Greeting(counter.incrementAndGet(), String.format(template, name));
    }

    @GetMapping("/greeting/{name}")
    public Greeting greetingWithPathVariable(@PathVariable String name) {
        return new Greeting(counter.incrementAndGet(), String.format(template, name));
    }

    @GetMapping("/greeting/custom")
    public Greeting customGreeting(
            @RequestParam String name,
            @RequestParam(defaultValue = "en") String language) {

        String greeting = switch(language) {
            case "es" -> "¡Hola, %s!";
            case "fr" -> "Bonjour, %s!";
            case "de" -> "Guten Tag, %s!";
            default -> "Hello, %s!";
        };
        return new Greeting(counter.incrementAndGet(), String.format(greeting, name));
    }

    @PostMapping("/greeting")
    public Greeting createGreeting(@RequestBody GreetingRequest request) {
        return new Greeting(counter.incrementAndGet(),
                String.format("Hello, %s! You are %d years old.",
                        request.name(), request.age()));
    }
}
