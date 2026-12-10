package com.assembly.cplmodule.service;

import com.assembly.cplmodule.dto.PaperRequest;
import com.assembly.cplmodule.entity.Paper;
import com.assembly.cplmodule.entity.PaperHistory;
import com.assembly.cplmodule.entity.PaperStatus;
import com.assembly.cplmodule.repository.PaperHistoryRepository;
import com.assembly.cplmodule.repository.PaperRepository;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaperService {
    private final PaperRepository repository;
    private final PaperHistoryRepository historyRepository;
    private final MinioClient minioClient;

    @Value("${minio.bucket}")
    private String bucket;

    public Paper create(PaperRequest request) {
        Paper paper = new Paper();
        paper.setTitle(request.title());
        paper.setPaperType(request.paperType());
        paper.setDepartmentId(request.departmentId());
        paper.setStatus(PaperStatus.DRAFT);
        paper.setCreatedAt(LocalDateTime.now());
        return repository.save(paper);
    }

    public List<Paper> getAll() {
        return repository.findAll();
    }

    @Cacheable(value = "papers", key = "#id")
    public Paper getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paper not found"));
    }

    @CacheEvict(value = "papers", key = "#id")
    @Transactional
    public Paper submit(Long id) {
        Paper paper = getById(id);
        if (paper.getStatus() != PaperStatus.DRAFT && paper.getStatus() != PaperStatus.RETURNED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only draft or returned papers can be submitted");
        }
        return changeStatus(paper, PaperStatus.SUBMITTED, null);
    }

    @CacheEvict(value = "papers", key = "#id")
    @Transactional
    public Paper approve(Long id) {
        Paper paper = getById(id);
        if (paper.getStatus() != PaperStatus.SUBMITTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only submitted papers can be approved");
        }
        return changeStatus(paper, PaperStatus.APPROVED, null);
    }

    @CacheEvict(value = "papers", key = "#id")
    @Transactional
    public Paper returnPaper(Long id, String remarks) {
        Paper paper = getById(id);
        if (paper.getStatus() != PaperStatus.SUBMITTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only submitted papers can be returned");
        }
        paper.setRemarks(remarks);
        return changeStatus(paper, PaperStatus.RETURNED, remarks);
    }

    @CacheEvict(value = "papers", key = "#id")
    @Transactional
    public Paper schedule(Long id, LocalDate date) {
        Paper paper = getById(id);
        if (paper.getStatus() != PaperStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only approved papers can be scheduled");
        }
        paper.setLayingDate(date);
        return changeStatus(paper, PaperStatus.SCHEDULED, null);
    }

    @CacheEvict(value = "papers", key = "#id")
    @Transactional
    public Paper lay(Long id) {
        Paper paper = getById(id);
        if (paper.getStatus() != PaperStatus.SCHEDULED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only scheduled papers can be laid");
        }
        return changeStatus(paper, PaperStatus.LAID, null);
    }

    public List<PaperHistory> getHistory(Long id) {
        getById(id);
        return historyRepository.findByPaperIdOrderByChangedAtAsc(id);
    }

    private Paper changeStatus(Paper paper, PaperStatus newStatus, String remarks) {
        PaperHistory history = new PaperHistory();
        history.setPaperId(paper.getId());
        history.setOldStatus(paper.getStatus());
        history.setNewStatus(newStatus);
        history.setRemarks(remarks);
        history.setChangedAt(LocalDateTime.now());
        historyRepository.save(history);

        paper.setStatus(newStatus);
        return repository.save(paper);
    }

    @CacheEvict(value = "papers", key = "#id")
    public Paper upload(Long id, MultipartFile file) {
        Paper paper = getById(id);
        if (paper.getStatus() != PaperStatus.DRAFT && paper.getStatus() != PaperStatus.RETURNED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload allowed only for draft or returned papers");
        }
        String original = file.getOriginalFilename();
        if (file.isEmpty() || original == null || !original.toLowerCase().endsWith(".pdf")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please upload a PDF file");
        }
        String name = "paper-" + id + ".pdf";
        try (InputStream input = file.getInputStream()) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(name)
                    .stream(input, file.getSize(), -1)
                    .contentType("application/pdf")
                    .build());
            paper.setFileName(name);
            return repository.save(paper);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the file");
        }
    }

    public Resource download(Long id) {
        Paper paper = getById(id);
        if (paper.getFileName() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No file uploaded for this paper");
        }
        try (InputStream in = minioClient.getObject(GetObjectArgs.builder()
                .bucket(bucket)
                .object(paper.getFileName())
                .build())) {
            return new ByteArrayResource(in.readAllBytes());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File is missing");
        }
    }
}