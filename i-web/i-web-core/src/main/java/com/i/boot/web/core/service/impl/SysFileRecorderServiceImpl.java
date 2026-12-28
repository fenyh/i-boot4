package com.i.boot.web.core.service.impl;

import cn.hutool.core.convert.Convert;
import com.i.boot.utils.valided.CheckUtil;
import com.i.boot.web.core.domain.SysFileDetail;
import com.i.boot.web.core.domain.SysFilePartDetail;
import com.i.boot.web.core.service.SysFileDetailService;
import com.i.boot.web.core.service.SysFilePartDetailService;
import com.i.boot.web.core.utils.BeanUtils;
import com.mybatisflex.core.update.UpdateChain;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.recorder.FileRecorder;
import org.dromara.x.file.storage.core.upload.FilePartInfo;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 文件记录器实现，实现 FileRecorder 接口
 * 用于 x-file-storage 库持久化文件元数据
 *
 * @author : hui
 */
@Slf4j
@Service
public class SysFileRecorderServiceImpl implements FileRecorder {

    @Resource
    private SysFileDetailService sysFileDetailService;

    @Resource
    private SysFilePartDetailService sysFilePartDetailService;

    @Override
    public boolean save(FileInfo fileInfo) {
        log.debug("save:{}", fileInfo);
        SysFileDetail bean = BeanUtils.toBean(fileInfo, SysFileDetail.class);
        CheckUtil.isNullThrow(bean).throwMessage("文件上传失败");
        if (Objects.nonNull(fileInfo.getHashInfo())) {
            bean.setHashInfo(fileInfo.getHashInfo().getSha256());
        }
        boolean saved = sysFileDetailService.save(bean);
        fileInfo.setId(Convert.toStr(bean.getId()));
        return saved;
    }

    @Override
    public void update(FileInfo fileInfo) {
        log.debug("update:{}", fileInfo);
        SysFileDetail bean = BeanUtils.toBean(fileInfo, SysFileDetail.class);
        CheckUtil.isNullThrow(bean).throwMessage("文件更新失败");
        if (Objects.nonNull(fileInfo.getHashInfo())) {
            bean.setHashInfo(fileInfo.getHashInfo().getSha256());
        }
        bean.setId(Convert.toLong(fileInfo.getId()));
        sysFileDetailService.updateById(bean);
    }

    @Override
    public FileInfo getByUrl(String url) {
        log.debug("getByUrl:{}", url);
        return null;
    }

    @Override
    public boolean delete(String url) {
        log.debug("delete:{}", url);
        return false;
    }

    @Override
    public void saveFilePart(FilePartInfo filePartInfo) {
        log.debug("saveFilePart:{}", filePartInfo);
        SysFilePartDetail bean = BeanUtils.toBean(filePartInfo, SysFilePartDetail.class);
        if (Objects.nonNull(filePartInfo.getHashInfo())) {
            bean.setHashInfo(filePartInfo.getHashInfo().getSha256());
        }
        sysFilePartDetailService.save(bean);
        filePartInfo.setId(Convert.toStr(bean.getId()));
    }

    @Override
    public void deleteFilePartByUploadId(String uploadId) {
        boolean remove = UpdateChain.of(SysFilePartDetail.class)
                .from(SysFilePartDetail.class)
                .eq(SysFilePartDetail::getUploadId, uploadId)
                .remove();
        log.debug("deleteFilePartByUploadId:{}:{}", uploadId, remove);
    }
}
