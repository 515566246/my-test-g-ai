package com.green.cloud.det.service;

public class ServerPathConstant {
    /**
     * 基础项目路径
     */
    public static final String REMOTE_BASE_TEMPLATE = "/data/user/huadian/%s";
    /**
     * 基础项目路径进度路径 带 type 信息
     */
    public static final String REMOTE_TYPE_TEMPLATE = "/data/user/huadian/%s/process/%s/las";
    /**
     * 项目原始地形数据路径
     */
    public static final String REMOTE_ORIGIN_TEMPLATE = "/data/user/huadian/%s/origin/las";
    /**
     * 项目完工数据数据路径
     */
    public static final String REMOTE_FINISH_TEMPLATE = "/data/user/huadian/%s/finish/las";

}
