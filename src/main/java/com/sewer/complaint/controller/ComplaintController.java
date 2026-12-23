package com.sewer.complaint.controller;

import com.sewer.complaint.dto.ComplaintRequest;
import com.sewer.complaint.dto.ComplaintResponse;
import com.sewer.complaint.dto.StatusRequest;
import com.sewer.complaint.entity.ComplaintStatus;
import com.sewer.complaint.service.ComplaintService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Principal is the logged-in user. SecurityConfig decides which role may call which URL.
@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComplaintResponse create(@Valid @RequestBody ComplaintRequest request, Principal principal) {
        return complaintService.create(request, principal.getName());
    }

    @GetMapping("/mine")
    public List<ComplaintResponse> findMine(Principal principal) {
        return complaintService.findMine(principal.getName());
    }

    @GetMapping
    public List<ComplaintResponse> findAll(@RequestParam(required = false) ComplaintStatus status) {
        return complaintService.findAll(status);
    }

    @GetMapping("/{id}")
    public ComplaintResponse findOne(@PathVariable Long id, Principal principal) {
        return complaintService.findOne(id, principal.getName());
    }

    @PutMapping("/{id}")
    public ComplaintResponse update(@PathVariable Long id, @Valid @RequestBody ComplaintRequest request,
                                    Principal principal) {
        return complaintService.update(id, request, principal.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Principal principal) {
        complaintService.delete(id, principal.getName());
    }

    @PatchMapping("/{id}/status")
    public ComplaintResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return complaintService.changeStatus(id, request.status());
    }
}
