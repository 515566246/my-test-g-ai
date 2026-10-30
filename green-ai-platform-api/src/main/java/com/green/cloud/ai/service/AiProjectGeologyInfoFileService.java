package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.GeologyInfoFileAddReqDTO;
import com.green.cloud.ai.api.dto.req.GeologyTowerImageDTO;
import com.green.cloud.ai.api.dto.resp.GeologyInfoGroupRespDTO;
import com.green.cloud.ai.entity.AiProjectGeologyInfoFile;

import java.util.List;

/**
 * <p>
 * AI项目地质资料文件服务
 * </p>
 */
public interface AiProjectGeologyInfoFileService extends IService<AiProjectGeologyInfoFile> {

    /**
     * 添加条目（文件 / 外部库引用）
     * 地勘/地形类文件（needParse=true）落库后置解析状态 UPLOADED，等待解析触发
     *
     * @return 新条目ID
     */
    Long addItem(GeologyInfoFileAddReqDTO reqDTO);

    /**
     * 按项目查询全部板块（5 个板块固定顺序返回，空板块 fileList 为空列表）
     */
    List<GeologyInfoGroupRespDTO> listGroupedByProject(Long aiProjectId);

    /**
     * 删除条目（逻辑删除, 级联删除其子图片行）
     */
    void deleteItem(Long id);

    /**
     * 为已有测风塔文件追加图片（一塔可对应一张或多张图片）
     */
    void addTowerImages(Long towerFileId, List<GeologyTowerImageDTO> imageList);

    /**
     * 触发解析（首次解析 / 失败重试），状态置 PARSING
     * 实际调用外部解析服务的动作由后续解析链路接入，这里只负责状态流转入口
     */
    void startParse(Long id);

    /**
     * 根据条目ID更新文件存储路径
     */
    void updateFilePath(Long id, String filePath);

    /**
     * 解析结果写回（外部服务回调）：SUCCESS / FAILED
     * 解析成功且外部库生成了对应数据时，同时回填 refLibraryId
     */
    void handleParseResult(Long id, String parseStatus, Long refLibraryId);
}
