package com.green.cloud.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.GeologyInfoFileAddReqDTO;
import com.green.cloud.ai.api.dto.req.GeologyTowerImageDTO;
import com.green.cloud.ai.api.dto.resp.GeologyInfoGroupRespDTO;
import com.green.cloud.ai.entity.AiProjectGeologyInfoFile;
import com.green.cloud.ai.enums.GeologyDataCategoryEnum;
import com.green.cloud.ai.enums.GeologyFileTypeTagEnum;
import com.green.cloud.ai.enums.GeologyParseStatusEnum;
import com.green.cloud.ai.mapper.AiProjectGeologyInfoFileMapper;
import com.green.cloud.ai.service.AiProjectGeologyInfoFileService;
import com.green.cloud.framework.common.exception.ServiceException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * AI项目地质资料文件服务实现
 * </p>
 */
@Service
public class AiProjectGeologyInfoFileServiceImpl extends ServiceImpl<AiProjectGeologyInfoFileMapper, AiProjectGeologyInfoFile>
        implements AiProjectGeologyInfoFileService {

    @Override
    public Long addItem(GeologyInfoFileAddReqDTO reqDTO) {
        GeologyDataCategoryEnum category = GeologyDataCategoryEnum.of(reqDTO.getDataCategory());
        if (category == null) {
            throw new ServiceException(400, "非法的板块类别: " + reqDTO.getDataCategory());
        }
        if (StrUtil.isBlank(reqDTO.getFilePath())) {
            throw new ServiceException(400, "文件条目必须填写存储路径");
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
        }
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
        // TODO 解析触发点：接入外部解析服务后，在这里发起调用；当前只做状态流转
        updateById(new AiProjectGeologyInfoFile()
                .setId(id)
                .setParseStatus(GeologyParseStatusEnum.PARSING.getStatus()));
    }

    @Override
    public void handleParseResult(Long id, String parseStatus, Long refLibraryId) {
        GeologyParseStatusEnum status = GeologyParseStatusEnum.of(parseStatus);
        if (status == null || status == GeologyParseStatusEnum.UPLOADED || status == GeologyParseStatusEnum.PARSING) {
            throw new ServiceException(400, "非法的解析结果状态: " + parseStatus);
        }
        boolean updated = update(Wrappers.<AiProjectGeologyInfoFile>lambdaUpdate()
                .eq(AiProjectGeologyInfoFile::getId, id)
                .eq(AiProjectGeologyInfoFile::getParseStatus, GeologyParseStatusEnum.PARSING.getStatus())
                .set(AiProjectGeologyInfoFile::getParseStatus, status.getStatus())
                // 解析成功且外部库已生成数据时, 回填外部库数据ID
                .set(AiProjectGeologyInfoFile::getRefLibraryId,
                        status == GeologyParseStatusEnum.SUCCESS ? refLibraryId : null));
        if (!updated) {
            throw new ServiceException(400, "状态流转失败，条目不存在或不在解析中: " + id);
        }
    }
}
