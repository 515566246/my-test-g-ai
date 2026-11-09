package com.green.cloud.ai.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.green.cloud.ai.api.dto.req.ReviewRelationPageReqVO;
import com.green.cloud.ai.api.dto.resp.ReviewRelationVO;
import com.green.cloud.ai.entity.ReviewRelation;
import com.green.cloud.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 * 智能评审报告关联表 Mapper 接口
 * </p>
 *
 * @author glei
 */
@Mapper
public interface ReviewRelationMapper extends BaseMapperX<ReviewRelation> {


    @Select("<script>" +
            "SELECT " +
            "rr.id                       AS id, " +
            "rr.ai_project_id            AS aiProjectId, " +
            "rr.original_project_id      AS originalProjectId, " +
            "rr.review_project_id        AS reviewProjectId, " +
            "rr.province_code            AS provinceCode, " +
            "rr.city_code                AS cityCode, " +
            "rr.district_code            AS districtCode, " +
            "rr.create_time              AS createTime, " +
            "pr.report_project_code      AS reportProjectCode, " +
            "pr.report_project_name      AS reportProjectName, " +
            "pr.report_item_type         AS reportItemType, " +
            "pr.create_type              AS createType, " +
            "pr.total_project_capacity   AS totalProjectCapacity, " +
            "pr.current_project_capacity AS currentProjectCapacity, " +
            "pr.capital_financial_rate   AS capitalFinancialRate, " +
            "pr.report_project_status    AS reportProjectStatus, " +
            "pr.report_url               AS reportUrl " +
            "FROM review_relation rr " +
            "LEFT JOIN project_relation pr " +
            "ON rr.ai_project_id = pr.ai_project_id " +
            "AND rr.review_project_id = pr.report_project_id " +
            "AND pr.deleted = 0 " +
            "AND pr.create_type = 3 " +
            "WHERE rr.deleted = 0 " +
            "<if test='pageReqVO.projectName != null and pageReqVO.projectName != \"\"'>" +
            "AND pr.report_project_name LIKE CONCAT('%', #{pageReqVO.projectName}, '%') " +
            "</if>" +
            "<if test='pageReqVO.projectCode != null and pageReqVO.projectCode != \"\"'>" +
            "AND pr.report_project_code LIKE CONCAT('%', #{pageReqVO.projectCode}, '%') " +
            "</if>" +
            "ORDER BY rr.create_time DESC" +
            "</script>")
    IPage<ReviewRelationVO> selectReviewRelationPage(
            IPage<ReviewRelation> page,
            @Param("pageReqVO") ReviewRelationPageReqVO pageReqVO);

}