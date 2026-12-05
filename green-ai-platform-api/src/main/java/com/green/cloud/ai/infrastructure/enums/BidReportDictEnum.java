package com.green.cloud.ai.infrastructure.enums;

/**
 * 竞配报告字典（按年份区分，一年一条）
 */
public enum BidReportDictEnum {

    YEAR_2026("2026", "2026-06-11", "陕西省发展和改革委员会关于开展陕西省2026年风电光伏发电项目开发建设有关工作的通知.pdf", "陕西省发展和改革委员会", "陕发改能新能源〔2026〕799号", "陕西省发展和改革委员会关于开展陕西省2026年风电光伏发电项目开发建设有关工作的通知.pdf");

    /** 年份（作为唯一标识） */
    private final String year;
    /** 竞配报告发布时间 */
    private final String publishTime;
    /** 文件名称 */
    private final String fileName;
    /** 发布单位 */
    private final String publishUnit;
    /** 文号 */
    private final String docNo;
    /** 模板文件 */
    private final String templateFile;

    BidReportDictEnum(String year, String publishTime, String fileName,
                      String publishUnit, String docNo, String templateFile) {
        this.year = year;
        this.publishTime = publishTime;
        this.fileName = fileName;
        this.publishUnit = publishUnit;
        this.docNo = docNo;
        this.templateFile = templateFile;
    }

    /** 根据年份获取 */
    public static BidReportDictEnum getByYear(String year) {
        for (BidReportDictEnum item : values()) {
            if (item.year.equals(year)) {
                return item;
            }
        }
        return null;
    }

    public String getYear() { return year; }
    public String getPublishTime() { return publishTime; }
    public String getFileName() { return fileName; }
    public String getPublishUnit() { return publishUnit; }
    public String getDocNo() { return docNo; }
    public String getTemplateFile() { return templateFile; }
}