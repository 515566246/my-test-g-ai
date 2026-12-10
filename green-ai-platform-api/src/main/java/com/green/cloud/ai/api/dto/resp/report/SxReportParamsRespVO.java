package com.green.cloud.ai.api.dto.resp.report;

import cn.hutool.json.JSONUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SX 报告参数组装响应 VO
 * <p>
 * 用于承载"报告类型 + 参数 Map"结构，供前端直接渲染 Word 模板。
 * <ul>
 *     <li>单类型报告（投审会通知、立项申请报告）：响应中只有一个该对象</li>
 *     <li>多类型报告（请示文件）：响应为一个数组，每个元素为一个变体</li>
 * </ul>
 */
@Data
@Schema(name = "SxReportParamsRespVO", description = "SX报告参数组装响应")
public class SxReportParamsRespVO {

    @Schema(description = "报告类型/变体标识。单类型报告为固定值（如 INITIATION_REPORT）；多类型报告为具体子类型（如 用地预审）",
            example = "用地预审")
    private String reportType;

    @Schema(description = "参数 Map；key 为含 ${} 包裹的占位符，value 为计算后的参数值（可能为 null）",
            example = "{\"${project_name}\":\"陕西华电淳化二期10万千瓦风电项目\",\"${SX_contact_name}\":\"张三\"}")
    private Map<String, Object> params = new LinkedHashMap<>();

    @Schema(description = "请求参数 JSON")
    private String reqJson;

    /**
     * 便捷构造方法
     *
     * @param reportType 报告类型/变体标识
     * @param params     参数 Map
     * @return 响应对象
     */
    public static SxReportParamsRespVO of(String reportType, Map<String, Object> params, Object reqJson) {
        SxReportParamsRespVO vo = new SxReportParamsRespVO();
        vo.setReportType(reportType);
        vo.setParams(params);
        vo.setReqJson(JSONUtil.toJsonPrettyStr(reqJson));
        return vo;
    }
}