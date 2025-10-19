package com.nader.fit.fitapp.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TemplateSetDTO {
    private int setNumber;
    private int reps;
    private BigDecimal weightKg;
    private Integer restSeconds;
    private BigDecimal rpe;
}


