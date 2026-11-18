package com.green.cloud.ai.service;

import java.util.Map;

/**
 * @author: leigao
 * @Date: 2026/11/12
 * @Description:
 */
public interface HomeDataService {

    Map<String, Object> getAllDataGrouped();

    void syncData(String dataType, Object dataObj);
}
