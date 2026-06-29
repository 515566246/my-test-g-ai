package com.green.cloud.det.service.roadtask;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.det.api.dto.req.AlgorithmEarthworkDTO;
import com.green.cloud.det.controller.admin.reqdto.ProjectRoadShowReq;
import com.green.cloud.det.controller.admin.reqdto.ScheduleTaskPageReqDTO;
import com.green.cloud.det.controller.admin.respdto.ScheduleTaskRespDTO;
import com.green.cloud.det.entity.DetRoadScheduleTaskPO;
import com.green.cloud.det.service.roadtask.dto.RoadScheduleTaskDTO;
import com.green.cloud.det.service.roadtask.dto.RoadThirdCallBackDTO;
import com.green.cloud.framework.common.pojo.PageResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 道路施工调度任务Service
 *
 * @author wuxy
 * @date 2026-03-18
 */
public interface RoadScheduleTaskService extends IService<DetRoadScheduleTaskPO> {

    /**
     * 生成调度任务（检查是否已存在完成或处理中的任务）
     *
     * @param taskDTO 任务DTO
     * @return 是否创建新任务
     */
    boolean generateScheduleTask(RoadScheduleTaskDTO taskDTO, Long projectId);

    /**
     * 根据任务编号查询任务
     *
     * @param taskNo 任务编号
     * @return 任务PO
     */
    DetRoadScheduleTaskPO getByTaskNo(String taskNo);

    /**
     * 查询待处理的任务列表
     *
     * @return 待处理任务列表
     */
    List<DetRoadScheduleTaskPO> listPendingTasks();

    /**
     * 更新任务状态为处理中
     *
     * @param taskId 任务ID
     * @return 是否成功
     */
    boolean updateToProcessing(Long taskId);

    @Transactional(rollbackFor = Exception.class)
    boolean updateToPending(Long taskId);

    /**
     * 更新任务状态为已完成
     *
     * @param taskId    任务ID
     * @param localPath 本地保存路径
     * @return 是否成功
     */
    boolean updateToCompleted(Long taskId, String localPath);

    /**
     * 更新任务状态为失败
     *
     * @param taskId     任务ID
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
     * @param taskId        任务ID
     * @param thirdPartyUrl 三方接口URL
     * @param requestParams 请求参数
     * @return 是否成功
     */
    boolean updateToDispatched(Long taskId, String thirdPartyUrl, String requestParams);

    /**
     * 处理三方回调，更新任务状态
     *
     * @param taskId       任务ID
     * @param callbackData 回调数据
     * @return 是否成功
     */
    boolean handleCallback(Long taskId, AlgorithmEarthworkDTO callbackData);

    List<DetRoadScheduleTaskPO> listPendingTasksByProjectId(Long projectId);

    List<RoadThirdCallBackDTO> getDoneRoadScheduleTaskData(ProjectRoadShowReq req);

    /**
     * 分页查询道路调度任务
     *
     * @param pageReqDTO 分页查询请求
     * @return 分页结果
     */
    PageResult<ScheduleTaskRespDTO> getPage(ScheduleTaskPageReqDTO pageReqDTO);
}
