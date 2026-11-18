package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * 首页数据聚合实体
 */
@Data
@TableName("home_data")
public class HomeData {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 数据类型（INVESTMENT_PLAN, STAGE_RATE, INDICATOR_INFO, NEWS_POLICY）
     */
    private String dataType;
    
    /**
     * 具体的数据内容（JSON格式字符串）
     */
    private String data;
    
    /**
     * 最后更新时间
     */
    private LocalDateTime updateTime;
}