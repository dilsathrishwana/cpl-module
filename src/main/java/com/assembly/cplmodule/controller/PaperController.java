package com.assembly.cplmodule.controller;

import com.assembly.cplmodule.dto.PaperRequest;
import com.assembly.cplmodule.entity.Paper;
import com.assembly.cplmodule.entity.PaperHistory;
import com.assembly.cplmodule.service.PaperService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/papers")
@RequiredArgsConstructor
public class PaperController {
    private final PaperService service;

    @PostMapping
    public Paper create(@Valid @RequestBody PaperRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<Paper> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Paper getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}/submit")
    public Paper submit(@PathVariable Long id) {
        return service.submit(id);
    }

    @PutMapping("/{id}/approve")
    public Paper approve(@PathVariable Long id) {
        return service.approve(id);
    }

    @PutMapping("/{id}/return")
    public Paper returnPaper(@PathVariable Long id, @RequestParam String remarks) {
        return service.returnPaper(id, remarks);
    }

    @PutMapping("/{id}/schedule")
    public Paper schedule(@PathVariable Long id,
                          @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return service.schedule(id, date);
    }

    @PutMapping("/{id}/lay")
    public Paper lay(@PathVariable Long id) {
        return service.lay(id);
    }

    @GetMapping("/{id}/history")
    public List<PaperHistory> history(@PathVariable Long id) {
        return service.getHistory(id);
    }

    @PostMapping(value = "/{id}/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Paper upload(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return service.upload(id, file);
    }

    @GetMapping("/{id}/document")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        Paper paper = service.getById(id);
        Resource file = service.download(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + paper.getFileName() + "\"")
                .body(file);
    }
}