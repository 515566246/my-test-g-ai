package com.green.cloud.ai.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.green.cloud.ai.api.dto.req.ReviewRelationPageReqVO;
import com.green.cloud.ai.api.dto.resp.ReviewRelationVO;
import com.green.cloud.ai.entity.ReviewRelation;
import com.green.cloud.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 智能评审报告关联表 Mapper 接口
 * </p>
 *
 * @author glei
 */
@Mapper
public interface ReviewRelationMapper extends BaseMapperX<ReviewRelation> {

    IPage<ReviewRelationVO> selectReviewRelationPage(
            IPage<ReviewRelation> page,
            @Param("pageReqVO") ReviewRelationPageReqVO pageReqVO);

}