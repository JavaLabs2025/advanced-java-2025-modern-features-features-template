package org.lab.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateMilestoneRequest {

    private String name;

    private String description;

    private LocalDate startDate;
    private LocalDate endDate;
}
