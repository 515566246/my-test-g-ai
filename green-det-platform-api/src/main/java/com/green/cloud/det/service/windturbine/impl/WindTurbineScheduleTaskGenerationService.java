package com.green.cloud.det.service.windturbine.impl;

import com.green.cloud.det.api.dto.resp.ProjectRespDTO;
import com.green.cloud.det.entity.DetNewFileProcessPO;
import com.green.cloud.det.enums.ProjectProcessTypeEnum;
import com.green.cloud.det.enums.road.FileProcessStatusEnum;
import com.green.cloud.det.enums.windturbine.WindTurbineProcessEnum;
import com.green.cloud.det.service.DetNewFileProcessService;
import com.green.cloud.det.service.ProjectService;
import com.green.cloud.det.service.roadtask.dto.RoadPointCloudFileDTO;
import com.green.cloud.det.service.windturbine.dto.WindTurbinePointCloudFileDTO;
import com.green.cloud.det.service.windturbine.dto.WindTurbineScheduleTaskDTO;
import com.green.cloud.framework.common.util.json.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.green.cloud.det.service.ServerPathConstant.REMOTE_BASE_TEMPLATE;
import static com.green.cloud.det.service.ServerPathConstant.REMOTE_ORIGIN_TEMPLATE;

/**
 * 风机基础调度任务生成服务
 * <p>
 * 职责：
 * 1. 解析远程文件列表，生成调度任务（业务逻辑核心）
 * 2. 获取原始点云数据文件（首次施工时使用）
 * 3. 构造调度任务对象
 * <p>
 * 风机基础文件名格式：F01-04-0-251114
 * - F01：F表示风机基础，01表示风机编号
 * - 04：施工工序代码（00原始地貌 01土石方 02垫层 03绑扎钢筋 04浇筑模板 05混凝土基础 06基础回填 07平台恢复）
 * - 0：当前工序的施工完工状态（0未完工，1完工）
 * - 251114：日期（25年11月14日）
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Slf4j
@Service
public class WindTurbineScheduleTaskGenerationService {
    @Autowired
    private DetNewFileProcessService detNewFileProcessService;

    @Autowired
    private ProjectService projectService;

    /**
     * 项目名称（可配置的动态参数）
     */
    private static final String PROJECT_NAME = "demo_project";

    /**
     * 查找当前文件的上一个节点文件（前一个日期的同风机同工序文件）
     */
    private static WindTurbinePointCloudFileDTO findPreviousNodeFile(WindTurbinePointCloudFileDTO currentFile,
                                                                      List<DetNewFileProcessPO> allFiles,
                                                                      Map<String, WindTurbinePointCloudFileDTO> allFilesMap) {
        String targetTurbineNo = currentFile.getTurbineNo();
        Integer processCode = currentFile.getProcessCode();

        // 1. 先找同风机、同工序、日期早于当前文件的已处理文件
        List<WindTurbinePointCloudFileDTO> historicalFiles = allFiles.stream()
                .filter(po -> po.getProcessStatus() != null)
                .map(po -> allFilesMap.get(po.getFilePath()))
                .filter(dto -> dto != null)
                .filter(dto -> targetTurbineNo.equals(dto.getTurbineNo()))
                .filter(dto -> processCode.equals(dto.getProcessCode()))
                .filter(dto -> isDateBefore(dto.getDateStr(), currentFile.getDateStr()))
                .sorted((dto1, dto2) -> compareDateStrings(dto2.getDateStr(), dto1.getDateStr()))
                .collect(Collectors.toList());

        if (!historicalFiles.isEmpty()) {
            return historicalFiles.get(0);
        }

        // 2. 如果没有同工序历史文件，且当前不是第一道工序，则查找上一个工序的最新文件
        WindTurbineProcessEnum currentProcess = WindTurbineProcessEnum.getByCode(String.valueOf(currentFile.getProcessCode()));
        if (currentProcess != null && currentProcess.getPreviousProcess() != null) {
            WindTurbineProcessEnum prevProcess = currentProcess.getPreviousProcess();
            Integer prevProcessCode = prevProcess.getOrder();

            List<WindTurbinePointCloudFileDTO> prevProcessFiles = allFiles.stream()
                    .filter(po -> po.getProcessStatus() != null)
                    .map(po -> allFilesMap.get(po.getFilePath()))
                    .filter(dto -> dto != null)
                    .filter(dto -> targetTurbineNo.equals(dto.getTurbineNo()))
                    .filter(dto -> prevProcessCode.equals(dto.getProcessCode()))
                    .sorted((dto1, dto2) -> compareDateStrings(dto2.getDateStr(), dto1.getDateStr()))
                    .collect(Collectors.toList());

            if (!prevProcessFiles.isEmpty()) {
                return prevProcessFiles.get(0);
            }
        }
        return null;
    }

    /**
     * 比较两个日期字符串的先后（格式：YYMMDD）
     */
    private static boolean isDateBefore(String dateStr1, String current) {
        if (dateStr1 == null || current == null) {
            return false;
        }
        return Integer.parseInt(dateStr1) < Integer.parseInt(current);
    }

    /**
     * 比较两个日期字符串用于排序（降序）
     */
    private static int compareDateStrings(String dateValue1, String dateValue2) {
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
     * 根据项目名获取远程基础路径
     */
    public String getRemoteBasePath(String projectName) {
        String actualProjectName = (projectName != null && !projectName.isEmpty()) ? projectName : PROJECT_NAME;
        return String.format(REMOTE_BASE_TEMPLATE, actualProjectName);
    }

    public String getRemoteBaseTypePath(String projectName, ProjectProcessTypeEnum projectProcessTypeEnum) {
        String actualProjectName = (projectName != null && !projectName.isEmpty()) ? projectName : PROJECT_NAME;
        return String.format(REMOTE_BASE_TEMPLATE, actualProjectName) + "/" + projectProcessTypeEnum.getDesc();
    }

    public String getRemoteOriginPath(String projectName) {
        String actualProjectName = (projectName != null && !projectName.isEmpty()) ? projectName : PROJECT_NAME;
        return String.format(REMOTE_ORIGIN_TEMPLATE, actualProjectName);
    }

    /**
     * 解析文件列表并生成调度任务
     * <p>
     * 规则：
     * 1. 如果所有文件状态都是已处理(PROCESSED) → 直接返回空任务队列
     * 2. 如果是处理中(PROCESSING) → 直接忽略这些文件
     * 3. 只筛选待处理(PENDING_PROCESS)状态的文件按原逻辑生成任务
     * 4. 如果某风机+工序只有最新日期的文件，且历史上没有文件 → 首次施工（合并原始点云数据）
     * 5. 如果历史上存在文件 → 取最近的一个历史文件与最新文件组合成增量任务
     *
     * @param huadianNewFileProcessPOS 远程目录下的文件名列表
     * @return 生成的调度任务列表
     */
    public List<WindTurbineScheduleTaskDTO> generateScheduleTasks(List<DetNewFileProcessPO> huadianNewFileProcessPOS) {
        List<WindTurbineScheduleTaskDTO> tasks = new ArrayList<>();

        if (huadianNewFileProcessPOS == null || huadianNewFileProcessPOS.isEmpty()) {
            log.warn("风机基础文件列表为空，无法生成任务");
            return tasks;
        }

        // 1. 过滤出待处理状态的文件
        List<DetNewFileProcessPO> pendingFiles = huadianNewFileProcessPOS.stream()
                .filter(po -> po.getProcessStatus() != null)
                .filter(po -> {
                    Integer status = po.getProcessStatus();
                    return FileProcessStatusEnum.PENDING_PROCESS.getCode().equals(status)
                            || FileProcessStatusEnum.PROCESS_FAILED.getCode().equals(status);
                })
                .collect(Collectors.toList());

        // 如果没有待处理的文件，检查是否全部已处理
        boolean allProcessed = huadianNewFileProcessPOS.stream()
                .filter(po -> po.getProcessStatus() != null)
                .allMatch(po -> FileProcessStatusEnum.PROCESSED.getCode().equals(po.getProcessStatus()));

        if (allProcessed) {
            log.info("风机基础所有文件状态均为已处理，无需生成调度任务");
            return tasks;
        }

        // 如果没有待处理文件但有处理中文件，记录日志并返回
        if (pendingFiles.isEmpty()) {
            log.info("风机基础没有待处理的文件，存在处理中的文件，跳过任务生成");
            return tasks;
        }

        log.info("风机基础筛选出待处理文件数量: {}，开始为每个待处理文件查找上一个节点文件生成调度任务", pendingFiles.size());

        // 2. 先将所有原始文件解析为DTO，方便后续查找
        Map<String, WindTurbinePointCloudFileDTO> allFilesMap = huadianNewFileProcessPOS.stream()
                .filter(po -> po.getFilePath() != null)
                .collect(Collectors.toMap(
                        DetNewFileProcessPO::getFilePath,
                        po -> {
                            try {
                                WindTurbinePointCloudFileDTO dto = WindTurbinePointCloudFileDTO.parse(po.getFilePath());
                                dto.setRemoteFilePath(getRemoteBasePath(PROJECT_NAME) + "/" + po.getFilePath());
                                return dto;
                            } catch (Exception e) {
                                log.error("解析风机基础文件名失败: {}, 原因: {}", po.getFilePath(), e.getMessage());
                                return null;
                            }
                        },
                        (existing, replacement) -> existing
                ));

        // 3. 遍历每个待处理文件，为每个文件查找上一个节点文件生成任务
        for (DetNewFileProcessPO pendingFile : pendingFiles) {
            Long projectId = pendingFile.getProjectId();
            try {
                // 解析当前待处理文件
                WindTurbinePointCloudFileDTO currentFile = WindTurbinePointCloudFileDTO.parse(pendingFile.getFilePath());

                // 废弃文件不处理
                if (currentFile.getFinishStatus() != null && currentFile.getFinishStatus() == 2) {
                    log.warn("风机基础文件状态为废弃文件，不处理: {}", pendingFile.getFileName());
                    continue;
                }

                currentFile.setRemoteFilePath(getRemoteBasePath(PROJECT_NAME) + "/" + pendingFile.getFilePath());
                currentFile.setFileProcessId(pendingFile.getId());

                List<WindTurbinePointCloudFileDTO> taskFiles = new ArrayList<>();

                // 在原始列表中找到当前文件的上一个节点文件（前一个日期的文件）
                WindTurbinePointCloudFileDTO previousFile = findPreviousNodeFile(currentFile, huadianNewFileProcessPOS, allFilesMap);

                if (previousFile != null) {
                    // 有上一个节点文件，生成增量任务
                    taskFiles.add(previousFile);
                    taskFiles.add(currentFile);

                    WindTurbineScheduleTaskDTO task = createScheduleTask(taskFiles, projectId);
                    if (task != null) {
                        tasks.add(task);
                        log.info("为风机基础待处理文件生成增量任务: 文件={}, 上一个节点={}, 风机={}, 工序={}, 日期范围={}~{}",
                                pendingFile.getFilePath(), previousFile.getFormattedDate(),
                                task.getTurbineNo(), task.getProcessName(),
                                task.getStartDate(), task.getEndDate());
                    }
                } else {
                    // 没有上一个节点文件，生成首次施工任务（使用原始地貌文件）
                    ProjectRespDTO project = projectService.getProject(projectId);
                    String projectName = project != null ? project.getProjectName() : PROJECT_NAME;

                    // 没有上一个节点文件，找到原始地貌数据
                    DetNewFileProcessPO originFile = detNewFileProcessService.getOriginPointCloudFile(project.getId());
                    if (originFile != null) {
                        WindTurbinePointCloudFileDTO originLas = new WindTurbinePointCloudFileDTO();
                        originLas.setRemoteFilePath(originFile.getFilePath() + "/" + originFile.getFileName());
                        taskFiles.add(originLas);
                    }
                    taskFiles.add(currentFile);

                    WindTurbineScheduleTaskDTO task = createScheduleTask(taskFiles, projectId);
                    if (task != null) {
                        tasks.add(task);
                        log.info("为风机基础待处理文件生成首次施工任务: 文件={}, 风机={}, 工序={}, 文件数={}, 日期={}",
                                pendingFile.getFilePath(), task.getTurbineNo(), task.getProcessName(),
                                taskFiles.size(), task.getStartDate());
                    }
                }
            } catch (Exception e) {
                log.error("处理风机基础待处理文件异常: {}, 原因: {}", pendingFile.getFilePath(), e.getMessage(), e);
            }
        }

        return tasks;
    }


    /**
     * 根据文件列表创建调度任务对象
     */
    public WindTurbineScheduleTaskDTO createScheduleTask(List<WindTurbinePointCloudFileDTO> allFiles, Long projectId) {
        if (allFiles == null || allFiles.isEmpty()) {
            return null;
        }

        // 按日期排序
        allFiles.sort(Comparator.comparing(WindTurbinePointCloudFileDTO::getDateStr));

        WindTurbinePointCloudFileDTO firstFile = allFiles.get(0);
        firstFile.setSortNum(0);
        WindTurbinePointCloudFileDTO lastFile = allFiles.get(allFiles.size() - 1);
        lastFile.setSortNum(1);

        WindTurbineScheduleTaskDTO task = new WindTurbineScheduleTaskDTO();
        task.setTurbineNo(lastFile.getTurbineNo());
        task.setProcessCode(lastFile.getProcessCode());
        task.setProcessName(lastFile.getProcessName());
        task.setStatus("PENDING");
        task.setStartDate(firstFile.getFormattedDate());
        task.setEndDate(lastFile.getFormattedDate());
        task.setFileList(allFiles);
        task.setRemoteBasePath(getRemoteBasePath(PROJECT_NAME));
        task.setProcessStatus(lastFile.getFinishStatus());
        task.setDescription("风机基础调度任务，包含 " + allFiles.size() + " 个文件");
        task.setFileProcessId(lastFile.getFileProcessId());
        task.setProjectId(projectId);
        task.setSpecialProcess(lastFile.getSpecialProcess()?1:0);
        return task;
    }
}
