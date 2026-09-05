package com.green.cloud.ai.mapper;

import com.green.cloud.ai.entity.CompanyDeclarationSituation;
import com.green.cloud.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 申报情况表 Mapper 接口
 * </p>
 *
 * @author glei
 */
@Mapper
public interface CompanyDeclarationSituationMapper extends BaseMapperX<CompanyDeclarationSituation> {

    /**
     * 获取企业某级别下所有申报年份
     */
    @Select("SELECT DISTINCT declaration_year FROM company_declaration_situation " +
            "WHERE company_id = #{companyId} AND declaration_level = #{level} AND deleted = 0 " +
            "ORDER BY declaration_year DESC")
    List<Integer> selectYearsByCompanyIdAndLevel(@Param("companyId") Long companyId,
                                                   @Param("level") String level);
}