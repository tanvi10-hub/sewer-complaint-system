package com.sewer.complaint.service;

import com.sewer.complaint.dto.ComplaintRequest;
import com.sewer.complaint.dto.ComplaintResponse;
import com.sewer.complaint.entity.Complaint;
import com.sewer.complaint.entity.ComplaintStatus;
import com.sewer.complaint.entity.Role;
import com.sewer.complaint.entity.User;
import com.sewer.complaint.exception.ConflictException;
import com.sewer.complaint.exception.ResourceNotFoundException;
import com.sewer.complaint.repository.ComplaintRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserService userService;

    public ComplaintService(ComplaintRepository complaintRepository, UserService userService) {
        this.complaintRepository = complaintRepository;
        this.userService = userService;
    }

    public ComplaintResponse create(ComplaintRequest request, String email) {
        User user = userService.getByEmail(email);
        Complaint complaint = new Complaint(request.title().trim(), request.description().trim(),
                request.address().trim(), user);
        return ComplaintResponse.from(complaintRepository.save(complaint));
    }

    /** Citizens see only their own complaints. */
    @Transactional(readOnly = true)
    public List<ComplaintResponse> findMine(String email) {
        return toResponses(complaintRepository.findByUserEmailOrderByIdDesc(email));
    }

    /** Admins see everything. A null status means "no filter". */
    @Transactional(readOnly = true)
    public List<ComplaintResponse> findAll(ComplaintStatus status) {
        return toResponses(status == null
                ? complaintRepository.findAllByOrderByIdDesc()
                : complaintRepository.findByStatusOrderByIdDesc(status));
    }

    @Transactional(readOnly = true)
    public ComplaintResponse findOne(Long id, String email) {
        Complaint complaint = getComplaint(id);
        if (userService.getByEmail(email).getRole() != Role.ADMIN) {
            checkOwner(complaint, email);
        }
        return ComplaintResponse.from(complaint);
    }

    public ComplaintResponse update(Long id, ComplaintRequest request, String email) {
        Complaint complaint = getEditableComplaint(id, email);
        complaint.setTitle(request.title().trim());
        complaint.setDescription(request.description().trim());
        complaint.setAddress(request.address().trim());
        // Saves now, so the response carries the new updatedAt
        return ComplaintResponse.from(complaintRepository.saveAndFlush(complaint));
    }

    public void delete(Long id, String email) {
        complaintRepository.delete(getEditableComplaint(id, email));
    }

    public ComplaintResponse changeStatus(Long id, ComplaintStatus next) {
        Complaint complaint = getComplaint(id);
        if (!complaint.getStatus().canChangeTo(next)) {
            throw new ConflictException(
                    "Cannot change status from " + complaint.getStatus() + " to " + next);
        }
        complaint.setStatus(next);
        return ComplaintResponse.from(complaintRepository.saveAndFlush(complaint));
    }

    private Complaint getComplaint(Long id) {
        return complaintRepository.findById(id).orElseThrow(() -> notFound(id));
    }

    /** Only the owner can edit or delete, and only before work has started. */
    private Complaint getEditableComplaint(Long id, String email) {
        Complaint complaint = getComplaint(id);
        checkOwner(complaint, email);
        if (complaint.getStatus() != ComplaintStatus.SUBMITTED) {
            throw new ConflictException("Work has started, so this complaint can no longer be changed");
        }
        return complaint;
    }

    // Answers "not found" instead of "forbidden", so nobody learns which complaint ids exist
    private void checkOwner(Complaint complaint, String email) {
        if (!complaint.getUser().getEmail().equals(email)) {
            throw notFound(complaint.getId());
        }
    }

    private ResourceNotFoundException notFound(Long id) {
        return new ResourceNotFoundException("Complaint " + id + " not found");
    }

    private List<ComplaintResponse> toResponses(List<Complaint> complaints) {
        return complaints.stream().map(ComplaintResponse::from).toList();
    }
}
