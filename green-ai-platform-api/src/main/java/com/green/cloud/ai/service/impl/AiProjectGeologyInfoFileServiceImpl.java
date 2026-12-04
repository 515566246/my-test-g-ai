package com.green.cloud.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.GeologyInfoFileAddReqDTO;
import com.green.cloud.ai.api.dto.req.GeologyTowerImageDTO;
import com.green.cloud.ai.api.dto.resp.GeologyInfoGroupRespDTO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.infrastructure.client.GeologyParseClient;
import com.green.cloud.ai.infrastructure.configuration.GeologyParseConfig;
import com.green.cloud.ai.entity.AiProjectGeologyInfoFile;
import com.green.cloud.ai.enums.geography.GeologyDataCategoryEnum;
import com.green.cloud.ai.enums.geography.GeologyFileTypeTagEnum;
import com.green.cloud.ai.enums.geography.GeologyParseStatusEnum;
import com.green.cloud.ai.mapper.AiProjectGeologyInfoFileMapper;
import com.green.cloud.ai.service.AiProjectGeologyInfoFileService;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.util.json.JsonUtil;
import com.green.cloud.framework.common.util.json.JsonUtils;
import com.green.cloud.obs.FileManageApi;
import com.green.cloud.product.shanxi.AiProjectGeologyInfoFileFeign;
import com.green.cloud.product.shanxi.dto.SXCreateGeographyRespDTO;
import com.green.cloud.product.shanxi.dto.SXCreateGeologyReqVO;
import com.green.cloud.product.shanxi.dto.SXCreateGeologyRespDTO;
import com.green.cloud.product.shanxi.dto.SXSaveGeoFileVO;
import com.green.cloud.wind.api.WindTowerApi;
import com.green.cloud.wind.dto.resp.ParseWindTowerDTO;
import com.green.cloud.wind.dto.resp.ParseWindTowerRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * AI项目地质资料文件服务实现
 * </p>
 */
@Service
@Slf4j
public class AiProjectGeologyInfoFileServiceImpl extends ServiceImpl<AiProjectGeologyInfoFileMapper, AiProjectGeologyInfoFile>
        implements AiProjectGeologyInfoFileService {

    @Resource
    private AiProjectGeologyInfoFileMapper aiProjectGeologyInfoFileMapper;
    @Resource
    private AiProjectGeologyInfoFileFeign aiProjectGeologyInfoFileFeign;
    @Resource
    private AiProjectService aiProjectService;
    @Resource
    private WindTowerApi windTowerApi;
    @Resource
    private GeologyParseClient geologyParseClient;
    @Resource
    private GeologyParseConfig geologyParseConfig;
    @Resource
    private FileManageApi fileManageApi;


    @Override
    public Long addItem(GeologyInfoFileAddReqDTO reqDTO) {
        GeologyDataCategoryEnum category = GeologyDataCategoryEnum.of(reqDTO.getDataCategory());
        if (category == null) {
            throw new ServiceException(400, "非法的板块类别: " + reqDTO.getDataCategory());
        }
        if (StrUtil.isBlank(reqDTO.getFilePath())) {
            throw new ServiceException(400, "文件条目必须填写存储路径");
        }

        if (isGeologyOrTerrain(reqDTO.getFileTypeTag())) {
            LambdaQueryWrapper<AiProjectGeologyInfoFile> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AiProjectGeologyInfoFile::getAiProjectId, reqDTO.getAiProjectId());
            wrapper.eq(AiProjectGeologyInfoFile::getFileTypeTag, reqDTO.getFileTypeTag());
            List<AiProjectGeologyInfoFile> aiProjectGeologyInfoFiles = aiProjectGeologyInfoFileMapper.selectList(wrapper);
            if (!CollUtil.isEmpty(aiProjectGeologyInfoFiles)) {
                throw new ServiceException(400, "地勘报告或者地形图需要保持唯一");
            }
        }


        AiProjectGeologyInfoFile entity = new AiProjectGeologyInfoFile()
                .setAiProjectId(reqDTO.getAiProjectId())
                .setDataCategory(category.getCategory())
                .setFileTypeTag(reqDTO.getFileTypeTag())
                .setFileName(reqDTO.getFileName())
                .setFilePath(reqDTO.getFilePath())
                .setFileSuffix(reqDTO.getFileSuffix())
                .setNotes(reqDTO.getNotes());
        if (Boolean.TRUE.equals(reqDTO.getNeedParse())) {
            entity.setParseStatus(GeologyParseStatusEnum.UPLOADED.getStatus());
        }
        save(entity);
        AiProject aiProject = aiProjectService.getAiProject(reqDTO.getAiProjectId());
        // 测风塔文件: 同事务落对应的图片行, parent_id 指向测风塔文件
        if (CollUtil.isNotEmpty(reqDTO.getImageList())) {
            List<AiProjectGeologyInfoFile> images = reqDTO.getImageList().stream()
                    .map(img -> new AiProjectGeologyInfoFile()
                            .setAiProjectId(entity.getAiProjectId())
                            .setDataCategory(entity.getDataCategory())
                            .setFileTypeTag(GeologyFileTypeTagEnum.WIND_TOWER_IMAGE.getTag())
                            .setFileName(img.getFileName())
                            .setFilePath(img.getFilePath())
                            .setFileSuffix(img.getFileSuffix())
                            .setParentId(entity.getId()))
                    .collect(Collectors.toList());
            saveBatch(images);
            ParseWindTowerDTO parseWindTowerDTO = new ParseWindTowerDTO();
            parseWindTowerDTO.setFilePath(entity.getFilePath());
            parseWindTowerDTO.setProjectId(aiProject.getId());
            List<String> collect = reqDTO.getImageList().stream().map(GeologyTowerImageDTO::getFilePath).collect(Collectors.toList());
            parseWindTowerDTO.setImageList(collect);
            parseWindTowerDTO.setSource("陕西项目上传测风塔文件保存");
            CommonResult<ParseWindTowerRespDTO> parseWindTowerRespDTOCommonResult = windTowerApi.parseSaveWindTower(parseWindTowerDTO);
            ParseWindTowerRespDTO checkedData = parseWindTowerRespDTOCommonResult.getCheckedData();
            if (Objects.nonNull(checkedData)) {
                entity.setRefLibraryId(checkedData.getId());
                entity.setRefLibraryCode(checkedData.getCode());
            }
            //解析新增测风塔数据
            entity.setParseStatus(GeologyParseStatusEnum.SUCCESS.getStatus());
        }
        if (isGeologyOrTerrain(reqDTO.getFileTypeTag())) {
            SXCreateGeologyRespDTO checkedData = syncToSx(aiProject, reqDTO.getFileTypeTag(), reqDTO.getFilePath());
            if (Objects.nonNull(checkedData)) {
                entity.setRefLibraryId(checkedData.getGeologyId());
                entity.setRefLibraryCode(checkedData.getGeologyCode());
            }
        }
        //增加环评 增加水保 增加接入报告 解析数据
        if (GeologyFileTypeTagEnum.EIA_REPORT.getTag().equals(reqDTO.getFileTypeTag())
                || GeologyFileTypeTagEnum.SOIL_WATER_REPORT.getTag().equals(reqDTO.getFileTypeTag())
                || GeologyFileTypeTagEnum.ACCESS_REPORT.getTag().equals(reqDTO.getFileTypeTag())) {
            SXSaveGeoFileVO sxSaveGeoFileVO = new SXSaveGeoFileVO();
            sxSaveGeoFileVO.setFilePath(reqDTO.getFilePath());
            sxSaveGeoFileVO.setAffiliationCode(aiProject.getDistrict());
            sxSaveGeoFileVO.setDistrictCode(aiProject.getCity());
            sxSaveGeoFileVO.setSxProjectId(aiProject.getId());
            sxSaveGeoFileVO.setFileType(reqDTO.getFileTypeTag());
            CommonResult<SXCreateGeographyRespDTO> sxCreateGeographyRespDTOCommonResult = aiProjectGeologyInfoFileFeign.saveSxGeographyFileInfo(sxSaveGeoFileVO);
            SXCreateGeographyRespDTO checkedData = sxCreateGeographyRespDTOCommonResult.getCheckedData();
            if (Objects.nonNull(checkedData)) {
                entity.setRefLibraryId(checkedData.getId());
                entity.setRefLibraryCode(checkedData.getCode());
            }
            log.info("增加环评 增加水保 增加接入报告 解析数据 成功 saveSxGeographyFileInfo:{}", JsonUtil.obj2json(sxSaveGeoFileVO));
        }
        updateById(entity);
        return entity.getId();
    }

    @Override
    public List<GeologyInfoGroupRespDTO> listGroupedByProject(Long aiProjectId) {
        List<AiProjectGeologyInfoFile> all = list(Wrappers.<AiProjectGeologyInfoFile>lambdaQuery()
                .eq(AiProjectGeologyInfoFile::getAiProjectId, aiProjectId)
                .orderByDesc(AiProjectGeologyInfoFile::getCreateTime));

        // 测风塔图片行(parent_id非空)聚合到所属测风塔文件下, 不单独出现在板块列表
        Map<Long, List<AiProjectGeologyInfoFile>> imagesByParent = all.stream()
                .filter(item -> item.getParentId() != null)
                .collect(Collectors.groupingBy(AiProjectGeologyInfoFile::getParentId));
        List<AiProjectGeologyInfoFile> topLevel = all.stream()
                .filter(item -> item.getParentId() == null)
                .collect(Collectors.toList());
        topLevel.forEach(item -> item.setImageList(
                imagesByParent.getOrDefault(item.getId(), new ArrayList<>())));
        Map<String, List<AiProjectGeologyInfoFile>> grouped = topLevel.stream()
                .collect(Collectors.groupingBy(AiProjectGeologyInfoFile::getDataCategory));

        // 5 个板块固定顺序返回，空板块 fileList 为空列表，前端直接渲染"暂无数据"
        List<GeologyInfoGroupRespDTO> result = new ArrayList<>();
        for (GeologyDataCategoryEnum category : GeologyDataCategoryEnum.values()) {
            GeologyInfoGroupRespDTO group = new GeologyInfoGroupRespDTO();
            group.setDataCategory(category.getCategory());
            group.setDataCategoryDesc(category.getDesc());
            group.setFileList(grouped.getOrDefault(category.getCategory(), new ArrayList<>()));
            result.add(group);
        }
        return result;
    }

    @Override
    public void deleteItem(Long id) {
        AiProjectGeologyInfoFile aiProjectGeologyInfoFile = aiProjectGeologyInfoFileMapper.selectById(id);
        if (isGeologyOrTerrain(aiProjectGeologyInfoFile.getFileTypeTag())) {
            aiProjectGeologyInfoFileFeign.deleteGeologyBySxProjectId(aiProjectGeologyInfoFile.getAiProjectId());
        }
        if (GeologyFileTypeTagEnum.EIA_REPORT.getTag().equals(aiProjectGeologyInfoFile.getFileTypeTag())
                || GeologyFileTypeTagEnum.SOIL_WATER_REPORT.getTag().equals(aiProjectGeologyInfoFile.getFileTypeTag())
                || GeologyFileTypeTagEnum.ACCESS_REPORT.getTag().equals(aiProjectGeologyInfoFile.getFileTypeTag())) {
            SXSaveGeoFileVO sxSaveGeoFileVO = new SXSaveGeoFileVO();
            sxSaveGeoFileVO.setSxProjectId(aiProjectGeologyInfoFile.getAiProjectId());
            sxSaveGeoFileVO.setFileType(aiProjectGeologyInfoFile.getFileTypeTag());
            aiProjectGeologyInfoFileFeign.deleteSxGeographyFileInfo(sxSaveGeoFileVO);
        }
        if (GeologyFileTypeTagEnum.WIND_TOWER.getTag().equals(aiProjectGeologyInfoFile.getFileTypeTag())) {
            //删除测风塔数据
            aiProjectGeologyInfoFileFeign.deleteSxGeographyWindTowerFile(aiProjectGeologyInfoFile.getAiProjectId());

        }
        // 级联删除子图片行(测风塔图片)
        remove(Wrappers.<AiProjectGeologyInfoFile>lambdaQuery()
                .eq(AiProjectGeologyInfoFile::getParentId, id));
        removeById(id);
    }

    @Override
    public void addTowerImages(Long towerFileId, List<GeologyTowerImageDTO> imageList) {
        AiProjectGeologyInfoFile towerFile = getById(towerFileId);
        if (towerFile == null) {
            throw new ServiceException(400, "测风塔文件不存在: " + towerFileId);
        }
        if (CollUtil.isEmpty(imageList)) {
            throw new ServiceException(400, "图片列表不能为空");
        }
        List<AiProjectGeologyInfoFile> images = imageList.stream()
                .map(img -> new AiProjectGeologyInfoFile()
                        .setAiProjectId(towerFile.getAiProjectId())
                        .setDataCategory(towerFile.getDataCategory())
                        .setFileTypeTag(GeologyFileTypeTagEnum.WIND_TOWER_IMAGE.getTag())
                        .setFileName(img.getFileName())
                        .setFilePath(img.getFilePath())
                        .setFileSuffix(img.getFileSuffix())
                        .setParentId(towerFileId))
                .collect(Collectors.toList());
        saveBatch(images);
    }

    @Override
    public void startParse(Long id) {
        AiProjectGeologyInfoFile entity = getById(id);
        if (entity == null) {
            throw new ServiceException(400, "条目不存在: " + id);
        }
        if (StrUtil.isBlank(entity.getParseStatus())) {
            throw new ServiceException(400, "该条目不需要解析");
        }
        GeologyParseStatusEnum current = GeologyParseStatusEnum.of(entity.getParseStatus());
        if (current == GeologyParseStatusEnum.PARSING) {
            throw new ServiceException(400, "解析进行中，请勿重复触发");
        }
        // 解析服务要求传入业务系统地质数据ID，缺失说明尚未同步到外部库
        if (entity.getRefLibraryId() == null) {
            throw new ServiceException(400, "缺少地质数据ID(refLibraryId)，无法发起解析: " + id);
        }
        CommonResult<String> objectKeyTempUrl = fileManageApi.getObjectKeyTempUrl(entity.getFilePath());
        boolean accepted = geologyParseClient.submitParse(objectKeyTempUrl.getCheckedData(), entity.getAiProjectId(), entity.getRefLibraryId());
        if (!accepted) {
            throw new ServiceException(500, "解析服务调用失败: " + id);
        }
        // 调用成功后流转到解析中
        updateById(new AiProjectGeologyInfoFile()
                .setId(id)
                .setParseStatus(GeologyParseStatusEnum.PARSING.getStatus()));
    }

    @Override
    public void updateFilePath(Long id, String filePath) {
        if (StrUtil.isBlank(filePath)) {
            throw new ServiceException(400, "存储路径不能为空");
        }
        AiProjectGeologyInfoFile entity = getById(id);
        if (entity == null) {
            throw new ServiceException(400, "条目不存在: " + id);
        }
        updateById(new AiProjectGeologyInfoFile().setId(id).setFilePath(filePath));
        AiProject aiProject = aiProjectService.getAiProject(entity.getAiProjectId());
        if (isGeologyOrTerrain(entity.getFileTypeTag())) {
            syncToSx(aiProject, entity.getFileTypeTag(), filePath);
        }
        //增加环评 增加水保 增加接入报告 解析数据
        if (GeologyFileTypeTagEnum.EIA_REPORT.getTag().equals(entity.getFileTypeTag())
                || GeologyFileTypeTagEnum.SOIL_WATER_REPORT.getTag().equals(entity.getFileTypeTag())
                || GeologyFileTypeTagEnum.ACCESS_REPORT.getTag().equals(entity.getFileTypeTag())) {
            SXSaveGeoFileVO sxSaveGeoFileVO = new SXSaveGeoFileVO();
            sxSaveGeoFileVO.setFilePath(entity.getFilePath());
            sxSaveGeoFileVO.setAffiliationCode(aiProject.getDistrict());
            sxSaveGeoFileVO.setDistrictCode(aiProject.getCity());
            sxSaveGeoFileVO.setSxProjectId(aiProject.getId());
            sxSaveGeoFileVO.setFileType(entity.getFileTypeTag());
            aiProjectGeologyInfoFileFeign.saveSxGeographyFileInfo(sxSaveGeoFileVO);
            log.info("增加环评 增加水保 增加接入报告 解析数据 成功 saveSxGeographyFileInfo:{}", JsonUtil.obj2json(sxSaveGeoFileVO));
        }
    }

    @Override
    public void handleParseResult(Long aiProjectId, String parseStatus, Long refLibraryId) {
        GeologyParseStatusEnum status = GeologyParseStatusEnum.of(parseStatus);
        if (status == null || status == GeologyParseStatusEnum.UPLOADED || status == GeologyParseStatusEnum.PARSING) {
            throw new ServiceException(400, "非法的解析结果状态: " + parseStatus);
        }
        boolean updated = update(Wrappers.<AiProjectGeologyInfoFile>lambdaUpdate()
                .eq(AiProjectGeologyInfoFile::getAiProjectId, aiProjectId)
                //.eq(AiProjectGeologyInfoFile::getParseStatus, GeologyParseStatusEnum.PARSING.getStatus())
                .set(AiProjectGeologyInfoFile::getParseStatus, status.getStatus())
                // 解析成功且外部库已生成数据时, 回填外部库数据ID
                .set(AiProjectGeologyInfoFile::getRefLibraryId,
                        status == GeologyParseStatusEnum.SUCCESS ? refLibraryId : null));
        if (!updated) {
            throw new ServiceException(400, "状态流转失败，条目不存在或不在解析中: " + aiProjectId);
        }
    }

    /**
     * 是否地勘报告/场区地形图（这两类项目内唯一，且需要同步到陕西外部库）
     */
    private boolean isGeologyOrTerrain(String fileTypeTag) {
        return GeologyFileTypeTagEnum.SITE_TERRAIN_MAP.getTag().equals(fileTypeTag)
                || GeologyFileTypeTagEnum.GEOLOGY_REPORT.getTag().equals(fileTypeTag);
    }

    /**
     * 同步地勘/地形文件到陕西外部库，返回外部库生成的数据（未生成则为 null）
     */
    private SXCreateGeologyRespDTO syncToSx(AiProject aiProject, String fileTypeTag, String filePath) {
        SXCreateGeologyReqVO reqVO = new SXCreateGeologyReqVO();
        if (GeologyFileTypeTagEnum.GEOLOGY_REPORT.getTag().equals(fileTypeTag)) {
            reqVO.setGeologyFilePath(filePath);
        }
        if (GeologyFileTypeTagEnum.SITE_TERRAIN_MAP.getTag().equals(fileTypeTag)) {
            reqVO.setTerrainFilePath(filePath);
        }
        reqVO.setSxProjectId(aiProject.getId());

        reqVO.setCoordinate(JsonUtils.toJsonString(aiProject.getCoordinate()));
        reqVO.setAffiliationCode(aiProject.getDistrict());
        reqVO.setDistrictCode(aiProject.getCity());
        CommonResult<SXCreateGeologyRespDTO> result = aiProjectGeologyInfoFileFeign.saveSxGeology(reqVO);
        log.info("陕西项目保存地质地形数据:{}", result);
        return result.getCheckedData();
    }
}
