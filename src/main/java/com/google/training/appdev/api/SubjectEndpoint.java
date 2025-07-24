package com.google.training.appdev.api;

import com.google.training.appdev.services.gcp.datastore.SubjectService;
import com.google.training.appdev.services.gcp.domain.Subject;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subjects")
public class SubjectEndpoint {

    private final SubjectService subjectService;

    public SubjectEndpoint(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    @PostMapping
    public void createSubject(@RequestBody Subject subject) {
        subjectService.createSubject(subject);
    }

    @GetMapping
    public List<Subject> getAllSubjects() {
        return subjectService.getAllSubjects(); // ✅ Correct method call
    }

    @GetMapping("/{name}")
    public Subject getSubject(@PathVariable String name) {
        return subjectService.getSubject(name);
    }

    @PutMapping("/{name}")
    public void updateSubject(@PathVariable String name, @RequestBody Subject updatedSubject) {
        subjectService.updateSubject(name, updatedSubject);
    }

    @DeleteMapping("/{name}")
    public void deleteSubject(@PathVariable String name) {
        subjectService.deleteSubject(name);
    }
}