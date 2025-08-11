package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.allUtils.utils.SecurityUtils;
import com.future.allUtils.utils.UploadUtils;
import com.future.domain.MediaResource;
import com.future.domain.vo.MediaResourceVO;
import com.future.mapper.MediaResourceMapper;
import com.future.service.MediaResourceService;
import io.minio.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class MediaResourceServiceImpl extends ServiceImpl<MediaResourceMapper, MediaResource> implements MediaResourceService {

    @Autowired
    private UploadUtils uploadUtils;

    @Autowired
    private MinioClient minioClient;


    //TODO 大文件上传 + 异常处理
    @Override
    @Transactional
    public MediaResourceVO uploadMedia(MultipartFile file, String title,  int type) {
        Long uploaderId= SecurityUtils.getCurrentUserId();
        // 1. 上传到MinIO
        String filePath = uploadUtils.uploadFile(file, type);
        if (filePath == null || filePath.startsWith("参数传递错误") || filePath.startsWith("文件是空的")) {
            throw new RuntimeException("上传失败: " + filePath);
        }
        
        // 2. 保存到数据库
        MediaResource media = new MediaResource();
        media.setTitle(title);
        media.setFileName(file.getOriginalFilename());
        media.setFilePath(filePath);
        media.setFileType(type == 1 ? "图片" : "视频");
        media.setFileSize(file.getSize());
        media.setUploaderId(uploaderId);
        media.setIsApproved(0); // 默认未审核
        media.setDownloadCount(0);
        media.setCreatedAt(new Date());
        
        this.save(media);
        
        // 3. 返回VO对象
        return convertToVO(media);
    }

    @Override
    @Transactional
    public boolean deleteMedia(Long id) {
        // 1. 获取媒体信息
        MediaResource media = this.getById(id);
        if (media == null) return false;
        
        // 2. 从MinIO删除文件
        String bucketName = media.getFileType().equals("图片") ? "picture" : "video";
        String objectName = media.getFilePath().substring(media.getFilePath().lastIndexOf("/") + 1);
        
        try {
            minioClient.removeObject(
                RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("MinIO删除失败", e);
        }
        
        // 3. 从数据库删除记录
        return this.removeById(id);
    }

    @Override
    public MediaResourceVO getMediaInfo(Long id) {
        MediaResource media = this.getById(id);
        if (media == null) return null;
        return convertToVO(media);
    }

    @Override
    public List<MediaResourceVO> listByType(String fileType) {
        QueryWrapper<MediaResource> wrapper = new QueryWrapper<>();
        wrapper.eq("file_type", fileType);
        return convertToVOList(this.list(wrapper));
    }

    @Override
    public List<MediaResourceVO> listByUser(Long userId) {
        QueryWrapper<MediaResource> wrapper = new QueryWrapper<>();
        wrapper.eq("uploader_id", userId);
        return convertToVOList(this.list(wrapper));
    }

    @Override
    public byte[] downloadMedia(Long id) {
        // 1. 获取媒体信息
        MediaResource media = this.getById(id);
        if (media == null) return null;
        
        // 2. 更新下载次数
        media.setDownloadCount(media.getDownloadCount() + 1);
        this.updateById(media);
        
        // 3. 从MinIO下载文件
        String bucketName = media.getFileType().equals("图片") ? "picture" : "video";
        String objectName = media.getFilePath().substring(media.getFilePath().lastIndexOf("/") + 1);
        
        try (InputStream stream = minioClient.getObject(
            GetObjectArgs.builder()
                .bucket(bucketName)
                .object(objectName)
                .build()
        )) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            int nRead;
            byte[] data = new byte[1024];
            while ((nRead = stream.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            buffer.flush();
            return buffer.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("下载失败", e);
        }
    }

    @Override
    public boolean approveMedia(Long id) {
        MediaResource media = this.getById(id);
        if (media == null) return false;
        
        media.setIsApproved(1);
        return this.updateById(media);
    }

    private MediaResourceVO convertToVO(MediaResource media) {
        MediaResourceVO vo = new MediaResourceVO();
        BeanUtils.copyProperties(media, vo);
        return vo;
    }

    private List<MediaResourceVO> convertToVOList(List<MediaResource> mediaList) {
        List<MediaResourceVO> voList = new ArrayList<>();
        for (MediaResource media : mediaList) {
            voList.add(convertToVO(media));
        }
        return voList;
    }
}