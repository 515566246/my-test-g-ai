package com.green.cloud.ai.service.sxreport.tian;

import com.green.cloud.utils.DeGeoCodeTDDTO;
import com.green.cloud.utils.TianDITUUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 天地图反查行政区划服务
 * <p>
 * 封装 {@link TianDITUUtils#getTianDiTuGeoCode(double, double)}，
 * 提供进程内本地缓存，避免同一坐标重复请求。
 * 缓存 key：{lng},{lat}（保留 6 位小数精度）。
 */
@Slf4j
@Service
public class TianDituQueryService {

    /** 本地缓存：key = "lng,lat"（保留 6 位），value = 天地图反查结果 */
    private final Map<String, SxTianDituResult> localCache = new ConcurrentHashMap<>(256);

    /**
     * 反查经纬度对应的省、市、区县、乡镇
     *
     * @param lng 经度
     * @param lat 纬度
     * @return 反查结果；未查到或异常时返回 null
     */
    public SxTianDituResult reverse(BigDecimal lng, BigDecimal lat) {
        if (lng == null || lat == null) {
            return null;
        }
        String cacheKey = lng.setScale(6, RoundingMode.HALF_UP).toPlainString()
                + "," + lat.setScale(6, RoundingMode.HALF_UP).toPlainString();
        SxTianDituResult cached = localCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        try {
            DeGeoCodeTDDTO tianDiTuGeoCode = TianDITUUtils.getTianDiTuGeoCode(
                    lng.doubleValue(), lat.doubleValue());
            if (tianDiTuGeoCode == null) {
                log.warn("[天地图] 反查为空 lng={}, lat={}", lng, lat);
                return null;
            }
            DeGeoCodeTDDTO.AddressComponent td = tianDiTuGeoCode.getResult().getAddressComponent();
            SxTianDituResult result = new SxTianDituResult(
                    td.getProvince(), td.getCity(), td.getCounty(), td.getTown());
            localCache.put(cacheKey, result);
            return result;
        } catch (Exception e) {
            log.warn("[天地图] 反查异常 lng={}, lat={}", lng, lat, e);
            return null;
        }
    }

    /**
     * 天地图反查结果包装类
     */
    public static class SxTianDituResult {
        /** 省 */
        public final String province;
        /** 市 */
        public final String city;
        /** 区县 */
        public final String district;
        /** 乡镇 */
        public final String town;

        public SxTianDituResult(String province, String city, String district, String town) {
            this.province = province;
            this.city = city;
            this.district = district;
            this.town = town;
        }
    }
}