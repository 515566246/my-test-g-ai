package com.green.cloud.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.green.cloud.ai.entity.PostReportDeviceProcessData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 后评价风机过程数据 Mapper。
 */
@Mapper
public interface PostReportDeviceProcessDataMapper extends BaseMapper<PostReportDeviceProcessData> {

    /**
     * 抢占中尺度生成锁：仅当全场所有活跃记录都不是"生成中(1)/成功(2)"时，批量置为生成中(1)。
     * <p>返回 0 时说明全场已有生成中或已成功的记录，调用方应直接读表。
     *
     * @return 受影响行数；> 0 表示本次抢占成功
     */
    int lockMesoscaleGeneration(@Param("postReviewId") Long postReviewId,
                                @Param("processNo") String processNo,
                                @Param("updater") String updater);

    /**
     * 回写中尺度成功结果：更新该后评价下全部活跃记录。
     *
     * @return 受影响行数
     */
    int finishMesoscaleGeneration(@Param("postReviewId") Long postReviewId,
                                  @Param("data") PostReportDeviceProcessData data,
                                  @Param("updater") String updater);

    /**
     * 回写中尺度失败状态：更新该后评价下全部活跃记录。
     *
     * @return 受影响行数
     */
    int failMesoscaleGeneration(@Param("postReviewId") Long postReviewId,
                                @Param("errorMsg") String errorMsg,
                                @Param("updater") String updater);

    int saveMesoscaleAnalysis(@Param("postReviewId") Long postReviewId,
                              @Param("avg20y") java.math.BigDecimal avg20y,
                              @Param("originStart") java.time.LocalDateTime originStart,
                              @Param("originEnd") java.time.LocalDateTime originEnd,
                              @Param("sliceStart") java.time.LocalDateTime sliceStart,
                              @Param("sliceEnd") java.time.LocalDateTime sliceEnd,
                              @Param("dataPointCount") Integer dataPointCount,
                              @Param("updater") String updater);
}