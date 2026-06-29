package com.green.cloud.det.service.constructiondata.impl;

import lombok.Data;

import java.util.List;

@Data
public class RoadCenterLineDTO {

    private String type;

    private String name;

    private List<PointDTO> coordinates;

    @Data
    public static class PointDTO {

        private Double lng;

        private Double lat;

        private Double alt;
    }
}
