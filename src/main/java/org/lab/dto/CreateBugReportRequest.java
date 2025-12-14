package org.lab.dto;

import lombok.Data;

@Data
public class CreateBugReportRequest {
    private String title;

    private String description;

    private String stepsToReproduce;
    private String expectedBehavior;
    private String actualBehavior;
}
