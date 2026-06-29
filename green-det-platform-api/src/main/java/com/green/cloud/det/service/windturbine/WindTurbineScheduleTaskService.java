package com.green.cloud.det.service.windturbine;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.det.api.dto.req.AlgorithmEarthworkDTO;
import com.green.cloud.det.controller.admin.reqdto.ScheduleTaskPageReqDTO;
import com.green.cloud.det.controller.admin.respdto.ScheduleTaskRespDTO;
import com.green.cloud.det.entity.DetWindTurbineScheduleTaskPO;
import com.green.cloud.det.service.roadtask.dto.TaskCallbackResultDTO;
import com.green.cloud.det.service.windturbine.dto.WindTurbineScheduleTaskDTO;
import com.green.cloud.framework.common.pojo.PageResult;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 风机基础施工调度任务Service
 *
 * @author wuxy
 * @date 2026-04-24
 */
public interface WindTurbineScheduleTaskService extends IService<DetWindTurbineScheduleTaskPO> {

    /**
     * 生成调度任务（检查是否已存在完成或处理中的任务）
     *
     * @param taskDTO 任务DTO
     * @param projectId 项目ID
     * @return 是否创建新任务
     */
    boolean generateScheduleTask(WindTurbineScheduleTaskDTO taskDTO, Long projectId);

    /**
     * 根据任务编号查询任务
     *
     * @param taskNo 任务编号
     * @return 任务PO
     */
    DetWindTurbineScheduleTaskPO getByTaskNo(String taskNo);

    /**
     * 查询待处理的任务列表
     *
     * @return 待处理任务列表
     */
    List<DetWindTurbineScheduleTaskPO> listPendingTasks();

    /**
     * 根据项目ID查询待处理任务列表
     *
     * @param projectId 项目ID
     * @return 待处理任务列表
     */
    List<DetWindTurbineScheduleTaskPO> listPendingTasksByProjectId(Long projectId);

    /**
     * 更新任务状态为处理中
     *
     * @param taskId 任务ID
     * @return 是否成功
     */
    boolean updateToProcessing(Long taskId);

    /**
     * 更新任务状态为已完成
     *
     * @param taskId 任务ID
     * @param localPath 本地保存路径
     * @return 是否成功
     */
    boolean updateToCompleted(Long taskId, String localPath);

    /**
     * 更新任务状态为失败
     *
     * @param taskId 任务ID
     * @param failReason 失败原因
     * @return 是否成功
     */
    boolean updateToFailed(Long taskId, String failReason);

    /**
     * 检查任务是否可以创建新任务（已完成的任务不能再创建）
     *
     * @param taskNo 任务编号
     * @return 是否可以创建
     */
    boolean canCreateNewTask(String taskNo);

    /**
     * 更新任务状态为已分发（已发送给三方）
     *
     * @param taskId 任务ID
     * @param thirdPartyUrl 三方接口URL
     * @param requestParams 请求参数
     * @return 是否成功
     */
    boolean updateToDispatched(Long taskId, String thirdPartyUrl, String requestParams);

    /**
     * 处理三方回调，更新任务状态
     *
     * @param taskId 任务ID
     * @param thirdPartyTaskId 三方任务ID
     * @param callbackData 回调数据
     * @return 是否成功
     */
    boolean handleCallback(Long taskId, AlgorithmEarthworkDTO callbackData);

    /**
     * 处理任务执行结果回调（支持新的回调数据结构）
     *
     * @param callbackResult 回调结果DTO
     * @return 是否成功
     */
    boolean handleTaskCallback(TaskCallbackResultDTO callbackResult);

    /**
     * 根据三方任务ID查询任务
     *
     * @param thirdPartyTaskId 三方任务ID
     * @return 任务PO
     */
    DetWindTurbineScheduleTaskPO getByThirdPartyTaskId(String thirdPartyTaskId);

    /**
     * 分页查询风机基础调度任务
     *
     * @param pageReqDTO 分页查询请求
     * @return 分页结果
     */
    PageResult<ScheduleTaskRespDTO> getPage(ScheduleTaskPageReqDTO pageReqDTO);

    boolean updateToPending(@NotNull(message = "计算ID") Long id);
}
