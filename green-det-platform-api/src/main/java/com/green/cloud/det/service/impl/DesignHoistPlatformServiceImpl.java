package com.green.cloud.det.service.impl;

import com.green.cloud.det.api.dto.req.DesignHoistPlatformCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignHoistPlatformUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignHoistPlatformRespDTO;
import com.green.cloud.det.convert.DesignHoistPlatformConvert;
import com.green.cloud.det.entity.DesignHoistPlatformEntity;
import com.green.cloud.det.mapper.DesignHoistPlatformMapper;
import com.green.cloud.det.service.DesignHoistPlatformService;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 吊装平台服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DesignHoistPlatformServiceImpl implements DesignHoistPlatformService {

    private final DesignHoistPlatformMapper designHoistPlatformMapper;

    @Override
    public Long createDesignHoistPlatform(DesignHoistPlatformCreateReqDTO createReqDTO) {
        DesignHoistPlatformEntity entity = DesignHoistPlatformConvert.INSTANCE.convert(createReqDTO);
        designHoistPlatformMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateDesignHoistPlatform(DesignHoistPlatformUpdateReqDTO updateReqDTO) {
        DesignHoistPlatformEntity entity = DesignHoistPlatformConvert.INSTANCE.convert(updateReqDTO);
        designHoistPlatformMapper.updateById(entity);
    }

    @Override
    public void deleteDesignHoistPlatform(Long id) {
        designHoistPlatformMapper.deleteById(id);
    }

    @Override
    public DesignHoistPlatformRespDTO getDesignHoistPlatform(Long id) {
        DesignHoistPlatformEntity entity = designHoistPlatformMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return DesignHoistPlatformConvert.INSTANCE.convert(entity);
    }

    @Override
    public List<DesignHoistPlatformRespDTO> getDesignHoistPlatformListByProjectId(Long projectId) {
        List<DesignHoistPlatformEntity> list = designHoistPlatformMapper.selectList(
                new LambdaQueryWrapperX<DesignHoistPlatformEntity>()
                        .eq(DesignHoistPlatformEntity::getProjectId, projectId)
                        .orderByDesc(DesignHoistPlatformEntity::getCreateTime)
        );
        return DesignHoistPlatformConvert.INSTANCE.convertList(list);
    }

}
