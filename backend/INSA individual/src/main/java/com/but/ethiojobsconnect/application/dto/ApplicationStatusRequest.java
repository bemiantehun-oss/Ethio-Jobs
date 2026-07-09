package com.but.ethiojobsconnect.application.dto;

import com.but.ethiojobsconnect.application.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record ApplicationStatusRequest(@NotNull ApplicationStatus status) {
}
