package com.green.cloud.ai.api.dto.req.thrid;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * BI 配置信息响应内部业务数据 DTO
 */
@Data
public class BiConfigInfoRespDTO {

    // 对应 "prePlan_capacityCount"
    @JsonProperty("prePlan_capacityCount")
    private List<CapacityCount> prePlanCapacityCount;

    // 对应 "prePlan_sswzb"
    @JsonProperty("prePlan_sswzb")
    private List<Sswzb> prePlanSswzb;

    // 对应 "projectBuild_ytcrlxxcx"
    @JsonProperty("projectBuild_ytcrlxxcx")
    private List<Ytcrlxxcx> projectBuildYtcrlxxcx;


    @Data
    public static class CapacityCount {
        private Double hzgf;
        private Double hzfd;
        private Double tzjcgf;
        private Double jszh;
        private Double tzjcfd;
        private Double jscx;
        private Double tzjccx;
        private Double hzzh;
        private Double rate;
        private Double jsfd;
        private Double hzcx;
        private Double tzjczh;
        private Double jsgf;
    }

    @Data
    public static class Sswzb {
        private Double qudejiansheguimozhibiaowankw;
        private String shisiwufanwei_start;
        private String shisiwufanwei_end;
        private String last_modified_time;
        private Double guangfuwankw;
        private String create_time;
        private Double completerate;
        private Double tczjrlwk;
        private Integer process_instance_state;
        private Double huyongwankw;
        private Double wanchenghezhunbeianwankw;
        private String modified_name;
        private String create_by;
        private Double huodianwankw;
        private String process_instance_id;
        private String modified_by;
        private Double fengdianwankw;
        private Double xztczjrlwk;
        private String jiezhiriqi;
        private String id;
        private Double xzglzjrlwk;
        private Double zhuangjimubiaowankw;
        private Integer mark;
        private String create_name;
    }

    @Data
    public static class Ytcrlxxcx {
        private Double yitouchan_fengdian_total;
        private Double total;
        private Double yitouchan_huodian_total;
        private Double yitouchan_guangfu_total;
    }
}