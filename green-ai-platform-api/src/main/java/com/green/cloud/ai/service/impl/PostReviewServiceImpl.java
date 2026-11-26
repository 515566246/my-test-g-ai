package com.green.cloud.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.csv.CsvData;
import cn.hutool.core.text.csv.CsvRow;
import cn.hutool.core.text.csv.CsvUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.PostReviewPageReqVO;
import com.green.cloud.ai.controller.dto.PostReviewSaveOrUpDateDTO;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.entity.PostReview;
import com.green.cloud.ai.entity.PostReviewDevice;
import com.green.cloud.ai.entity.PostReviewDeviceScadaData;
import com.green.cloud.ai.entity.PostReviewFile;
import com.green.cloud.ai.enums.PostReviewFileEnum;
import com.green.cloud.ai.enums.report.ReportSourceTypeEnum;
import com.green.cloud.ai.enums.report.ReportTypeEnum;
import com.green.cloud.ai.mapper.PostReviewMapper;
import com.green.cloud.ai.service.AiProjectReportService;
import com.green.cloud.ai.service.PostReviewDeviceScadaDataService;
import com.green.cloud.ai.service.PostReviewDeviceService;
import com.green.cloud.ai.service.PostReviewFileService;
import com.green.cloud.ai.service.PostReviewService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.obs.FileManageApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 后评价 服务实现类
 */
@Slf4j
@Service
public class PostReviewServiceImpl extends ServiceImpl<PostReviewMapper, PostReview>
        implements PostReviewService {

    @Resource
    private PostReviewFileService postReviewFileService;

    @Resource
    private AiProjectReportService aiProjectReportService;

    @Resource
    private FileManageApi fileManageApi;

    @Resource
    private RestTemplate restTemplate;

    @Resource
    private PostReviewDeviceService postReviewDeviceService;

    @Resource
    private PostReviewDeviceScadaDataService postReviewDeviceScadaDataService;

    @Override
    @Transactional
    public Long createPostReview(PostReviewSaveOrUpDateDTO postReviewSaveDTO) {
        if (postReviewSaveDTO.getAiProjectId() == null) {
            throw new ServiceException(400, "新增参数缺少ai项目ID");
        }

        // 1. 保存后评价主表
        PostReview entity = new PostReview();
        BeanUtils.copyProperties(postReviewSaveDTO, entity);
        save(entity);
        Long postReviewId = entity.getId();

        // 2. 保存资料文件
        saveFiles(postReviewId, postReviewSaveDTO.getPostFileList());

        // 3.在 ai_project_report 创建关联关系数据（后评价报告）
        createReportRelation(postReviewSaveDTO.getAiProjectId(), postReviewId);

        return postReviewId;
    }

    @Override
    @Transactional
    public void updatePostReview(PostReviewSaveOrUpDateDTO postReviewUpdateDTO) {
        if (postReviewUpdateDTO.getPostReviewId() == null) {
            throw new ServiceException(400, "更新参数缺少ID");
        }
        if (getById(postReviewUpdateDTO.getPostReviewId()) == null) {
            throw new ServiceException(400, "后评价不存在: " + postReviewUpdateDTO.getPostReviewId());
        }

        // 1. 更新后评价主表
        PostReview entity = new PostReview();
        BeanUtils.copyProperties(postReviewUpdateDTO, entity);
        entity.setId(postReviewUpdateDTO.getPostReviewId());
        updateById(entity);

        // 2. 文件有更新时（saveOrUpdateFlag=1），按文件类型先删除再新增
        updateFiles(postReviewUpdateDTO.getPostReviewId(), postReviewUpdateDTO.getPostFileList());
    }

    @Override
    public void deletePostReview(Long id) {
        if (getById(id) == null) {
            throw new ServiceException(400, "后评价不存在: " + id);
        }
        removeById(id);
    }

    @Override
    public PostReview getPostReview(Long id) {
        PostReview entity = getById(id);
        if (entity == null) {
            throw new ServiceException(400, "后评价不存在: " + id);
        }
        return entity;
    }

    @Override
    public PageResult<PostReview> getPostReviewPage(PostReviewPageReqVO pageReqVO) {
        Page<PostReview> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<PostReview> wrapper = new LambdaQueryWrapper<PostReview>()
                .eq(pageReqVO.getDeviceCode() != null, PostReview::getDeviceCode, pageReqVO.getDeviceCode())
                .orderByDesc(PostReview::getId);
        Page<PostReview> pageResult = page(page, wrapper);
        List<PostReview> records = pageResult.getRecords();
        return new PageResult<>(records, pageResult.getTotal());
    }

    @Override
    public void parsePostReviewFiles(Long postReviewId) {
        if (postReviewId == null || getById(postReviewId) == null) {
            throw new ServiceException(400, "后评价不存在: " + postReviewId);
        }
        List<PostReviewFile> files = postReviewFileService.listByPostReviewId(postReviewId);
        if (CollUtil.isEmpty(files)) {
            return;
        }
        Map<Integer, List<PostReviewFile>> filesByType = files.stream()
                .collect(Collectors.groupingBy(PostReviewFile::getFileType));
        // 枚举顺序即解析顺序：先落风机坐标(3)，再按设备匹配Scada数据(4)
        for (PostReviewFileEnum fileType : PostReviewFileEnum.values()) {
            List<PostReviewFile> typeFiles = filesByType.get(fileType.getCode());
            if (CollUtil.isEmpty(typeFiles)) {
                continue;
            }
            parseFileList(postReviewId, fileType, typeFiles);
        }
    }

    /**
     * 按文件类型解析同组文件，新增类型在此追加 case
     */
    private void parseFileList(Long postReviewId, PostReviewFileEnum fileType, List<PostReviewFile> files) {
        switch (fileType) {
            case SCADA_DEVICE_COORDINATE_MAPPING:
                for (PostReviewFile file : files) {
                    try {
                        parseDeviceFile(postReviewId, downloadFile(file.getFilePath()));
                    } catch (Exception e) {
                        log.error("解析风机坐标文件失败, fileId={}, filePath={}", file.getId(), file.getFilePath(), e);
                    }
                }
                break;
            case DEVICE_SCADA_WIND_SPEED_POWER_DATA:
                for (PostReviewFile file : files) {
                    try {
                        parseScadaDataFile(postReviewId, downloadFile(file.getFilePath()));
                    } catch (Exception e) {
                        log.error("解析Scada数据文件失败, fileId={}, filePath={}", file.getId(), file.getFilePath(), e);
                    }
                }
                break;
            default:
                break;
        }
    }

    /**
     * 保存资料文件列表
     */
    private void saveFiles(Long postReviewId, List<PostReviewSaveOrUpDateDTO.PostFile> postFileList) {
        if (CollUtil.isEmpty(postFileList)) {
            return;
        }
        List<PostReviewFile> fileList = postFileList.stream()
                .map(postFile -> buildFileEntity(postReviewId, postFile))
                .collect(Collectors.toList());
        postReviewFileService.saveBatch(fileList);
    }

    /**
     * 更新资料文件：saveOrUpdateFlag=1 的文件按类型先删除再新增，其余直接新增
     */
    private void updateFiles(Long postReviewId, List<PostReviewSaveOrUpDateDTO.PostFile> postFileList) {
        if (CollUtil.isEmpty(postFileList)) {
            return;
        }
        // 有更新标记的文件类型，先删除该类型下的旧数据
        List<Integer> updateFileTypes = postFileList.stream()
                .filter(postFile -> Objects.equals(postFile.getSaveOrUpdateFlag(), 1))
                .map(PostReviewSaveOrUpDateDTO.PostFile::getFileType)
                .distinct()
                .collect(Collectors.toList());
        updateFileTypes.forEach(fileType ->
                postReviewFileService.removeByPostReviewIdAndFileType(postReviewId, fileType));

        // 再统一保存本次提交的文件
        saveFiles(postReviewId, postFileList);
    }

    private PostReviewFile buildFileEntity(Long postReviewId, PostReviewSaveOrUpDateDTO.PostFile postFile) {
        if (postFile.getFileType() == null || PostReviewFileEnum.getByCode(postFile.getFileType()) == null) {
            throw new ServiceException(400, "非法的文件类型: " + postFile.getFileType());
        }
        return new PostReviewFile()
                .setPostReviewId(postReviewId)
                .setFileType(postFile.getFileType())
                .setFileName(postFile.getFileName())
                .setFilePath(postFile.getFilePath())
                .setFileSuffix(postFile.getFileSuffix());
    }

    /**
     * 在 ai_project_report 创建后评价关联关系数据
     */
    private void createReportRelation(Long aiProjectId, Long postReviewId) {
        AiProjectReport report = new AiProjectReport();
        report.setAiProjectId(aiProjectId);
        report.setPostReviewId(postReviewId);
        report.setReportType(ReportTypeEnum.POST_EVALUATION.getCode());
        report.setSourceType(ReportSourceTypeEnum.SYSTEM_GENERATE.getCode());
        aiProjectReportService.createReport(report);
    }

    /**
     * 把对象存储中的短路径换成临时地址并下载为字节数组
     */
    private byte[] downloadFile(String filePath) {
        if (StrUtil.isBlank(filePath)) {
            throw new ServiceException(400, "文件路径为空");
        }
        String tempUrl = fileManageApi.getObjectKeyTempUrl(filePath).getCheckedData();
        byte[] fileBytes = restTemplate.getForObject(tempUrl, byte[].class);
        if (fileBytes == null || fileBytes.length == 0) {
            throw new ServiceException(500, "文件下载为空: " + filePath);
        }
        return fileBytes;
    }

    /**
     * 解析风机坐标 Excel：前四列为风机编号、经度/X、纬度/Y、轮毂高度
     */
    private void parseDeviceFile(Long postReviewId, byte[] fileBytes) {
        List<Map<Integer, ?>> rows;
        try (InputStream in = new ByteArrayInputStream(fileBytes)) {
            rows = EasyExcel.read(in).headRowNumber(1).sheet(0).doReadSync();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (CollUtil.isEmpty(rows)) {
            return;
        }

        Map<Integer, PostReviewDevice> existingByNo = new HashMap<>();
        for (PostReviewDevice device : postReviewDeviceService.listByPostReviewId(postReviewId)) {
            Integer no = normalizeFanNo(device.getDeviceCode());
            if (no != null) {
                existingByNo.put(no, device);
            }
        }

        List<PostReviewDevice> devicesToSave = new ArrayList<>();
        for (Map<Integer, ?> row : rows) {
            String deviceCode = cell(row, 0);
            if (StrUtil.isBlank(deviceCode)) {
                continue;
            }
            Integer no = normalizeFanNo(deviceCode);
            if (no == null) {
                log.warn("跳过无法识别的风机编号: {}", deviceCode);
                continue;
            }
            PostReviewDevice device = existingByNo.get(no);
            if (device == null) {
                device = new PostReviewDevice().setPostReviewId(postReviewId);
            }
            device.setDeviceCode(deviceCode)
                    .setLongitude(cell(row, 1))
                    .setLatitude(cell(row, 2))
                    .setHubHeight(toBigDecimal(cell(row, 3)));
            devicesToSave.add(device);
        }
        if (!devicesToSave.isEmpty()) {
            postReviewDeviceService.saveOrUpdateBatch(devicesToSave);
        }
    }

    /**
     * 解析单个风机 Scada CSV；一个后评价可对应多个文件，逐个解析后批量入库
     */
    private void parseScadaDataFile(Long postReviewId, byte[] fileBytes) {
        Map<Integer, Long> deviceIdByNo = new HashMap<>();
        for (PostReviewDevice device : postReviewDeviceService.listByPostReviewId(postReviewId)) {
            Integer no = normalizeFanNo(device.getDeviceCode());
            if (no != null) {
                deviceIdByNo.put(no, device.getId());
            }
        }

        List<PostReviewDeviceScadaData> dataList = new ArrayList<>();
        try (InputStreamReader reader = new InputStreamReader(new ByteArrayInputStream(fileBytes), StandardCharsets.UTF_8)) {
            CsvData csvData = CsvUtil.getReader(reader).read();
            for (CsvRow row : csvData.getRows()) {
                String fanCode = cell(row, 0);
                String dataTime = cell(row, 2);
                if (StrUtil.isBlank(fanCode) || "风机".equals(fanCode) || StrUtil.isBlank(dataTime)) {
                    continue;
                }
                Long deviceId = deviceIdByNo.get(normalizeFanNo(fanCode));
                if (deviceId == null) {
                    log.warn("Scada数据找不到对应风机设备，跳过: {}", fanCode);
                    continue;
                }
                try {
                    dataList.add(new PostReviewDeviceScadaData()
                            .setPostReviewDeviceId(deviceId)
                            .setDeviceCode(fanCode)
                            .setDeviceType(cell(row, 1))
                            .setDataTime(DateUtil.parseLocalDateTime(dataTime))
                            .setAvgWindSpeed(new BigDecimal(cell(row, 3)))
                            .setAvgGridActivePower(new BigDecimal(cell(row, 4))));
                } catch (Exception e) {
                    log.warn("跳过非法Scada数据行: {}", row, e);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (dataList.isEmpty()) {
            return;
        }

        List<Long> deviceIds = dataList.stream()
                .map(PostReviewDeviceScadaData::getPostReviewDeviceId)
                .distinct()
                .collect(Collectors.toList());
        Map<String, Long> idByKey = new HashMap<>();
        for (PostReviewDeviceScadaData exist : postReviewDeviceScadaDataService.listByPostReviewDeviceIds(deviceIds)) {
            idByKey.put(dataKey(exist.getPostReviewDeviceId(), exist.getDataTime()), exist.getId());
        }
        for (PostReviewDeviceScadaData data : dataList) {
            Long id = idByKey.get(dataKey(data.getPostReviewDeviceId(), data.getDataTime()));
            if (id != null) {
                data.setId(id);
            }
        }
        postReviewDeviceScadaDataService.saveOrUpdateBatch(dataList);
    }

    /**
     * #1、002# 统一按数字比较，并将 002# 转成 2
     */
    private Integer normalizeFanNo(String fanCode) {
        if (StrUtil.isBlank(fanCode)) {
            return null;
        }
        try {
            return Integer.valueOf(fanCode.replaceAll("[#＃]", "").trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal toBigDecimal(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            log.warn("数值格式非法，按空值处理: {}", value);
            return null;
        }
    }

    private String dataKey(Long deviceId, LocalDateTime dataTime) {
        return deviceId + "|" + dataTime;
    }

    private String cell(Map<Integer, ?> row, int index) {
        if (row == null || row.get(index) == null) {
            return null;
        }
        return clean(String.valueOf(row.get(index)));
    }

    private String cell(CsvRow row, int index) {
        if (row == null || row.size() <= index) {
            return null;
        }
        return clean(row.get(index));
    }

    private String clean(String value) {
        return value == null ? null : value.replace("\uFEFF", "").trim();
    }
}
