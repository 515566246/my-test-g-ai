package com.green.cloud.ai.controller;

import cn.hutool.core.util.StrUtil;
import com.green.cloud.ai.api.dto.req.GeologyInfoFileAddReqDTO;
import com.green.cloud.ai.api.dto.req.GeologyTowerImageDTO;
import com.green.cloud.ai.api.dto.resp.GeologyFileTypeTagVO;
import com.green.cloud.ai.api.dto.resp.GeologyInfoGroupRespDTO;
import com.green.cloud.ai.enums.geography.GeologyFileTypeTagEnum;
import com.green.cloud.ai.infrastructure.RouteConstant;
import com.green.cloud.ai.service.AiProjectGeologyInfoFileService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AI项目地质资料管理（地形信息/测风信息/环保数据/水保数据/核查信息板块）
 */
@Api(tags = "AI项目地质资料管理")
@RestController
@RequestMapping(RouteConstant.API_PREFIX +"/api/aiProjectGeologyInfo")
public class AiProjectGeologyInfoFileController {

    @Resource
    private AiProjectGeologyInfoFileService geologyInfoFileService;

    @GetMapping("/listFileTypeTags")
    @ApiOperation("查询文件类型标签列表(5个固定标签)")
    public CommonResult<List<GeologyFileTypeTagVO>> listFileTypeTags(
            @RequestParam(value = "dataCategory", required = false) String dataCategory) {
        List<GeologyFileTypeTagVO> result = Arrays.stream(GeologyFileTypeTagEnum.values())
                .filter(item -> StrUtil.isBlank(dataCategory) || item.getDataCategory().getCategory().equals(dataCategory))
                .map(item -> {
                    GeologyFileTypeTagVO vo = new GeologyFileTypeTagVO();
                    vo.setTag(item.getTag());
                    vo.setDesc(item.getDesc());
                    vo.setDataCategory(item.getDataCategory().getCategory());
                    return vo;
                })
                .collect(Collectors.toList());
        return CommonResult.success(result);
    }

    @PostMapping("/addItem")
    @ApiOperation("添加条目 地勘、地形类文件传needParse=true, 落库后进入待解析状态")
    public CommonResult<Long> addItem(@Valid @RequestBody GeologyInfoFileAddReqDTO reqDTO) {
        return CommonResult.success(geologyInfoFileService.addItem(reqDTO));
    }

    @GetMapping("/listGroupedByProject")
    @ApiOperation("按项目查询全部板块(5个板块固定顺序, 空板块返回空列表)")
    public CommonResult<List<GeologyInfoGroupRespDTO>> listGroupedByProject(@RequestParam("aiProjectId") Long aiProjectId) {
        return CommonResult.success(geologyInfoFileService.listGroupedByProject(aiProjectId));
    }

    @DeleteMapping("/delete")
    @ApiOperation("删除条目(逻辑删除, 测风塔文件会级联删除其图片)")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        geologyInfoFileService.deleteItem(id);
        return CommonResult.success(true);
    }

    @PostMapping("/addTowerImages")
    @ApiOperation("为已有测风塔文件追加图片(一塔可对应一张或多张图片)")
    public CommonResult<Boolean> addTowerImages(@RequestParam("towerFileId") Long towerFileId,
                                                @RequestBody @Valid List<GeologyTowerImageDTO> imageList) {
        geologyInfoFileService.addTowerImages(towerFileId, imageList);
        return CommonResult.success(true);
    }

    @PostMapping("/startParse")
    @ApiOperation("触发解析(首次解析/失败重试), 状态置PARSING")
    @PermitAll
    public CommonResult<Boolean> startParse(@RequestParam("id") Long id) {
        geologyInfoFileService.startParse(id);
        return CommonResult.success(true);
    }

    @PostMapping("/updateFilePath")
    @ApiOperation("根据条目ID更新文件存储路径")
    public CommonResult<Boolean> updateFilePath(@RequestParam("id") Long id,
                                                @RequestParam("filePath") String filePath) {
        geologyInfoFileService.updateFilePath(id, filePath);
        return CommonResult.success(true);
    }
}
