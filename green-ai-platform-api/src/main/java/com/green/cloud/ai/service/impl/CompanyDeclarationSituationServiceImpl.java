package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.green.cloud.ai.api.dto.req.*;
import com.green.cloud.ai.api.dto.resp.DeclarationSituationVO;
import com.green.cloud.ai.api.dto.resp.DeclarationYearSummaryRespDTO;
import com.green.cloud.ai.entity.CompanyDeclarationSituation;
import com.green.cloud.ai.infrastructure.enums.DeclarationLevelEnum;
import com.green.cloud.ai.mapper.CompanyDeclarationSituationMapper;
import com.green.cloud.ai.service.CompanyDeclarationSituationService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 申报情况表 服务实现类
 * </p>
 *
 * @author glei
 */
@Slf4j
@Service
public class CompanyDeclarationSituationServiceImpl implements CompanyDeclarationSituationService {

    @Autowired
    private CompanyDeclarationSituationMapper declarationSituationMapper;

    /**
     * 校验数值字段是否至少有一个大于0
     */
    private void validateAtLeastOnePositive(BigDecimal windPowerQuota, BigDecimal photovoltaicQuota,
                                             BigDecimal baseProjectQuota, BigDecimal windPowerGridConnected,
                                             BigDecimal photovoltaicGridConnected) {
        // 将null转为0进行比较
        BigDecimal wind = windPowerQuota != null ? windPowerQuota : BigDecimal.ZERO;
        BigDecimal pv = photovoltaicQuota != null ? photovoltaicQuota : BigDecimal.ZERO;
        BigDecimal base = baseProjectQuota != null ? baseProjectQuota : BigDecimal.ZERO;
        BigDecimal windGrid = windPowerGridConnected != null ? windPowerGridConnected : BigDecimal.ZERO;
        BigDecimal pvGrid = photovoltaicGridConnected != null ? photovoltaicGridConnected : BigDecimal.ZERO;

        if (wind.compareTo(BigDecimal.ZERO) <= 0 && pv.compareTo(BigDecimal.ZERO) <= 0 &&
                base.compareTo(BigDecimal.ZERO) <= 0 && windGrid.compareTo(BigDecimal.ZERO) <= 0 &&
                pvGrid.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException(500, "风电指标、光伏指标、基地项目指标、风电并网规模、光伏并网规模至少有一个大于0");
        }
    }

    @Override
    @Transactional
    public Long saveDeclarationSituation(DeclarationSituationAddReqDTO addReqDTO) {
        // 校验至少有一个数值大于0
        validateAtLeastOnePositive(
                addReqDTO.getWindPowerQuota(),
                addReqDTO.getPhotovoltaicQuota(),
                addReqDTO.getBaseProjectQuota(),
                addReqDTO.getWindPowerGridConnected(),
                addReqDTO.getPhotovoltaicGridConnected()
        );

        // 校验同一企业同一年份同一级别是否重复
        checkDuplicate(addReqDTO.getCompanyId(), addReqDTO.getDeclarationLevel(), addReqDTO.getDeclarationYear(), null);

        CompanyDeclarationSituation entity = new CompanyDeclarationSituation();
        BeanUtils.copyProperties(addReqDTO, entity);

        declarationSituationMapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional
    public Boolean updateDeclarationSituationById(DeclarationSituationUpdateReqDTO updateReqDTO) {
        Long id = updateReqDTO.getId();
        CompanyDeclarationSituation entity = declarationSituationMapper.selectById(id);
        if (Objects.isNull(entity)) {
            throw new ServiceException(500, "申报情况数据不存在");
        }

        // 校验至少有一个数值大于0
        validateAtLeastOnePositive(
                updateReqDTO.getWindPowerQuota(),
                updateReqDTO.getPhotovoltaicQuota(),
                updateReqDTO.getBaseProjectQuota(),
                updateReqDTO.getWindPowerGridConnected(),
                updateReqDTO.getPhotovoltaicGridConnected()
        );

        // 如果年份或级别变更，校验是否重复
        Integer newYear = updateReqDTO.getDeclarationYear();
        String newLevel = updateReqDTO.getDeclarationLevel();
        if ((newYear != null && !newYear.equals(entity.getDeclarationYear())) ||
                (StringUtils.isNotBlank(newLevel) && !newLevel.equals(entity.getDeclarationLevel()))) {
            checkDuplicate(
                    entity.getCompanyId(),
                    newLevel != null ? newLevel : entity.getDeclarationLevel(),
                    newYear != null ? newYear : entity.getDeclarationYear(),
                    id
            );
        }

        BeanUtils.copyProperties(updateReqDTO, entity, "id", "companyId", "createTime", "updateTime", "deleted");
        declarationSituationMapper.updateById(entity);
        return true;
    }

    @Override
    @Transactional
    public Boolean deleteById(Long id) {
        CompanyDeclarationSituation entity = declarationSituationMapper.selectById(id);
        if (Objects.isNull(entity)) {
            log.warn("该id:{}数据不存在", id);
            return false;
        }
        declarationSituationMapper.deleteById(id);
        return true;
    }

    @Override
    @Transactional
    public Boolean deleteByCompanyId(Long companyId) {
        LambdaQueryWrapper<CompanyDeclarationSituation> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyDeclarationSituation::getCompanyId, companyId);
        wrapper.eq(CompanyDeclarationSituation::getDeleted, 0);
        List<CompanyDeclarationSituation> list = declarationSituationMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            log.warn("根据 companyId={} 未查询到申报情况数据", companyId);
            return false;
        }

        List<Long> ids = list.stream().map(CompanyDeclarationSituation::getId).toList();
        declarationSituationMapper.deleteBatchIds(ids);
        return true;
    }

    @Override
    public DeclarationSituationVO getDeclarationSituationById(Long id) {
        CompanyDeclarationSituation entity = declarationSituationMapper.selectById(id);
        if (Objects.isNull(entity)) {
            return null;
        }
        return buildDeclarationSituationVO(entity);
    }

    @Override
    public List<DeclarationSituationVO> getListByCompanyId(Long companyId) {
        LambdaQueryWrapper<CompanyDeclarationSituation> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyDeclarationSituation::getCompanyId, companyId);
        wrapper.eq(CompanyDeclarationSituation::getDeleted, 0);
        wrapper.orderByDesc(CompanyDeclarationSituation::getDeclarationYear);
        List<CompanyDeclarationSituation> list = declarationSituationMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        return list.stream().map(this::buildDeclarationSituationVO).collect(Collectors.toList());
    }

    @Override
    public List<DeclarationSituationVO> getListByCompanyIdAndLevel(Long companyId, String level) {
        LambdaQueryWrapper<CompanyDeclarationSituation> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyDeclarationSituation::getCompanyId, companyId);
        wrapper.eq(CompanyDeclarationSituation::getDeclarationLevel, level);
        wrapper.eq(CompanyDeclarationSituation::getDeleted, 0);
        wrapper.orderByDesc(CompanyDeclarationSituation::getDeclarationYear);
        List<CompanyDeclarationSituation> list = declarationSituationMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        return list.stream().map(this::buildDeclarationSituationVO).collect(Collectors.toList());
    }

    @Override
    public PageResult<DeclarationSituationVO> getDeclarationSituationPage(DeclarationSituationPageReqVO pageReqVO) {
        Page<CompanyDeclarationSituation> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<CompanyDeclarationSituation> wrapper = buildQueryWrapper(pageReqVO);
        wrapper.eq(CompanyDeclarationSituation::getDeleted, 0);
        wrapper.orderByDesc(CompanyDeclarationSituation::getDeclarationYear);

        Page<CompanyDeclarationSituation> pageResult = declarationSituationMapper.selectPage(page, wrapper);
        List<CompanyDeclarationSituation> records = pageResult.getRecords();

        if (CollectionUtils.isEmpty(records)) {
            return new PageResult<>(Collections.emptyList(), pageResult.getTotal());
        }

        List<DeclarationSituationVO> resultList = records.stream()
                .map(this::buildDeclarationSituationVO)
                .collect(Collectors.toList());
        return new PageResult<>(resultList, pageResult.getTotal());
    }

    @Override
    @Transactional
    public List<Long> batchSaveDeclarationSituation(List<DeclarationSituationAddReqDTO> addReqDTOList) {
        if (CollectionUtils.isEmpty(addReqDTOList)) {
            return Collections.emptyList();
        }

        List<Long> ids = new ArrayList<>();
        for (DeclarationSituationAddReqDTO addReqDTO : addReqDTOList) {
            Long id = saveDeclarationSituation(addReqDTO);
            ids.add(id);
        }
        return ids;
    }

    @Override
    public List<Integer> getYearsByCompanyIdAndLevel(Long companyId, String level) {
        return declarationSituationMapper.selectYearsByCompanyIdAndLevel(companyId, level);
    }

    @Override
    public List<DeclarationYearSummaryRespDTO> summaryByYear(Long companyId, String level) {
        // 获取所有数据
        List<DeclarationSituationVO> list = getListByCompanyIdAndLevel(companyId, level);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        // 按年份分组汇总
        Map<Integer, List<DeclarationSituationVO>> yearMap = list.stream()
                .collect(Collectors.groupingBy(DeclarationSituationVO::getDeclarationYear));

        List<DeclarationYearSummaryRespDTO> result = new ArrayList<>();
        for (Map.Entry<Integer, List<DeclarationSituationVO>> entry : yearMap.entrySet()) {
            Integer year = entry.getKey();
            List<DeclarationSituationVO> detailList = entry.getValue();

            DeclarationYearSummaryRespDTO summary = new DeclarationYearSummaryRespDTO();
            summary.setDeclarationYear(year);
            summary.setDetailList(detailList);

            // 汇总各项指标
            BigDecimal totalWindQuota = BigDecimal.ZERO;
            BigDecimal totalPvQuota = BigDecimal.ZERO;
            BigDecimal totalBaseQuota = BigDecimal.ZERO;
            BigDecimal totalWindGrid = BigDecimal.ZERO;
            BigDecimal totalPvGrid = BigDecimal.ZERO;

            for (DeclarationSituationVO vo : detailList) {
                totalWindQuota = totalWindQuota.add(vo.getWindPowerQuota() != null ? vo.getWindPowerQuota() : BigDecimal.ZERO);
                totalPvQuota = totalPvQuota.add(vo.getPhotovoltaicQuota() != null ? vo.getPhotovoltaicQuota() : BigDecimal.ZERO);
                totalBaseQuota = totalBaseQuota.add(vo.getBaseProjectQuota() != null ? vo.getBaseProjectQuota() : BigDecimal.ZERO);
                totalWindGrid = totalWindGrid.add(vo.getWindPowerGridConnected() != null ? vo.getWindPowerGridConnected() : BigDecimal.ZERO);
                totalPvGrid = totalPvGrid.add(vo.getPhotovoltaicGridConnected() != null ? vo.getPhotovoltaicGridConnected() : BigDecimal.ZERO);
            }

            summary.setTotalWindPowerQuota(totalWindQuota);
            summary.setTotalPhotovoltaicQuota(totalPvQuota);
            summary.setTotalBaseProjectQuota(totalBaseQuota);
            summary.setTotalWindPowerGridConnected(totalWindGrid);
            summary.setTotalPhotovoltaicGridConnected(totalPvGrid);

            result.add(summary);
        }

        // 按年份降序排序
        result.sort((a, b) -> b.getDeclarationYear().compareTo(a.getDeclarationYear()));
        return result;
    }

    /**
     * 校验同一企业同一年份同一级别是否重复
     */
    private void checkDuplicate(Long companyId, String level, Integer year, Long excludeId) {
        LambdaQueryWrapper<CompanyDeclarationSituation> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyDeclarationSituation::getCompanyId, companyId);
        wrapper.eq(CompanyDeclarationSituation::getDeclarationLevel, level);
        wrapper.eq(CompanyDeclarationSituation::getDeclarationYear, year);
        wrapper.eq(CompanyDeclarationSituation::getDeleted, 0);
        if (excludeId != null) {
            wrapper.ne(CompanyDeclarationSituation::getId, excludeId);
        }
        Long count = declarationSituationMapper.selectCount(wrapper);
        if (count > 0) {
            String levelName = DeclarationLevelEnum.getByCode(level) != null 
                    ? DeclarationLevelEnum.getByCode(level).getName() : level;
            throw new ServiceException(500, "该企业 " + year + " 年" + levelName + "级别申报情况已存在");
        }
    }

    /**
     * 构建VO
     */
    private DeclarationSituationVO buildDeclarationSituationVO(CompanyDeclarationSituation entity) {
        DeclarationSituationVO vo = new DeclarationSituationVO();
        BeanUtils.copyProperties(entity, vo);

        DeclarationLevelEnum levelEnum = DeclarationLevelEnum.getByCode(entity.getDeclarationLevel());
        if (levelEnum != null) {
            vo.setDeclarationLevelName(levelEnum.getName());
        }

        return vo;
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<CompanyDeclarationSituation> buildQueryWrapper(DeclarationSituationPageReqVO pageReqVO) {
        LambdaQueryWrapper<CompanyDeclarationSituation> wrapper = Wrappers.lambdaQuery();

        if (pageReqVO.getCompanyId() != null) {
            wrapper.eq(CompanyDeclarationSituation::getCompanyId, pageReqVO.getCompanyId());
        }

        if (StringUtils.isNotBlank(pageReqVO.getDeclarationLevel())) {
            wrapper.eq(CompanyDeclarationSituation::getDeclarationLevel, pageReqVO.getDeclarationLevel());
        }

        if (pageReqVO.getDeclarationYear() != null) {
            wrapper.eq(CompanyDeclarationSituation::getDeclarationYear, pageReqVO.getDeclarationYear());
        }

        if (pageReqVO.getDeclarationYearStart() != null) {
            wrapper.ge(CompanyDeclarationSituation::getDeclarationYear, pageReqVO.getDeclarationYearStart());
        }

        if (pageReqVO.getDeclarationYearEnd() != null) {
            wrapper.le(CompanyDeclarationSituation::getDeclarationYear, pageReqVO.getDeclarationYearEnd());
        }

        return wrapper;
    }
}