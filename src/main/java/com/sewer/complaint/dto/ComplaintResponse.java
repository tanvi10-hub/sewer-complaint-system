package com.sewer.complaint.dto;

import com.sewer.complaint.entity.Complaint;
import com.sewer.complaint.entity.ComplaintStatus;
import java.time.Instant;

public record ComplaintResponse(
        Long id,
        String title,
        String description,
        String address,
        ComplaintStatus status,
        String citizenName,
        Instant createdAt,
        Instant updatedAt) {

    public static ComplaintResponse from(Complaint c) {
        return new ComplaintResponse(c.getId(), c.getTitle(), c.getDescription(), c.getAddress(),
                c.getStatus(), c.getUser().getName(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
