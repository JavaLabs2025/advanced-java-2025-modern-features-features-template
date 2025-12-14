package org.lab.dto;

import lombok.Data;

@Data
public class CreateTicketRequest {

    private String title;
    private String description;
}
