package com.google.training.appdev.api;

import com.google.training.appdev.services.gcp.datastore.TextbookService;
import com.google.training.appdev.services.gcp.domain.Textbook;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/textbooks")
public class TextbookEndpoint {

    private final TextbookService textbookService;

    public TextbookEndpoint(TextbookService textbookService) {
        this.textbookService = textbookService;
    }

    @PostMapping
    public void create(@RequestBody Textbook tb) {
        textbookService.saveTextbook(tb);
    }

    @GetMapping
    public List<Textbook> getAll() {
        return textbookService.getAllTextbooks();
    }

    @GetMapping("/{id}")
    public Textbook getById(@PathVariable String id) {
        return textbookService.getTextbook(id);
    }

    @GetMapping(params = "subject")
    public List<Textbook> getBySubject(@RequestParam String subject) {
        return textbookService.getBySubject(subject);
    }

    @PutMapping("/{id}")
    public void update(@PathVariable String id, @RequestBody Textbook tb) {
        textbookService.updateTextbook(id, tb);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        textbookService.deleteTextbook(id);
    }

    @DeleteMapping
    public void deleteAll() {
        textbookService.deleteAllTextbooks();
    }
}