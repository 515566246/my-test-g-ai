package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.ai.AiProjectFilePageReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectFileSaveReqVO;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.AiProjectFile;
import com.green.cloud.ai.mapper.AiProjectFileMapper;
import com.green.cloud.ai.service.AiProjectFileService;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *  服务实现类
 */
@Slf4j
@Service
public class AiProjectFileServiceImpl extends ServiceImpl<AiProjectFileMapper, AiProjectFile> implements AiProjectFileService {


    @Autowired
    private AiProjectService aiProjectService;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAiProjectFile(AiProjectFile entity) {
        // TODO 可在此处补充业务校验（例如唯一性检查）
        baseMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateAiProjectFile(AiProjectFile entity) {
        baseMapper.updateById(entity);
    }

    @Override
    public void deleteAiProjectFile(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public AiProjectFile getAiProjectFile(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public PageResult<AiProjectFileRespDTO> getAiProjectFilePage(AiProjectFilePageReqVO pageQuery) {
        LambdaQueryWrapperX<AiProjectFile> queryWrapper = new LambdaQueryWrapperX<>();
        // 动态查询条件...


        queryWrapper.eqIfPresent(AiProjectFile::getId, pageQuery.getId());
        queryWrapper.eqIfPresent(AiProjectFile::getFirstBusinessTitle, pageQuery.getProjectStage());
        queryWrapper.eqIfPresent(AiProjectFile::getSecondaryBusinessTitle, pageQuery.getSecondaryBusinessTitle());
        queryWrapper.eqIfPresent(AiProjectFile::getFileTypeTag, pageQuery.getFileTypeTag());
        queryWrapper.eqIfPresent(AiProjectFile::getIsRequiredUpload, pageQuery.getIsRequiredUpload());
        queryWrapper.eqIfPresent(AiProjectFile::getUploaderName, pageQuery.getUploaderName());
        queryWrapper.eqIfPresent(AiProjectFile::getAssignedUploaderId, pageQuery.getAssignedUploaderId());
        queryWrapper.eqIfPresent(AiProjectFile::getAssignedUploaderName, pageQuery.getAssignedUploaderName());
        queryWrapper.eqIfPresent(AiProjectFile::getAssignedUploadTime, pageQuery.getAssignedUploadTime());
        queryWrapper.eqIfPresent(AiProjectFile::getRecognitionContent, pageQuery.getRecognitionContent());
        queryWrapper.eqIfPresent(AiProjectFile::getNotes, pageQuery.getNotes());


        PageResult<AiProjectFile> selectPageResult = baseMapper.selectPage(pageQuery, queryWrapper);


        PageResult<AiProjectFileRespDTO> pageResult = new PageResult<>();
        pageResult.setList(BeanUtil.copyToList(selectPageResult.getList(), AiProjectFileRespDTO.class));
        pageResult.setTotal(selectPageResult.getTotal());
        pageResult.setPageNo(selectPageResult.getPageNo());
        pageResult.setPageSize(selectPageResult.getPageSize());
        return pageResult;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long createAiProjectFile(AiProjectFileSaveReqVO createReqVO) {
        validateFileTypeTagUnique(createReqVO.getAiProjectId(), createReqVO.getFirstBusinessTitle(), createReqVO.getFileTypeTag(), null);

        AiProjectFile entity = BeanUtil.copyProperties(createReqVO, AiProjectFile.class);
        // 默认值设置
        if (entity.getIsVisible() == null) {
            entity.setIsVisible(true);
        }
        baseMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateAiProjectFile(AiProjectFileSaveReqVO updateReqVO) {
        validateFileTypeTagUnique(updateReqVO.getAiProjectId(), updateReqVO.getFirstBusinessTitle(), updateReqVO.getFileTypeTag(), updateReqVO.getId());

        AiProjectFile entity = BeanUtil.copyProperties(updateReqVO, AiProjectFile.class);
        baseMapper.updateById(entity);
    }

    @Override
    public List<AiProjectFileRespDTO> getListByProjectIdAndStage(Long aiProjectId, String projectStage) {
        LambdaQueryWrapperX<AiProjectFile> wrapper = new LambdaQueryWrapperX<>();
        wrapper.eq(AiProjectFile::getAiProjectId, aiProjectId);
        wrapper.eqIfPresent(AiProjectFile::getFirstBusinessTitle, projectStage);
        // 可以根据需要按 is_visible 过滤 / 用户移除文件类型，不删除文件，只隐藏
         wrapper.eqIfPresent(AiProjectFile::getIsVisible, true);
        wrapper.orderByDesc(AiProjectFile::getCreateTime);

        List<AiProjectFile> list = baseMapper.selectList(wrapper);
        return BeanUtil.copyToList(list, AiProjectFileRespDTO.class);
    }


    /**
     * 校验文件类型标签在指定项目和阶段下的唯一性
     */
    private void validateFileTypeTagUnique(Long aiProjectId, String projectStage, String fileTypeTag, Long currentId) {
        Long count = baseMapper.selectCount(Wrappers.lambdaQuery(AiProjectFile.class)
                .eq(AiProjectFile::getAiProjectId, aiProjectId)
                .eq(AiProjectFile::getFirstBusinessTitle, projectStage)
                .eq(AiProjectFile::getFileTypeTag, fileTypeTag)
                // 如果是修改操作，排除掉当前正在修改的记录本身
                .ne(currentId != null, AiProjectFile::getId, currentId)
        );
        if (count > 0) {
            throw new IllegalStateException(String.format("项目ID[%s]下的阶段[%s]已存在文件类型[%s]，请勿重复添加", aiProjectId, projectStage, fileTypeTag));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> createAiProjectFileBatch(List<AiProjectFileSaveReqVO> createReqList) {
        if (createReqList == null || createReqList.isEmpty()) {
            return new java.util.ArrayList<>();
        }

        List<Long> ids = new java.util.ArrayList<>();
        for (AiProjectFileSaveReqVO createReqVO : createReqList) {
            // 1. 唯一性校验
            validateFileTypeTagUnique(createReqVO.getAiProjectId(), createReqVO.getFirstBusinessTitle(), createReqVO.getFileTypeTag(), null);

            // 2. 对象转换
            AiProjectFile entity = BeanUtil.copyProperties(createReqVO, AiProjectFile.class);

            // 3. 默认值设置
            if (entity.getIsVisible() == null) {
                entity.setIsVisible(true);
            }

            // 4. 插入数据库
            baseMapper.insert(entity);
            ids.add(entity.getId());
        }
        return ids;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAiProjectFileBatch(List<AiProjectFileSaveReqVO> updateReqList) {
        if (updateReqList == null || updateReqList.isEmpty()) {
            return;
        }

        for (AiProjectFileSaveReqVO updateReqVO : updateReqList) {
            // 0. 基础校验：修改必须包含ID
            if (updateReqVO.getId() == null) {
                throw new ServiceException(400,"批量修改失败：数据 ID 不能为空");
            }

            // 1. 唯一性校验 (排除当前ID)
            validateFileTypeTagUnique(updateReqVO.getAiProjectId(), updateReqVO.getFirstBusinessTitle(), updateReqVO.getFileTypeTag(), updateReqVO.getId());

            // 2. 对象转换
            AiProjectFile entity = BeanUtil.copyProperties(updateReqVO, AiProjectFile.class);

            // 3. 更新数据库
            baseMapper.updateById(entity);
        }
    }

}