package com.sewer.complaint.dto;

import com.sewer.complaint.entity.ComplaintStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull ComplaintStatus status) {
}
