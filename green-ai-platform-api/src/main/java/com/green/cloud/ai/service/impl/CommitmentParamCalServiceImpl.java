package com.green.cloud.ai.service.impl;

import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.enums.ProjectStageFileEnum;
import com.green.cloud.ai.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: leigao
 * @Date: 2026/09/24
 * @Description:
 */
@Slf4j
@Service
public class CommitmentParamCalServiceImpl implements CommitmentParamCalService {

    @Autowired
    private AiProjectFileService aiProjectFileService;


    @Override
    public Map<String, Object> calcProjectCommitment(Map<String, Object> params) {
        Long aiProjectId = (Long) params.get("${aiProjectId}");
        Map<String, Object> resultMap = new HashMap<>();
        //todo 项目承诺
        List<AiProjectFileRespDTO> listProjectFileResp =
                Optional.ofNullable(aiProjectFileService.getListByProjectIdAndStage(
                                aiProjectId, ProjectStageFileEnum.INVESTMENT_DECISION_MATERIALS.getCode()))
                        .orElse(Collections.emptyList());

        // 特殊措辞映射：可研审查 -> 已取得可研审查意见
        Map<String, String> specialDesc = Map.of(
                "可研审查", "已取得可研审查意见"
        );

        // 已取得的支持性文件类型，按取得时间由早到晚
        List<String> obtainedTypes = listProjectFileResp.stream()
                .filter(f -> f.getRecognitionContent() != null)   // 已取得
                .sorted(Comparator.comparing(
                        f -> f.getRecognitionContent().getObtainDate(),
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .filter(Objects::nonNull)
                .distinct().toList();

        // 生成"支持性材料描述"：可研审查特殊，其余统一 已取得{类型}
        String supDocDesc = obtainedTypes.stream()
                .map(tag -> specialDesc.getOrDefault(tag, "已取得" + tag))
                .collect(Collectors.joining("；"));

        // 拼进投资决策模板
        String investDecision = String.format(
                "本项目%s投资决策边界条件已落实。该项目为保障性并网项目，无配套建设的储能等项目；针对项目风险已制定有效的防范措施。",
                supDocDesc.isEmpty() ? "" : supDocDesc + "，");

        resultMap.put("${investDecision}", investDecision);
        return resultMap;
    }
}
