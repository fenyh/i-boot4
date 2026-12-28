package com.i.boot.web.core.service.impl;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.i.boot.utils.exception.SystemBaseException;
import com.i.boot.web.core.domain.SysFileDetail;
import com.i.boot.web.core.domain.SysFilePartDetail;
import com.i.boot.web.core.dto.*;
import com.i.boot.web.core.service.SysFileDetailService;
import com.i.boot.web.core.service.SysFilePartDetailService;
import com.i.boot.web.core.utils.BeanUtils;
import com.mybatisflex.core.query.QueryChain;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.dromara.x.file.storage.core.hash.HashInfo;
import org.dromara.x.file.storage.core.platform.UpyunUssFileStorage;
import org.dromara.x.file.storage.core.upload.FilePartInfo;
import org.dromara.x.file.storage.core.upload.UploadPretreatment;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLConnection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 文件存储服务实现
 *
 * @author : hui
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "i-boot.file-upload.enabled", havingValue = "true")
public class SysFileStorageServiceImpl {

    @Resource
    private FileStorageService fileStorageService;

    @Resource
    private SysFileDetailService sysFileDetailService;

    @Resource
    private SysFilePartDetailService sysFilePartDetailService;

    @SneakyThrows
    public FileInfoOutDto uploadFile(MultipartFile multipartFile) {
        //先计算摘要
        String sha256Hex = DigestUtil.sha256Hex(multipartFile.getBytes());
        //根据摘要查库
        FileInfoBySha256InDto fileInfoBySha256InDto = new FileInfoBySha256InDto();
        fileInfoBySha256InDto.setMessageDigest(sha256Hex);
        fileInfoBySha256InDto.setOriginalFilename(multipartFile.getOriginalFilename());
        FileInfoOutDto fileInfoBySha256 = getFileInfoBySha256(fileInfoBySha256InDto);
        //库里有，直接秒传
        if (Objects.nonNull(fileInfoBySha256)) {
            log.info("单文件秒传：{}", fileInfoBySha256);
            return fileInfoBySha256;
        }
        //库里没有，在上传
        UploadPretreatment uploadPretreatment = fileStorageService.of(multipartFile)
                .setHashCalculatorSha256();
        FileInfo uploaded = uploadPretreatment.upload();
        FileInfoOutDto fileInfoOutDto = BeanUtils.toBean(uploaded, FileInfoOutDto.class);
        if (Objects.nonNull(uploaded.getHashInfo())) {
            fileInfoOutDto.setHashInfo(uploaded.getHashInfo().getSha256());
        }
        return fileInfoOutDto;
    }

    public UploadPartFileInitOutDto uploadPartFileInit(UploadPartFileInitInDto dto) {
        //手动分片上传-初始化
        String fileNme = UUID.randomUUID().toString().replace("-", "");
        String fileExtName = FileNameUtil.extName(dto.getOriginalFilename());
        String contentType = URLConnection.guessContentTypeFromName(StrUtil.format(".{}", fileExtName));
        FileInfo fileInfo = fileStorageService.initiateMultipartUpload()
                .setContentType(contentType)
                .setOriginalFilename(dto.getOriginalFilename())
                .setSaveFilename(StrUtil.format("{}.{}", fileNme, fileExtName))
                .putMetadata(fileStorageService.getFileStorage() instanceof UpyunUssFileStorage
                        , "X-Upyun-Multi-Part-Size", String.valueOf(5 * 1024 * 1024))// 设置 Metadata，不需要可以不写
                .init();
        //需要将fileInfo入库，之后要上传分片和合并分片需要用上
        UploadPartFileInitOutDto uploadPartFileInitOutDto = new UploadPartFileInitOutDto();
        uploadPartFileInitOutDto.setId(Convert.toLong(fileInfo.getId()));
        return uploadPartFileInitOutDto;
    }

    @SneakyThrows
    public FilePartInfo uploadPartFile(UploadPartFileInDto dto, MultipartFile multipartFile) {
        SysFileDetail sysFileDetail = sysFileDetailService.getById(dto.getId());
        if (Objects.isNull(sysFileDetail)) {
            throw new SystemBaseException("请先初始化分片信息");
        }
        //先根据Hash查询库里是否存在，存在则不用在上传
        //先计算摘要
        String sha256Hex = DigestUtil.sha256Hex(multipartFile.getBytes());
        SysFilePartDetail one = QueryChain.of(SysFilePartDetail.class)
                .from(SysFilePartDetail.class)
                .eq(SysFilePartDetail::getHashInfo, sha256Hex)
                .one();
        //库里有，复制一份副本，直接秒传
        if (Objects.nonNull(one)) {
            one.setId(null);
            one.setUploadId(sysFileDetail.getUploadId());
            one.setCreateTime(null);
            one.setPartNumber(dto.getPartNumber());
            sysFilePartDetailService.save(one);
            log.info("分片秒传：{}", one);
            return BeanUtils.toBean(one, FilePartInfo.class);
        }

        FileInfo fileInfo = BeanUtils.toBean(sysFileDetail, FileInfo.class);

        if (StrUtil.isNotEmpty(sysFileDetail.getHashInfo())) {
            HashInfo hashInfo = new HashInfo();
            hashInfo.put("sha-256", sysFileDetail.getHashInfo());
            fileInfo.setHashInfo(hashInfo);
        }
        fileInfo.setId(Convert.toStr(sysFileDetail.getId()));
        return fileStorageService.uploadPart(fileInfo,
                        dto.getPartNumber(), multipartFile.getInputStream(),
                        multipartFile.getSize())
                .setHashCalculatorSha256().upload();
    }

    public FileInfoOutDto uploadPartFileComplete(UploadPartFileInitOutDto dto) {
        SysFileDetail sysFileDetail = sysFileDetailService.getById(dto.getId());
        if (Objects.isNull(sysFileDetail)) {
            throw new SystemBaseException("请先初始化分片信息");
        }
        FileInfo fileInfo = BeanUtils.toBean(sysFileDetail, FileInfo.class);
        if (StrUtil.isNotEmpty(sysFileDetail.getHashInfo())) {
            HashInfo hashInfo = new HashInfo();
            hashInfo.put("sha-256", sysFileDetail.getHashInfo());
            fileInfo.setHashInfo(hashInfo);
        } else {
            List<SysFilePartDetail> list = QueryChain.of(SysFilePartDetail.class)
                    .select(SysFilePartDetail::getHashInfo,
                            SysFilePartDetail::getPartNumber,
                            SysFilePartDetail::getPartSize)
                    .from(SysFilePartDetail.class)
                    .eq(SysFilePartDetail::getUploadId, sysFileDetail.getUploadId())
                    .orderBy(SysFilePartDetail::getPartNumber, false).list();
            String result = list.stream()
                    .map(SysFilePartDetail::getHashInfo)
                    .collect(Collectors.joining());
            String sha256Hex = DigestUtil.sha256Hex(result);
            HashInfo hashInfo = new HashInfo();
            hashInfo.put("sha-256", sha256Hex);
            //计算大小
            long size = list.stream()
                    .mapToLong(SysFilePartDetail::getPartSize)
                    .sum();
            fileInfo.setSize(size);
            fileInfo.setHashInfo(hashInfo);
        }
        fileInfo.setId(Convert.toStr(sysFileDetail.getId()));
        FileInfo completed = fileStorageService.completeMultipartUpload(fileInfo)
                .complete();
        FileInfoOutDto fileInfoOutDto = BeanUtils.toBean(completed, FileInfoOutDto.class);
        if (Objects.nonNull(completed.getHashInfo())) {
            fileInfoOutDto.setHashInfo(completed.getHashInfo().getSha256());
        }
        return fileInfoOutDto;
    }

    public FileInfoOutDto getFileInfoBySha256(FileInfoBySha256InDto dto) {
        SysFileDetail one = QueryChain.of(SysFileDetail.class)
                .from(SysFileDetail.class)
                .eq(SysFileDetail::getHashInfo, dto.getMessageDigest())
                .one();
        //存储相同的则直接返回
        if (Objects.nonNull(one) && dto.getOriginalFilename().equals(one.getOriginalFilename())) {
            FileInfoOutDto fileInfoOutDto = BeanUtils.toBean(one, FileInfoOutDto.class);
            fileInfoOutDto.setId(Convert.toStr(one.getId()));
            return fileInfoOutDto;
        }
        //存在相同的摘要，但是原始文件名称不同，其他信息相同，如无需重复上传
        //只需要插入一条新的记录即可
        if (Objects.nonNull(one)) {
            SysFileDetail sysFileDetail = BeanUtils.toBean(one, SysFileDetail.class);
            sysFileDetail.setId(null);
            sysFileDetail.setCreateTime(null);
            sysFileDetail.setOriginalFilename(dto.getOriginalFilename());
            sysFileDetailService.save(sysFileDetail);
            FileInfoOutDto fileInfoOutDto = BeanUtils.toBean(sysFileDetail, FileInfoOutDto.class);
            fileInfoOutDto.setId(Convert.toStr(sysFileDetail.getId()));
            return fileInfoOutDto;
        }
        return null;
    }
}
