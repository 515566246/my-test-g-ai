package com.green.cloud.ai.mapper;

import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 项目关联关系表：用于AI项目与外部可研项目的关联绑定 Mapper 接口
 * </p>
 *
 * @author xq
 * @since 2026-07-14
 */
@Mapper
public interface ProjectRelationMapper extends BaseMapperX<ProjectRelation> {

}
