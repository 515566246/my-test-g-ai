package com.green.cloud.ai.service.generate;

import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiFileGenerateResult {
    private List<FileInfoDTO> fileList;
    private Map<String, Object> parsedData;
}