package com.lamp.metrics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabelValuesResponse {

    private String status;
    private List<String> data;
    private String error;
    private String errorType;
}
