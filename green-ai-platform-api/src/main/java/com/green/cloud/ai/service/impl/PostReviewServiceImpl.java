package com.green.cloud.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.csv.CsvData;
import cn.hutool.core.text.csv.CsvReadConfig;
import cn.hutool.core.text.csv.CsvRow;
import cn.hutool.core.text.csv.CsvUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.PostReviewPageReqVO;
import com.green.cloud.ai.controller.dto.PostReviewSaveOrUpDateDTO;
import com.green.cloud.ai.entity.*;
import com.green.cloud.ai.enums.PostReviewFileEnum;
import com.green.cloud.ai.enums.report.ReportSourceTypeEnum;
import com.green.cloud.ai.enums.report.ReportTypeEnum;
import com.green.cloud.ai.mapper.PostReviewMapper;
import com.green.cloud.ai.service.*;
import com.green.cloud.ai.service.postReport.PostReportProcessService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.util.json.JsonUtils;
import com.green.cloud.obs.FileManageApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.Executor;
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
    private PostReviewCompletionSettlementReportService postReviewCompletionSettlementReportService;

    @Resource
    private FileManageApi fileManageApi;

    @Resource
    private RestTemplate restTemplate;

    @Resource
    private PostReviewDeviceService postReviewDeviceService;

    @Resource
    private PostReviewDeviceScadaDataService postReviewDeviceScadaDataService;

    @Resource(name = "scadaSaveExecutor")
    private Executor scadaSaveExecutor;

    @Resource
    private PostReviewMonthlyPowerGenerationService postReviewMonthlyPowerGenerationService;

    @Resource
    private PostReviewInvestmentComparisonService postReviewInvestmentComparisonService;

    @Resource
    private PostReviewMainOperationDataService postReviewMainOperationDataService;

    @Resource
    private PostReviewTotalCostComparisonService postReviewTotalCostComparisonService;

    @Resource
    private PostReviewPowerPriceService postReviewPowerPriceService;

    @Resource
    private PostReviewPowerPriceFinancialService postReviewPowerPriceFinancialService;

    @Resource
    private PostReviewFinancialEvaluationBaseDataService postReviewFinancialEvaluationBaseDataService;

    @Resource
    private PostReviewLoanInfoService postReviewLoanInfoService;
    @Resource
    private PostReportProcessService postReportProcessService;

    @Override
    @Transactional
    public Long createPostReview(PostReviewSaveOrUpDateDTO postReviewSaveDTO) {
        if (postReviewSaveDTO.getAiProjectId() == null) {
            throw new ServiceException(400, "新增参数缺少ai项目ID");
        }

        // 1. 保存后评价主表
        PostReview entity = new PostReview();
        BeanUtils.copyProperties(postReviewSaveDTO, entity);
        entity.setStatus(0);
        save(entity);
        Long postReviewId = entity.getId();

        // 2. 保存资料文件：该后评价下已存在同类型文件时按更新处理（先删后加）
        saveOrUpdateFiles(postReviewId, postReviewSaveDTO.getPostFileList());

        // 3.在 ai_project_report 创建关联关系数据（后评价报告）
        createReportRelation(postReviewSaveDTO.getAiProjectId(), postReviewId, postReviewSaveDTO.getWhProjectId());

        // 4. 解析资料文件，写入各业务表。只保存文件记录时，竣工结算、发电量等表不会有数据
        if (CollUtil.isNotEmpty(postReviewSaveDTO.getPostFileList())) {
            parsePostReviewFiles(postReviewId);
        }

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
        entity.setStatus(0);
        updateById(entity);

        // 2. 文件有更新时（saveOrUpdateFlag=1），按文件类型先删除再新增
        updateFiles(postReviewUpdateDTO.getPostReviewId(), postReviewUpdateDTO.getPostFileList());

        // 3. 文件有变更时重新解析，刷新各业务表
        if (CollUtil.isNotEmpty(postReviewUpdateDTO.getPostFileList())) {
            parsePostReviewFiles(postReviewUpdateDTO.getPostReviewId());
        }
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
            case COMPLETION_SETTLEMENT_REPORT:
                for (PostReviewFile file : files) {
                    try {
                        parseCompletionSettlementReportFile(postReviewId, downloadFile(file.getFilePath()));
                    } catch (Exception e) {
                        log.error("解析竣工结算总表文件失败, fileId={}, filePath={}", file.getId(), file.getFilePath(), e);
                    }
                }
                break;
            case SITE_MONTHLY_POWER_GENERATION:
                for (PostReviewFile file : files) {
                    try {
                        parseMonthlyPowerFile(postReviewId, downloadFile(file.getFilePath()));
                    } catch (Exception e) {
                        log.error("解析场区月发电量文件失败, fileId={}, filePath={}", file.getId(), file.getFilePath(), e);
                    }
                }
                break;
            case PROJECT_INVESTMENT_COMPARISON:
                for (PostReviewFile file : files) {
                    try {
                        parseInvestmentComparisonFile(postReviewId, downloadFile(file.getFilePath()));
                    } catch (Exception e) {
                        log.error("解析项目资金投入对比文件失败, fileId={}, filePath={}", file.getId(), file.getFilePath(), e);
                    }
                }
                break;
            case MAIN_OPERATION_DATA:
                for (PostReviewFile file : files) {
                    try {
                        parseMainOperationDataFile(postReviewId, downloadFile(file.getFilePath()));
                    } catch (Exception e) {
                        log.error("解析主要经营数据文件失败, fileId={}, filePath={}", file.getId(), file.getFilePath(), e);
                    }
                }
                break;
            case PROJECT_TOTAL_COST_COMPARISON:
                for (PostReviewFile file : files) {
                    try {
                        parseTotalCostComparisonFile(postReviewId, downloadFile(file.getFilePath()));
                    } catch (Exception e) {
                        log.error("解析总成本费用对比文件失败, fileId={}, filePath={}", file.getId(), file.getFilePath(), e);
                    }
                }
                break;
            case PROJECT_POWER_PRICE_FROM_MARKET:
                for (PostReviewFile file : files) {
                    try {
                        parsePowerPriceFile(postReviewId, downloadFile(file.getFilePath()));
                    } catch (Exception e) {
                        log.error("解析电量电价文件失败, fileId={}, filePath={}", file.getId(), file.getFilePath(), e);
                    }
                }
                break;
            case PROJECT_POWER_PRICE_FROM_FINANCE_REPORT:
                for (PostReviewFile file : files) {
                    try {
                        parsePowerPriceFinancialFile(postReviewId, downloadFile(file.getFilePath()));
                    } catch (Exception e) {
                        log.error("解析电量电价（财务报表）文件失败, fileId={}, filePath={}", file.getId(), file.getFilePath(), e);
                    }
                }
                break;
            case FINANCIAL_EVALUATION_BASE_DATA:
                for (PostReviewFile file : files) {
                    try {
                        parseFinancialEvaluationBaseDataFile(postReviewId, downloadFile(file.getFilePath()));
                    } catch (Exception e) {
                        log.error("解析财务评价基础数据文件失败, fileId={}, filePath={}", file.getId(), file.getFilePath(), e);
                    }
                }
                break;
            case LOAN_INFO:
                for (PostReviewFile file : files) {
                    try {
                        parseLoanInfoFile(postReviewId, downloadFile(file.getFilePath()));
                    } catch (Exception e) {
                        log.error("解析贷款合同明细文件失败, fileId={}, filePath={}", file.getId(), file.getFilePath(), e);
                    }
                }
                break;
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

    @Override
    public List<Object> listFileDataByType(Long postReviewId, Integer fileType) {
        if (postReviewId == null) {
            throw new ServiceException(400, "后评价ID不能为空");
        }
        PostReviewFileEnum type = PostReviewFileEnum.getByCode(fileType);
        if (type == null) {
            throw new ServiceException(400, "非法的文件类型: " + fileType);
        }
        switch (type) {
            case COMPLETION_SETTLEMENT_REPORT:
                return new ArrayList<>(postReviewCompletionSettlementReportService.listByPostReviewId(postReviewId));
            case SITE_MONTHLY_POWER_GENERATION:
                return new ArrayList<>(postReviewMonthlyPowerGenerationService.listByPostReviewId(postReviewId));
            case SCADA_DEVICE_COORDINATE_MAPPING:
                return new ArrayList<>(postReviewDeviceService.listByPostReviewId(postReviewId));
            case DEVICE_SCADA_WIND_SPEED_POWER_DATA:
                return new ArrayList<>(postReviewDeviceScadaDataService.listByPostReviewId(postReviewId));
            case PROJECT_INVESTMENT_COMPARISON:
                return new ArrayList<>(postReviewInvestmentComparisonService.listByPostReviewId(postReviewId));
            case MAIN_OPERATION_DATA:
                return new ArrayList<>(postReviewMainOperationDataService.listByPostReviewId(postReviewId));
            case PROJECT_TOTAL_COST_COMPARISON:
                return new ArrayList<>(postReviewTotalCostComparisonService.listByPostReviewId(postReviewId));
            case PROJECT_POWER_PRICE_FROM_MARKET:
                return new ArrayList<>(postReviewPowerPriceService.listByPostReviewId(postReviewId));
            case PROJECT_POWER_PRICE_FROM_FINANCE_REPORT:
                return new ArrayList<>(postReviewPowerPriceFinancialService.listByPostReviewId(postReviewId));
            case FINANCIAL_EVALUATION_BASE_DATA:
                return new ArrayList<>(postReviewFinancialEvaluationBaseDataService.listByPostReviewId(postReviewId));
            case LOAN_INFO:
                return new ArrayList<>(postReviewLoanInfoService.listByPostReviewId(postReviewId));
            default:
                return Collections.emptyList();
        }
    }

    @Override
    public void startCalPostReview(Long id) {
        PostReview entity = getById(id);
        if (entity == null) {
            throw new ServiceException(400, "后评价不存在: " + id);
        }
        if (entity.getStatus() != 0) {
            throw new ServiceException(400, "后评价当前状态不是未计算: " + id);
        }
        entity.setStatus(1);
        updateById(entity);
        postReportProcessService.executeAllAsync(id);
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
     * 保存资料文件：先检查该后评价下是否已存在同类型的文件数据，
     * 存在则按更新处理（先删除旧数据再新增），不存在则直接新增
     */
    private void saveOrUpdateFiles(Long postReviewId, List<PostReviewSaveOrUpDateDTO.PostFile> postFileList) {
        if (CollUtil.isEmpty(postFileList)) {
            return;
        }
        // 本次提交涉及的文件类型
        List<Integer> submitFileTypes = postFileList.stream()
                .map(PostReviewSaveOrUpDateDTO.PostFile::getFileType)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        // 库中已存在的同类型文件 => 更新：先删后加
        List<Integer> updateFileTypes = postReviewFileService.listByPostReviewId(postReviewId).stream()
                .map(PostReviewFile::getFileType)
                .filter(submitFileTypes::contains)
                .distinct()
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(updateFileTypes)) {
            log.info("后评价[{}]已存在文件类型{}，按更新处理：先删除后新增", postReviewId, updateFileTypes);
            updateFileTypes.forEach(fileType ->
                    postReviewFileService.removeByPostReviewIdAndFileType(postReviewId, fileType));
        } else {
            log.info("后评价[{}]下不存在对应文件数据，直接新增", postReviewId);
        }

        saveFiles(postReviewId, postFileList);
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
    private void createReportRelation(Long aiProjectId, Long postReviewId, Long wuhuanReportId) {
        AiProjectReport report = new AiProjectReport();
        report.setAiProjectId(aiProjectId);
        report.setPostReviewId(postReviewId);
        report.setParamSourceReportId(wuhuanReportId);
        report.setReportType(ReportTypeEnum.POST_EVALUATION.getCode());
        report.setSourceType(ReportSourceTypeEnum.SYSTEM_GENERATE.getCode());
        aiProjectReportService.createReport(report);
    }

    /**
     * 把对象存储中的短路径换成临时地址并下载为字节数组。
     * 预签名 URL 已编码，必须按 URI 原样请求。getForObject(String) 会再编码一次，
     * X-Amz-Credential 里的 %2F 变成 %252F，RustFS 会返回 missing presigned url v4 fields。
     */
    private byte[] downloadFile(String filePath) {
        if (StrUtil.isBlank(filePath)) {
            throw new ServiceException(400, "文件路径为空");
        }
        String tempUrl = fileManageApi.getObjectKeyTempUrl(filePath).getCheckedData();
        if (StrUtil.isBlank(tempUrl)) {
            throw new ServiceException(500, "文件临时地址为空: " + filePath);
        }
        byte[] fileBytes = restTemplate.getForObject(URI.create(tempUrl), byte[].class);
        if (fileBytes == null || fileBytes.length == 0) {
            throw new ServiceException(500, "文件下载为空: " + filePath);
        }
        return fileBytes;
    }

    /**
     * 解析竣工结算总表：只取附表3的 A-L 列，只入库中文序号大类及工程动态投资下的两个单位千瓦小类
     */
    private void parseCompletionSettlementReportFile(Long postReviewId, byte[] fileBytes) {
        List<Map<Integer, ?>> rows = readSheetWithHeader(fileBytes, "附表3 总结算表", "附表 3 总结算表");
        if (CollUtil.isEmpty(rows)) {
            return;
        }

        Map<String, PostReviewCompletionSettlementReport> existingByKey = new HashMap<>();
        for (PostReviewCompletionSettlementReport exist : postReviewCompletionSettlementReportService.listByPostReviewId(postReviewId)) {
            existingByKey.put(financialKey(postReviewId, exist.getItemNo(), exist.getItemName()), exist);
        }

        List<PostReviewCompletionSettlementReport> dataList = new ArrayList<>();
        boolean inDynamicInvestmentSection = false;
        for (Map<Integer, ?> row : rows) {
            String itemNo = cell(row, 0);
            String itemName = cell(row, 1);
            if (StrUtil.isBlank(itemName)) {
                continue;
            }
            boolean majorCategory = isChineseMajorNo(itemNo);
            if (majorCategory) {
                inDynamicInvestmentSection = "工程动态投资".equals(itemName);
            } else if (!inDynamicInvestmentSection || !isDynamicInvestmentSubItem(itemName)) {
                continue;
            }

            PostReviewCompletionSettlementReport data = existingByKey.get(financialKey(postReviewId, itemNo, itemName));
            if (data == null) {
                data = new PostReviewCompletionSettlementReport()
                        .setPostReviewId(postReviewId)
                        .setItemNo(itemNo)
                        .setItemName(itemName);
            }
            data.setApprovedEquipmentCost(toBigDecimal(cell(row, 2)))
                    .setApprovedInstallationCost(toBigDecimal(cell(row, 3)))
                    .setApprovedConstructionCost(toBigDecimal(cell(row, 4)))
                    .setApprovedOtherCost(toBigDecimal(cell(row, 5)))
                    .setApprovedTotal(toBigDecimal(cell(row, 6)))
                    .setSettlementEquipmentCost(toBigDecimal(cell(row, 7)))
                    .setSettlementInstallationCost(toBigDecimal(cell(row, 8)))
                    .setSettlementConstructionCost(toBigDecimal(cell(row, 9)))
                    .setSettlementOtherCost(toBigDecimal(cell(row, 10)))
                    .setSettlementTotal(toBigDecimal(cell(row, 11)));
            dataList.add(data);
        }
        if (!dataList.isEmpty()) {
            postReviewCompletionSettlementReportService.saveOrUpdateBatch(dataList);
        }
    }

    /**
     * 读取指定 sheet 并保留表头行，兼容模板里 sheet 名是否带空格
     */
    private List<Map<Integer, ?>> readSheetWithHeader(byte[] fileBytes, String... sheetNames) {
        Exception lastError = null;
        for (String sheetName : sheetNames) {
            try (InputStream in = new ByteArrayInputStream(fileBytes)) {
                return EasyExcel.read(in).headRowNumber(0).sheet(sheetName).doReadSync();
            } catch (Exception e) {
                lastError = e;
            }
        }
        throw new RuntimeException(lastError);
    }

    private boolean isChineseMajorNo(String itemNo) {
        return StrUtil.isNotBlank(itemNo) && itemNo.matches("[一二三四五六七八九十]+");
    }

    private boolean isDynamicInvestmentSubItem(String itemName) {
        return itemName.contains("单位千瓦静态投资") || itemName.contains("单位千瓦动态投资");
    }

    /**
     * 解析贷款合同明细：序号、签订时间、借款机构、借款金额、借款年限、合同利率
     */
    private void parseLoanInfoFile(Long postReviewId, byte[] fileBytes) {
        List<Map<Integer, ?>> rows = readExcelWithHeader(fileBytes);
        if (rows.size() < 2) {
            return;
        }

        Map<String, PostReviewLoanInfo> existingByKey = new HashMap<>();
        for (PostReviewLoanInfo exist : postReviewLoanInfoService.listByPostReviewId(postReviewId)) {
            existingByKey.put(financialKey(postReviewId, exist.getItemNo(), exist.getLoanInstitution()), exist);
        }

        List<PostReviewLoanInfo> dataList = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            Map<Integer, ?> row = rows.get(i);
            String itemNo = cell(row, 0);
            String loanInstitution = cell(row, 2);
            if (StrUtil.isBlank(itemNo) || StrUtil.isBlank(loanInstitution)) {
                continue;
            }
            PostReviewLoanInfo data = existingByKey.get(financialKey(postReviewId, itemNo, loanInstitution));
            if (data == null) {
                data = new PostReviewLoanInfo()
                        .setPostReviewId(postReviewId)
                        .setItemNo(itemNo)
                        .setLoanInstitution(loanInstitution);
            }
            data.setSignDate(toSignDate(rawCell(row, 1)))
                    .setLoanAmount(toBigDecimal(cell(row, 3)))
                    .setLoanTerm(toBigDecimal(cell(row, 4)))
                    .setContractRate(toRate(cell(row, 5)));
            dataList.add(data);
        }
        if (!dataList.isEmpty()) {
            postReviewLoanInfoService.saveOrUpdateBatch(dataList);
        }
    }

    /**
     * 解析财务评价基础数据：A-D固定，E列起为动态年份/预测值列，说明列按表头定位
     */
    private void parseFinancialEvaluationBaseDataFile(Long postReviewId, byte[] fileBytes) {
        List<Map<Integer, ?>> rows = readExcelWithHeader(fileBytes);
        if (rows.size() < 2) {
            return;
        }
        Map<Integer, ?> headerRow = rows.get(0);
        int remarkIndex = findHeaderIndex(headerRow, "说明");

        Map<String, PostReviewFinancialEvaluationBaseData> existingByKey = new HashMap<>();
        for (PostReviewFinancialEvaluationBaseData exist : postReviewFinancialEvaluationBaseDataService.listByPostReviewId(postReviewId)) {
            existingByKey.put(financialKey(postReviewId, exist.getItemNo(), exist.getItemName()), exist);
        }

        List<PostReviewFinancialEvaluationBaseData> dataList = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            Map<Integer, ?> row = rows.get(i);
            String itemNo = cell(row, 0);
            String itemName = cell(row, 1);
            if (StrUtil.isBlank(itemNo) || StrUtil.isBlank(itemName)) {
                continue;
            }
            PostReviewFinancialEvaluationBaseData data = existingByKey.get(financialKey(postReviewId, itemNo, itemName));
            if (data == null) {
                data = new PostReviewFinancialEvaluationBaseData()
                        .setPostReviewId(postReviewId)
                        .setItemNo(itemNo)
                        .setItemName(itemName);
            }
            data.setUnit(cell(row, 2))
                    .setDecisionValue(toBigDecimal(cell(row, 3)))
                    .setRemark(remarkIndex >= 0 ? cell(row, remarkIndex) : null)
                    .setYearDataJson(buildFinancialBaseYearJson(headerRow, row, remarkIndex));
            dataList.add(data);
        }
        if (!dataList.isEmpty()) {
            postReviewFinancialEvaluationBaseDataService.saveOrUpdateBatch(dataList);
        }
    }

    /**
     * 动态年份/预测值JSON：表头重复时按出现顺序分别保存，空值和 "/" 不入库
     */
    private String buildFinancialBaseYearJson(Map<Integer, ?> headerRow, Map<Integer, ?> dataRow, int remarkIndex) {
        List<Map<String, Object>> yearDataList = new ArrayList<>();
        int columnCount = Math.max(headerRow == null ? 0 : headerRow.size(), dataRow == null ? 0 : dataRow.size());
        int endIndex = remarkIndex > 0 ? remarkIndex : columnCount;
        for (int index = 4; index < endIndex; index++) {
            String year = cell(headerRow, index);
            if (StrUtil.isBlank(year) || year.contains("说明")) {
                continue;
            }
            String value = cell(dataRow, index);
            if (StrUtil.isBlank(value) || "/".equals(value) || "／".equals(value)) {
                continue;
            }
            Map<String, Object> yearData = new LinkedHashMap<>();
            yearData.put("year", year);
            yearData.put("value", numberOrRaw(value));
            yearDataList.add(yearData);
        }
        return JsonUtils.toJsonString(yearDataList);
    }

    /**
     * 解析电量电价：A/B固定，C列起每3列为一个年份（电量/电价/电费），备注列按表头定位
     */
    private void parsePowerPriceFile(Long postReviewId, byte[] fileBytes) {
        List<Map<Integer, ?>> rows = readExcelWithHeader(fileBytes);
        if (rows.size() < 3) {
            return;
        }
        Map<Integer, ?> periodHeader = rows.get(0);
        Map<Integer, ?> metricHeader = rows.get(1);
        int remarkIndex = findHeaderIndex(periodHeader, "备注");

        Map<String, PostReviewPowerPrice> existingByKey = new HashMap<>();
        for (PostReviewPowerPrice exist : postReviewPowerPriceService.listByPostReviewId(postReviewId)) {
            existingByKey.put(financialKey(postReviewId, exist.getItemNo(), exist.getItemName()), exist);
        }

        List<PostReviewPowerPrice> dataList = new ArrayList<>();
        for (int i = 2; i < rows.size(); i++) {
            Map<Integer, ?> row = rows.get(i);
            String itemNo = cell(row, 0);
            String itemName = cell(row, 1);
            if (StrUtil.isBlank(itemNo) || StrUtil.isBlank(itemName)) {
                continue;
            }
            PostReviewPowerPrice data = existingByKey.get(financialKey(postReviewId, itemNo, itemName));
            if (data == null) {
                data = new PostReviewPowerPrice()
                        .setPostReviewId(postReviewId)
                        .setItemNo(itemNo)
                        .setItemName(itemName);
            }
            data.setRemark(remarkIndex >= 0 ? cell(row, remarkIndex) : null)
                    .setPeriodDataJson(buildPowerPriceJson(periodHeader, metricHeader, row, remarkIndex));
            dataList.add(data);
        }
        if (!dataList.isEmpty()) {
            postReviewPowerPriceService.saveOrUpdateBatch(dataList);
        }
    }

    /**
     * 年份分组JSON：每个年份含电量/电价/电费，空值和 "/" 不入库
     */
    private String buildPowerPriceJson(Map<Integer, ?> periodHeader, Map<Integer, ?> metricHeader,
                                       Map<Integer, ?> dataRow, int remarkIndex) {
        List<Map<String, Object>> periodList = new ArrayList<>();
        int columnCount = Math.max(periodHeader == null ? 0 : periodHeader.size(),
                dataRow == null ? 0 : dataRow.size());
        int endIndex = remarkIndex > 0 ? remarkIndex : columnCount;
        String[] metricKeys = {"electricityQuantity", "electricityPrice", "electricityFee"};
        for (int col = 2; col + 2 < endIndex; col += 3) {
            String period = cell(periodHeader, col);
            if (StrUtil.isBlank(period) || period.contains("说明")) {
                continue;
            }
            Map<String, Object> periodData = new LinkedHashMap<>();
            periodData.put("period", period);
            boolean hasValue = false;
            for (int offset = 0; offset < 3; offset++) {
                String metric = cell(metricHeader, col + offset);
                String key = StrUtil.isBlank(metric) ? metricKeys[offset] : metric;
                String value = cell(dataRow, col + offset);
                if (StrUtil.isBlank(value) || "/".equals(value) || "／".equals(value)) {
                    continue;
                }
                periodData.put(key, numberOrRaw(value));
                hasValue = true;
            }
            if (hasValue) {
                periodList.add(periodData);
            }
        }
        return JsonUtils.toJsonString(periodList);
    }

    /**
     * 解析主要经营数据：A-D固定，E列起为动态年份列，年份数据存JSON
     */
    private void parseMainOperationDataFile(Long postReviewId, byte[] fileBytes) {
        List<Map<Integer, ?>> rows = readExcelWithHeader(fileBytes);
        if (rows.size() < 2) {
            return;
        }
        Map<Integer, ?> headerRow = rows.get(0);
        Map<String, PostReviewMainOperationData> existingByKey = new HashMap<>();
        for (PostReviewMainOperationData exist : postReviewMainOperationDataService.listByPostReviewId(postReviewId)) {
            existingByKey.put(financialKey(postReviewId, exist.getItemNo(), exist.getItemName()), exist);
        }

        List<PostReviewMainOperationData> dataList = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            Map<Integer, ?> row = rows.get(i);
            String itemNo = cell(row, 0);
            String itemName = cell(row, 1);
            if (StrUtil.isBlank(itemNo) || StrUtil.isBlank(itemName)) {
                continue;
            }
            PostReviewMainOperationData data = existingByKey.get(financialKey(postReviewId, itemNo, itemName));
            if (data == null) {
                data = new PostReviewMainOperationData()
                        .setPostReviewId(postReviewId)
                        .setItemNo(itemNo)
                        .setItemName(itemName);
            }
            data.setUnit(cell(row, 2))
                    .setDecisionValue(toBigDecimal(cell(row, 3)))
                    .setYearDataJson(buildYearDataJson(headerRow, row));
            dataList.add(data);
        }
        if (!dataList.isEmpty()) {
            postReviewMainOperationDataService.saveOrUpdateBatch(dataList);
        }
    }

    /**
     * 解析总成本费用对比：A-D固定，E列起为动态年份列，年份数据存JSON
     */
    private void parseTotalCostComparisonFile(Long postReviewId, byte[] fileBytes) {
        List<Map<Integer, ?>> rows = readExcelWithHeader(fileBytes);
        if (rows.size() < 2) {
            return;
        }
        Map<Integer, ?> headerRow = rows.get(0);
        Map<String, PostReviewTotalCostComparison> existingByKey = new HashMap<>();
        for (PostReviewTotalCostComparison exist : postReviewTotalCostComparisonService.listByPostReviewId(postReviewId)) {
            existingByKey.put(financialKey(postReviewId, exist.getItemNo(), exist.getItemName()), exist);
        }

        List<PostReviewTotalCostComparison> dataList = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            Map<Integer, ?> row = rows.get(i);
            String itemNo = cell(row, 0);
            String itemName = cell(row, 1);
            if (StrUtil.isBlank(itemNo) || StrUtil.isBlank(itemName)) {
                continue;
            }
            PostReviewTotalCostComparison data = existingByKey.get(financialKey(postReviewId, itemNo, itemName));
            if (data == null) {
                data = new PostReviewTotalCostComparison()
                        .setPostReviewId(postReviewId)
                        .setItemNo(itemNo)
                        .setItemName(itemName);
            }
            data.setUnit(cell(row, 2))
                    .setDecisionValue(toBigDecimal(cell(row, 3)))
                    .setYearDataJson(buildYearDataJson(headerRow, row));
            dataList.add(data);
        }
        if (!dataList.isEmpty()) {
            postReviewTotalCostComparisonService.saveOrUpdateBatch(dataList);
        }
    }

    /**
     * 读取Excel并保留表头行，用于解析动态年份列
     */
    private List<Map<Integer, ?>> readExcelWithHeader(byte[] fileBytes) {
        try (InputStream in = new ByteArrayInputStream(fileBytes)) {
            return EasyExcel.read(in).headRowNumber(0).sheet(0).doReadSync();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * E列起按表头年份组装数据；有值的列才入库，说明列直接跳过
     */
    private String buildYearDataJson(Map<Integer, ?> headerRow, Map<Integer, ?> dataRow) {
        return buildYearDataJson(headerRow, dataRow, 4);
    }

    /**
     * 按表头年份组装数据，起始列由模板决定；有值的列才入库，说明列直接跳过
     */
    private String buildYearDataJson(Map<Integer, ?> headerRow, Map<Integer, ?> dataRow, int startIndex) {
        List<Map<String, Object>> yearDataList = new ArrayList<>();
        int columnCount = Math.max(headerRow == null ? 0 : headerRow.size(), dataRow == null ? 0 : dataRow.size());
        for (int index = startIndex; index < columnCount; index++) {
            String year = cell(headerRow, index);
            if (StrUtil.isBlank(year) || year.contains("说明")) {
                continue;
            }
            String value = cell(dataRow, index);
            if (StrUtil.isBlank(value)) {
                continue;
            }
            Map<String, Object> yearData = new LinkedHashMap<>();
            yearData.put("year", year);
            BigDecimal number = toBigDecimal(value);
            yearData.put("value", number == null ? value : number);
            yearDataList.add(yearData);
        }
        return JsonUtils.toJsonString(yearDataList);
    }

    /**
     * 解析项目电量电价（财务报表）：A序号/B项目名称固定，C列起为年份列，年份数据存JSON；
     * 模板中部分明细行序号为空，仅按项目名称判空
     */
    private void parsePowerPriceFinancialFile(Long postReviewId, byte[] fileBytes) {
        List<Map<Integer, ?>> rows = readExcelWithHeader(fileBytes);
        if (rows.size() < 2) {
            return;
        }
        Map<Integer, ?> headerRow = rows.get(0);

        Map<String, PostReviewPowerPriceFinancial> existingByKey = new HashMap<>();
        for (PostReviewPowerPriceFinancial exist : postReviewPowerPriceFinancialService.listByPostReviewId(postReviewId)) {
            existingByKey.put(financialKey(postReviewId, exist.getItemNo(), exist.getItemName()), exist);
        }

        List<PostReviewPowerPriceFinancial> dataList = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            Map<Integer, ?> row = rows.get(i);
            String itemNo = cell(row, 0);
            String itemName = cell(row, 1);
            if (StrUtil.isBlank(itemName)) {
                continue;
            }
            PostReviewPowerPriceFinancial data = existingByKey.get(financialKey(postReviewId, itemNo, itemName));
            if (data == null) {
                data = new PostReviewPowerPriceFinancial()
                        .setPostReviewId(postReviewId)
                        .setItemNo(itemNo)
                        .setItemName(itemName);
            }
            data.setYearDataJson(buildYearDataJson(headerRow, row, 2));
            dataList.add(data);
        }
        if (!dataList.isEmpty()) {
            postReviewPowerPriceFinancialService.saveOrUpdateBatch(dataList);
        }
    }

    /**
     * 解析项目资金投入对比 Excel：两行表头，序号+投资来源定位行
     */
    private void parseInvestmentComparisonFile(Long postReviewId, byte[] fileBytes) {
        List<Map<Integer, ?>> rows;
        try (InputStream in = new ByteArrayInputStream(fileBytes)) {
            rows = EasyExcel.read(in).headRowNumber(2).sheet(0).doReadSync();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (CollUtil.isEmpty(rows)) {
            return;
        }

        Map<String, PostReviewInvestmentComparison> existingByKey = new HashMap<>();
        for (PostReviewInvestmentComparison exist : postReviewInvestmentComparisonService.listByPostReviewId(postReviewId)) {
            existingByKey.put(investmentKey(postReviewId, exist.getItemNo(), exist.getInvestmentSource()), exist);
        }

        List<PostReviewInvestmentComparison> dataList = new ArrayList<>();
        for (Map<Integer, ?> row : rows) {
            String itemNo = cell(row, 0);
            String investmentSource = cell(row, 1);
            if (StrUtil.isBlank(itemNo) || StrUtil.isBlank(investmentSource)) {
                continue;
            }
            PostReviewInvestmentComparison data = existingByKey.get(investmentKey(postReviewId, itemNo, investmentSource));
            if (data == null) {
                data = new PostReviewInvestmentComparison()
                        .setPostReviewId(postReviewId)
                        .setItemNo(itemNo)
                        .setInvestmentSource(investmentSource);
            }
            data.setPlannedFirstYear(toBigDecimal(cell(row, 2)))
                    .setPlannedSecondYear(toBigDecimal(cell(row, 3)))
                    .setPlannedSubtotal(toBigDecimal(cell(row, 4)))
                    .setActualFirstYear(toBigDecimal(cell(row, 5)))
                    .setActualSecondYear(toBigDecimal(cell(row, 6)))
                    .setActualSubtotal(toBigDecimal(cell(row, 7)))
                    .setDifferenceReason(cell(row, 8));
            dataList.add(data);
        }
        if (!dataList.isEmpty()) {
            postReviewInvestmentComparisonService.saveOrUpdateBatch(dataList);
        }
    }

    /**
     * 解析场区月发电量 Excel：第2列是范围，第3列是统计月份，第4列起是电量指标
     */
    private void parseMonthlyPowerFile(Long postReviewId, byte[] fileBytes) {
        List<Map<Integer, ?>> rows;
        try (InputStream in = new ByteArrayInputStream(fileBytes)) {
            rows = EasyExcel.read(in).headRowNumber(1).sheet(0).doReadSync();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (CollUtil.isEmpty(rows)) {
            return;
        }

        Map<String, PostReviewMonthlyPowerGeneration> existingByKey = new HashMap<>();
        for (PostReviewMonthlyPowerGeneration exist : postReviewMonthlyPowerGenerationService.listByPostReviewId(postReviewId)) {
            existingByKey.put(monthlyPowerKey(postReviewId, exist.getStationName(), exist.getDataScope(), exist.getStatMonth()), exist);
        }

        List<PostReviewMonthlyPowerGeneration> dataList = new ArrayList<>();
        for (Map<Integer, ?> row : rows) {
            String stationName = cell(row, 0);
            String dataScope = cell(row, 1);
            LocalDate statMonth = toStatMonth(rawCell(row, 2));
            if (StrUtil.isBlank(stationName) || StrUtil.isBlank(dataScope) || statMonth == null) {
                if (StrUtil.isNotBlank(stationName) || StrUtil.isNotBlank(dataScope) || rawCell(row, 2) != null) {
                    log.warn("跳过非法场区月发电量行: {}", row);
                }
                continue;
            }
            PostReviewMonthlyPowerGeneration data = existingByKey.get(monthlyPowerKey(postReviewId, stationName, dataScope, statMonth));
            if (data == null) {
                data = new PostReviewMonthlyPowerGeneration()
                        .setPostReviewId(postReviewId)
                        .setStationName(stationName)
                        .setDataScope(dataScope)
                        .setStatMonth(statMonth);
            }
            data.setGenerationPower(toBigDecimal(cell(row, 3)))
                    .setOnlinePower(toBigDecimal(cell(row, 4)))
                    .setPurchasedPower(toBigDecimal(cell(row, 5)))
                    .setStationUsePower(toBigDecimal(cell(row, 6)))
                    .setLimitLoadPower(toBigDecimal(cell(row, 7)))
                    .setComprehensivePlantUsePower(toBigDecimal(cell(row, 8)))
                    .setPlantUseRate(toBigDecimal(cell(row, 9)))
                    .setAvailabilityRate(toBigDecimal(cell(row, 10)))
                    .setLossPower(toBigDecimal(cell(row, 11)))
                    .setPlannedStopLossPower(toBigDecimal(cell(row, 12)))
                    .setFaultLossPower(toBigDecimal(cell(row, 13)))
                    .setTransmissionBlockLossPower(toBigDecimal(cell(row, 14)))
                    .setPeakShavingLossPower(toBigDecimal(cell(row, 15)))
                    .setIcingLossPower(toBigDecimal(cell(row, 16)))
                    .setCompanionStopLossPower(toBigDecimal(cell(row, 17)));
            dataList.add(data);
        }
        if (!dataList.isEmpty()) {
            postReviewMonthlyPowerGenerationService.saveOrUpdateBatch(dataList);
        }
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
        Set<String> missingFanCodes = new HashSet<>();
        int invalidRowCount = 0;
        try (InputStreamReader reader = new InputStreamReader(new ByteArrayInputStream(fileBytes), StandardCharsets.UTF_8)) {
            // 风机编号以 # 开头，不能用 Hutool 默认的 # 注释符，否则数据行会被整行丢弃
            CsvReadConfig csvReadConfig = CsvReadConfig.defaultConfig().disableComment();
            CsvData csvData = CsvUtil.getReader(reader, csvReadConfig).read();
            for (CsvRow row : csvData.getRows()) {
                String fanCode = cell(row, 0);
                String dataTime = cell(row, 2);
                if (StrUtil.isBlank(fanCode) || "风机".equals(fanCode) || StrUtil.isBlank(dataTime)) {
                    continue;
                }
                Long deviceId = deviceIdByNo.get(normalizeFanNo(fanCode));
                if (deviceId == null) {
                    missingFanCodes.add(fanCode);
                    continue;
                }
                try {
                    dataList.add(new PostReviewDeviceScadaData()
                            .setPostReviewDeviceId(deviceId)
                            .setDeviceCode(fanCode)
                            .setDeviceType(cell(row, 1))
                            .setDataTime(parseScadaDateTime(dataTime))
                            .setAvgWindSpeed(new BigDecimal(cell(row, 3)))
                            .setAvgGridActivePower(new BigDecimal(cell(row, 4))));
                } catch (Exception e) {
                    invalidRowCount++;
                    if (invalidRowCount <= 5) {
                        log.warn("跳过非法Scada数据行: {}", row, e);
                    }
                }
            }
        } catch (IOException e) {
            log.info("parseScadaDataFile error: {}", e.getMessage());
            throw new RuntimeException(e);
        }
        if (CollUtil.isNotEmpty(missingFanCodes)) {
            log.warn("Scada数据找不到对应风机设备，跳过风机编号: {}", missingFanCodes);
        }
        if (dataList.isEmpty()) {
            log.warn("Scada数据解析结果为空, postReviewId={}, 已匹配风机={}", postReviewId, deviceIdByNo.keySet());
            return;
        }
        submitScadaSave(postReviewId, dataList, invalidRowCount);
    }

    /**
     * 事务提交后再入库，避免五万行写入拖住创建接口
     */
    private void submitScadaSave(Long postReviewId, List<PostReviewDeviceScadaData> dataList, int invalidRowCount) {
        List<PostReviewDeviceScadaData> snapshot = new ArrayList<>(dataList);
        Runnable task = () -> {
            try {
                postReviewDeviceScadaDataService.saveParsedData(postReviewId, snapshot, invalidRowCount);
            } catch (Exception e) {
                log.error("Scada数据异步入库失败, postReviewId={}, 条数={}", postReviewId, snapshot.size(), e);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    scadaSaveExecutor.execute(task);
                }
            });
        } else {
            scadaSaveExecutor.execute(task);
        }
        log.info("Scada数据已提交异步入库, postReviewId={}, 条数={}, 非法行={}", postReviewId, snapshot.size(), invalidRowCount);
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

    /**
     * EasyExcel 对日期可能返回中文日期文本、日期对象或 Excel 序列号
     */
    private LocalDate toSignDate(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Date) {
            return ((Date) value).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).toLocalDate();
        }
        if (value instanceof LocalDate) {
            return (LocalDate) value;
        }
        if (value instanceof Number) {
            return LocalDate.of(1899, 12, 30).plusDays(((Number) value).longValue());
        }
        String text = clean(String.valueOf(value)).replace("年", "-").replace("月", "-").replace("日", "");
        for (String pattern : new String[]{"yyyy-M-d", "yyyy/M/d", "yyyy-M", "yyyy/M"}) {
            try {
                return LocalDate.parse(text, DateTimeFormatter.ofPattern(pattern));
            } catch (Exception ignored) {
                // 尝试下一种格式
            }
        }
        log.warn("签订时间格式非法，按空值处理: {}", value);
        return null;
    }

    /**
     * CSV 时间为 2023/12/1 00:00 或 2025/1/1 0:00。H 同时兼容一位和两位小时，HH 解析不了 0:00
     */
    private LocalDateTime parseScadaDateTime(String text) {
        for (String pattern : new String[]{"yyyy/M/d H:mm:ss", "yyyy/M/d H:mm", "yyyy-M-d H:mm:ss", "yyyy-M-d H:mm"}) {
            try {
                return LocalDateTime.parse(text, DateTimeFormatter.ofPattern(pattern));
            } catch (Exception ignored) {
                // 尝试下一种格式
            }
        }
        throw new IllegalArgumentException("时间格式非法: " + text);
    }

    /**
     * 合同利率存小数形式：1.80% -> 0.018
     */
    private BigDecimal toRate(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        String text = clean(value).replace("\u00a0", "").replace("%", "").trim();
        BigDecimal number = toBigDecimal(text);
        if (number == null) {
            return null;
        }
        return text.contains("%") ? number.movePointLeft(2) : number;
    }

    private String monthlyPowerKey(Long postReviewId, String stationName, String dataScope, LocalDate statMonth) {
        return postReviewId + "|" + stationName + "|" + dataScope + "|" + statMonth;
    }

    private String investmentKey(Long postReviewId, String itemNo, String investmentSource) {
        return postReviewId + "|" + itemNo + "|" + investmentSource;
    }

    private String financialKey(Long postReviewId, String itemNo, String itemName) {
        return postReviewId + "|" + itemNo + "|" + itemName;
    }

    /**
     * Excel 单元格中的月份可能是 2025/5 文本，也可能是日期单元格
     */
    private LocalDate toStatMonth(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Date) {
            return ((Date) value).toInstant().atZone(ZoneId.systemDefault()).toLocalDate().withDayOfMonth(1);
        }
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).toLocalDate().withDayOfMonth(1);
        }
        if (value instanceof LocalDate) {
            return ((LocalDate) value).withDayOfMonth(1);
        }
        String text = clean(String.valueOf(value));
        if (StrUtil.isBlank(text)) {
            return null;
        }
        for (String pattern : new String[]{"yyyy/M", "yyyy-M"}) {
            try {
                return YearMonth.parse(text, DateTimeFormatter.ofPattern(pattern)).atDay(1);
            } catch (Exception ignored) {
                // 尝试下一种格式
            }
        }
        for (String pattern : new String[]{"yyyy/M/d", "yyyy-M-d"}) {
            try {
                return LocalDate.parse(text, DateTimeFormatter.ofPattern(pattern));
            } catch (Exception ignored) {
                // 尝试下一种格式
            }
        }
        log.warn("统计月份格式非法，跳过: {}", text);
        return null;
    }

    private int findHeaderIndex(Map<Integer, ?> header, String keyword) {
        if (header == null) {
            return -1;
        }
        for (Map.Entry<Integer, ?> entry : header.entrySet()) {
            if (entry.getValue() == null) {
                continue;
            }
            String text = clean(String.valueOf(entry.getValue()));
            if (text != null && text.contains(keyword)) {
                return entry.getKey();
            }
        }
        return -1;
    }

    private Object numberOrRaw(String value) {
        BigDecimal number = toBigDecimal(value);
        return number == null ? value : number;
    }

    private Object rawCell(Map<Integer, ?> row, int index) {
        return row == null ? null : row.get(index);
    }

    private String cell(Map<Integer, ?> row, int index) {
        Object value = rawCell(row, index);
        if (value == null) {
            return null;
        }
        return clean(String.valueOf(value));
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
