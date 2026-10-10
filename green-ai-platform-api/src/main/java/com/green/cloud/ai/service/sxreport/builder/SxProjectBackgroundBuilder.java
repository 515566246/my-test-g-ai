package com.green.cloud.ai.service.sxreport.builder;

import com.green.cloud.ai.infrastructure.enums.BidReportDictEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 项目建设背景 Builder
 * <p>
 * 数据源：{@link BidReportDictEnum#YEAR_2026}（竞配年份字典） + 项目地址 + 项目名称。
 * <p>
 * 模板：
 * {竞配工作发布时间}，{发布单位}印发{文件名称}{文号}，按照通知要求，
 * 新能源公司积极对接{项目所在市县区}人民政府，双方约定在{项目所在市县区}境内开发建设风电项目。
 * {竞配文件取得日期}已取得{竞配结果发布单位}印发{竞配结果文件名称}{竞配结果文号}，
 * 取得{项目名称}（以下简称本项目）建设规模指标。
 */
@Slf4j
@Component
public class SxProjectBackgroundBuilder {

    /**
     * 构建"项目建设背景"文本
     *
     * @param projectAddress 项目所在市县区（如：陕西省咸阳市淳化县官庄镇、十里塬镇）
     * @param projectName    项目名称
     * @return 建设背景文本
     */
    public String build(String projectAddress, String projectName) {
        BidReportDictEnum dict = BidReportDictEnum.YEAR_2026;
        return String.format(
                "%s，%s印发%s%s，按照通知要求，" +
                        "新能源公司积极对接%s人民政府，双方约定在%s境内开发建设风电项目。" +
                        "%s已取得%s印发%s%s，" +
                        "取得%s（以下简称本项目）建设规模指标。",
                dict.getPublishTime(),
                dict.getPublishUnit(),
                dict.getFileName(),
                dict.getDocNo(),
                projectAddress,
                projectAddress,
                dict.getPublishTime(),
                dict.getPublishUnit(),
                dict.getFileName(),
                dict.getDocNo(),
                projectName);
    }
}