package com.green.cloud.ai.api.dto.req.thrid;

import lombok.Data;
import java.util.List;

/**
 * 新闻政策文件记录 DTO
 */
@Data
public class NewsPolicyRecordDTO {
    private String last_modified_time;
    private String create_time;
    private String bumenxuanze_id;
    private Integer process_instance_state;
    private String wenjianmingcheng;
    private List<Attachment> fujianshangchuan;
    private String fawenriqi;
    private String modified_name;
    private String create_by;
    private List<DeptSelect> bumenxuanze;
    private String wenjianleixing;
    private String bumenxuanze_name;
    private String process_instance_id;
    private String modified_by;
    private String fawendanwei;
    private String id;
    private Integer mark;
    private String create_name;

    @Data
    public static class Attachment {
        private String name;
        private Long size;
        private Integer progressPercent;
        private String url;
        private String id;
        private String previewUrl;
    }

    @Data
    public static class DeptSelect {
        private String id;
        private String name;
        private String label;
        private String value;
    }
}