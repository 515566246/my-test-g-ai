package com.green.cloud.det.service.roadtask.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.green.cloud.det.api.dto.resp.ProjectRespDTO;
import com.green.cloud.det.entity.DetNewFileProcessPO;
import com.green.cloud.det.enums.ProjectProcessTypeEnum;
import com.green.cloud.det.enums.road.FileProcessStatusEnum;
import com.green.cloud.det.enums.road.RoadProcessEnum;
import com.green.cloud.det.infrastructure.utils.RustfsUtil;
import com.green.cloud.det.service.DetNewFileProcessService;
import com.green.cloud.det.service.ProjectService;
import com.green.cloud.det.service.roadtask.dto.RoadPointCloudFileDTO;
import com.green.cloud.det.service.roadtask.dto.RoadScheduleTaskDTO;
import com.green.cloud.framework.common.util.json.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.green.cloud.det.service.ServerPathConstant.*;

/**
 * 道路调度任务生成服务
 * <p>
 * 职责：
 * 1. 解析远程文件列表，生成调度任务（业务逻辑核心）
 * 2. 获取原始点云数据文件（首次施工时使用）
 * 3. 构造调度任务对象
 * <p>
 * 注意：
 * - 本类属于 Service 层，不包含任何 HTTP 接口逻辑
 * - 与 Controller 解耦，便于单元测试与复用
 * - 依赖 Controller 中的路径常量（PROJECT_NAME、REMOTE_BASE_TEMPLATE 等），实际项目可将这些常量提取到配置或单独 Constants 类
 */
@Slf4j
@Service
public class RoadScheduleTaskGenerationService {
    @Autowired
    private ProjectService projectService;
    @Autowired
    private DetNewFileProcessService detNewFileProcessService;
    @Autowired
    private RustfsUtil rustfsUtil;
    /**
     * 项目名称（可配置的动态参数）
     */
    private static final String PROJECT_NAME = "demo_project";

    /**
     * 查找当前文件的上一个节点文件（前一个日期的同路段同工序文件）
     * 如果当前不是 EARTHWORK 的话 historicalFiles 如果是空的情况下 需要返回 上一个工序的最后一个文件的数据
     */
    private static RoadPointCloudFileDTO findPreviousNodeFile(RoadPointCloudFileDTO currentFile, List<DetNewFileProcessPO> allFiles, Map<String, RoadPointCloudFileDTO> allFilesMap) {
        String targetRoadName = currentFile.getRoadName();
        Integer processCode = currentFile.getProcessCode();

        // 1. 先找同路段、同工序、日期早于当前文件的已处理文件
        List<RoadPointCloudFileDTO> historicalFiles = allFiles.stream().filter(po -> po.getProcessStatus() != null).map(po -> allFilesMap.get(po.getFilePath())).filter(dto -> dto != null && !dto.getSpecialProcess()).filter(dto -> targetRoadName.equals(dto.getRoadName())).filter(dto -> processCode.equals(dto.getProcessCode())).filter(dto -> isDateBefore(dto.getDate(), currentFile.getDate())).sorted((dto1, dto2) -> compareDateStrings(Integer.valueOf(dto2.getDate()), Integer.valueOf(dto1.getDate()))) // 降序
                .collect(Collectors.toList());

        if (!historicalFiles.isEmpty()) {
            // 有同工序历史文件，返回最近的一个
            return historicalFiles.get(0);
        }

        // 2. 如果没有同工序历史文件，且当前不是 "01"（土石方），则查找上一个工序的最新文件
        if (!RoadProcessEnum.EARTHWORK.getCode().equals(processCode)) {
            RoadProcessEnum byCode = RoadProcessEnum.getByCode(processCode);
            RoadProcessEnum prevProcess = RoadProcessEnum.getPreviousProcess(byCode.getCodeStr());
            if (prevProcess != null) {
                Integer prevProcessCode = prevProcess.getCode();

                List<RoadPointCloudFileDTO> prevProcessFiles = allFiles.stream().filter(po -> po.getProcessStatus() != null).map(po -> allFilesMap.get(po.getFilePath())).filter(dto -> dto != null && !dto.getSpecialProcess()).filter(dto -> targetRoadName.equals(dto.getRoadName())).filter(dto -> prevProcessCode.equals(dto.getProcessCode())).sorted((dto1, dto2) -> compareDateStrings(Integer.valueOf(dto2.getDate()), Integer.valueOf(dto1.getDate()))) // 降序
                        .collect(Collectors.toList());

                if (!prevProcessFiles.isEmpty()) {
                    return prevProcessFiles.get(0);
                }
            }
        }
        return null;
    }

    /**
     * 比较两个日期字符串的先后（格式：yyyyMMddHHmmss）
     *
     * @param dateStr1 日期字符串1
     * @param current  日期字符串2
     * @return 如果dateStr1在dateStr2之前返回true，否则返回false
     */
    private static boolean isDateBefore(String dateStr1, String current) {
        if (dateStr1 == null || current == null) {
            return false;
        }
        // 直接字符串比较
        return Integer.parseInt(dateStr1) < Integer.parseInt(current);
    }

    /**
     * 比较两个日期字符串用于排序（降序）
     *
     * @param dateValue1 日期字符串1
     * @param dateValue2 日期字符串2
     * @return 比较结果
     */
    private static int compareDateStrings(Integer dateValue1, Integer dateValue2) {
        if (dateValue1 == null && dateValue2 == null) {
            return 0;
        }
        if (dateValue1 == null) {
            return -1;
        }
        if (dateValue2 == null) {
            return 1;
        }
        return dateValue1.compareTo(dateValue2);
    }

    /**
     * 解析文件列表并生成调度任务
     * <p>
     * 规则：
     * 1. 如果所有文件状态都是已处理(PROCESSED) → 直接返回空任务队列
     * 2. 如果是处理中(PROCESSING) → 直接忽略这些文件
     * 3. 只筛选待处理(PENDING_PROCESS)状态的文件按原逻辑生成任务
     * 4. 如果某路段+工序只有最新日期的文件，且历史上没有文件 → 首次施工（合并原始点云数据）
     * 5. 如果历史上存在文件 → 取最近的一个历史文件与最新文件组合成增量任务
     * <p>
     * 步骤：
     * - 过滤出待处理状态的文件
     * - 解析文件名得到 RoadPointCloudFileDTO
     * - 按日期排序
     * - 识别最新日期文件
     * - 按路段+桩号+工序分组
     * - 对每组判断历史文件存在性，分别构造任务
     * <p>
     * 说明：业务逻辑保证每天只有一个进度文件，因此最新日期文件直接取最后一个元素，无需额外过滤列表。
     *
     * @param huadianNewFileProcessPOS 远程目录下的文件名列表
     * @return 生成的调度任务列表
     */
    public List<RoadScheduleTaskDTO> generateScheduleTasks(List<DetNewFileProcessPO> huadianNewFileProcessPOS) {
        List<RoadScheduleTaskDTO> tasks = new ArrayList<>();

        if (huadianNewFileProcessPOS == null || huadianNewFileProcessPOS.isEmpty()) {
            log.warn("文件列表为空，无法生成任务");
            return tasks;
        }

        // 1. 过滤出待处理状态的文件（忽略处理中状态，如果全部已处理则直接返回空）
        List<DetNewFileProcessPO> pendingFiles = huadianNewFileProcessPOS.stream().filter(po -> po.getProcessStatus() != null).filter(po -> {
            Integer status = po.getProcessStatus();
            // 忽略处理中状态，只保留待处理和处理失败状态（如果需要重试的话）
            return FileProcessStatusEnum.PENDING_PROCESS.getCode().equals(status) || FileProcessStatusEnum.PROCESS_FAILED.getCode().equals(status);
        }).collect(Collectors.toList());

        // 如果没有待处理的文件，检查是否全部已处理
        boolean allProcessed = huadianNewFileProcessPOS.stream().filter(po -> po.getProcessStatus() != null).allMatch(po -> FileProcessStatusEnum.PROCESSED.getCode().equals(po.getProcessStatus()));

        if (allProcessed) {
            log.info("所有文件状态均为已处理，无需生成调度任务");
            return tasks;
        }

        // 如果没有待处理文件但有处理中文件，记录日志并返回
        if (pendingFiles.isEmpty()) {
            log.info("没有待处理的文件，存在处理中的文件，跳过任务生成");
            return tasks;
        }

        log.info("筛选出待处理文件数量: {}，开始为每个待处理文件查找上一个节点文件生成调度任务", pendingFiles.size());

        // 2. 先将所有原始文件解析为DTO，方便后续查找
        Map<String, RoadPointCloudFileDTO> allFilesMap = huadianNewFileProcessPOS.stream()
                .filter(po -> po.getFilePath() != null)
                .collect(Collectors.toMap(DetNewFileProcessPO::getFilePath, po -> {
                    try {
                        RoadPointCloudFileDTO dto = RoadPointCloudFileDTO.parse(po.getFileName());
                        dto.setRemoteFilePath(po.getFilePath());
                        return dto;
                    } catch (Exception e) {
                        log.error("解析文件名失败: {}, 原因: {}", po.getFilePath(), e.getMessage());
                        return null;
                    }
                }, (existing, replacement) -> existing));

        // 3. 遍历每个待处理文件，为每个文件查找上一个节点文件生成任务
        for (DetNewFileProcessPO pendingFile : pendingFiles) {
            Long projectId = pendingFile.getProjectId();
            try {
                // 解析当前待处理文件
                RoadPointCloudFileDTO currentFile = RoadPointCloudFileDTO.parse(pendingFile.getFileName());
                if (currentFile.getStatus() == 2) {
                    log.error("文件状态为废弃文件 不处理: {}", pendingFile.getFileName());
                    continue;
                }
                Integer fileType = pendingFile.getFileType();
                ProjectProcessTypeEnum byCode = ProjectProcessTypeEnum.getByCode(fileType);
                currentFile.setRemoteFilePath(pendingFile.getFilePath());
                currentFile.setFileProcessId(pendingFile.getId());
                if (currentFile.getSpecialProcess()) {
                    RoadScheduleTaskDTO specialProcessScheduleTask = createSpecialProcessScheduleTask(currentFile, pendingFile.getFilePath());
                    log.info("为特殊工序文件生成调度任务: {}", specialProcessScheduleTask);
                    tasks.add(specialProcessScheduleTask);
                    continue;
                }

                // 在原始列表中找到当前文件的上一个节点文件（前一个日期的文件）
                RoadPointCloudFileDTO previousFile = findPreviousNodeFile(currentFile, huadianNewFileProcessPOS, allFilesMap);
                List<RoadPointCloudFileDTO> taskFiles = new ArrayList<>();

                if (previousFile != null) {
                    // 有上一个节点文件，生成增量任务
                    taskFiles.add(previousFile);
                    taskFiles.add(currentFile);

                    RoadScheduleTaskDTO task = createScheduleTask(taskFiles, projectId);
                    if (task != null) {
                        tasks.add(task);
                        log.info("为待处理文件生成增量任务: 文件={}, 上一个节点={}, 路段={}, 工序={}, 日期范围={}~{}", pendingFile.getFilePath(), previousFile.getFormattedDate(), task.getRoadName(), task.getProcessName(), task.getStartDate(), task.getEndDate());
                    }
                } else {
                    ProjectRespDTO project = projectService.getProject(projectId);
                    String projectName = project.getProjectName();
                    // 没有上一个节点文件，找到原始地貌数据
                    DetNewFileProcessPO originFile = detNewFileProcessService.getOriginPointCloudFile(project.getId());
                    if (originFile != null) {
                        RoadPointCloudFileDTO originLas = new RoadPointCloudFileDTO();
                        originLas.setRemoteFilePath(originFile.getFilePath());
                        originLas.setFileProcessId(originFile.getId());
                        originLas.setProcessCode(RoadProcessEnum.ORIGINAL_LANDSCAPE.getCode());
                        originLas.setDate("000000");
                        taskFiles.add(originLas);
                    }
                    taskFiles.add(currentFile);

                    RoadScheduleTaskDTO task = createScheduleTask(taskFiles, projectId);
                    if (task != null) {
                        tasks.add(task);
                        log.info("为待处理road文件生成[首次]施工任务: 文件={}, 路段={}, 工序={}, 文件数={}, 日期={}", pendingFile.getFilePath(), task.getRoadName(), task.getProcessName(), taskFiles.size(), task.getStartDate());
                    }
                }
            } catch (Exception e) {
                log.error("处理待处理文件异常: {}, 原因: {}", pendingFile.getFilePath(), e.getMessage(), e);
            }
        }

        return tasks;
    }

    /**
     * 根据文件列表创建调度任务对象
     * <p>
     * 校验文件是否属于同一路段+桩号+工序，设置任务属性
     *
     * @param allFiles 参与本次任务的所有文件（含历史或原始数据）
     * @return 构造好的 RoadScheduleTaskDTO，若校验失败返回 null
     */
    public RoadScheduleTaskDTO createScheduleTask(List<RoadPointCloudFileDTO> allFiles, Long projectId) {
        if (allFiles == null || allFiles.isEmpty()) {
            return null;
        }
        // 按日期排序
        allFiles.sort(Comparator.comparing(RoadPointCloudFileDTO::getDate));
        allFiles.forEach(roadPointCloudFile -> {
            List<String> urls = new ArrayList<>();
            String remoteFilePath = roadPointCloudFile.getRemoteFilePath();
            if (roadPointCloudFile.getProcessCode().equals(RoadProcessEnum.ORIGINAL_LANDSCAPE.getCode())) {
                //表示原始数据  _路面 只要 las文件路径
                urls.add(rustfsUtil.getTempUrl(remoteFilePath + ".las"));
            } else {
                urls.add(rustfsUtil.getTempUrl(remoteFilePath + ".dxf"));
                urls.add(rustfsUtil.getTempUrl(remoteFilePath + ".las"));
            }
            roadPointCloudFile.setFileUrlPath(urls);
        });

        RoadPointCloudFileDTO firstFile = allFiles.get(0);
        firstFile.setSortNum(0);
        RoadPointCloudFileDTO lastFile = allFiles.get(allFiles.size() - 1);
        lastFile.setSortNum(1);

        RoadScheduleTaskDTO task = new RoadScheduleTaskDTO();
        task.setRoadName(firstFile.getRoadName());
        task.setStartPile(firstFile.getStartPile());
        task.setStartDate(firstFile.getFormattedDate());
        if (firstFile.getProcessCode().equals(RoadProcessEnum.ORIGINAL_LANDSCAPE.getCode())) {
            task.setRoadName(lastFile.getRoadName());
            task.setStartPile("0");
            task.setStartDate(lastFile.getFormattedDate());
        }
        task.setRoadName(lastFile.getRoadName());
        task.setStartPile("0");
        task.setEndPile(lastFile.getEndPile());
        task.setProcessCode(lastFile.getProcessCode());
        task.setProcessName(lastFile.getProcessName());
        task.setStatus("PENDING");
        task.setEndDate(lastFile.getFormattedDate());
        task.setFileList(allFiles);
        task.setProcessStatus(lastFile.getStatus());
        task.setDescription("包含 " + allFiles.size() + " 个文件");
        task.setFileProcessId(lastFile.getFileProcessId());
        task.setProjectId(projectId);
        return task;
    }

    public RoadScheduleTaskDTO createSpecialProcessScheduleTask(RoadPointCloudFileDTO fileDTO, String filePath) {
        RoadScheduleTaskDTO task = new RoadScheduleTaskDTO();
        //表示路面数据 _路面 只要 shp shx 文件路径
        List<String> urls = new ArrayList<>();
        String remoteFilePath = fileDTO.getRemoteFilePath();
        urls.add(rustfsUtil.getTempUrl(remoteFilePath + ".dxf"));
        fileDTO.setFileUrlPath(urls);
        task.setRoadName(fileDTO.getRoadName());
        task.setStartPile(fileDTO.getStartPile());
        task.setEndPile(fileDTO.getEndPile());
        task.setProcessCode(fileDTO.getProcessCode());
        task.setProcessName(fileDTO.getProcessName());
        task.setStatus("PENDING");
        task.setStartDate(fileDTO.getFormattedDate());
        task.setEndDate(fileDTO.getFormattedDate());
        task.setFileList(Collections.singletonList(fileDTO));
        task.setRemoteBasePath(filePath);
        task.setProcessStatus(fileDTO.getStatus());
        task.setSpecialProcess(true);
        task.setDescription("包含 1 文件 特殊工序 ");
        task.setFileProcessId(fileDTO.getFileProcessId());
        return task;
    }
}