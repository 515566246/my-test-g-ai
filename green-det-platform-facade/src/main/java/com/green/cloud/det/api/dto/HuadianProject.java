package com.green.cloud.det.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HuadianProject {
    private Long projectId;
    private String projectName;
    private String projectPath;
}
