package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.allUtils.utils.SecurityUtils;
import com.future.allUtils.utils.UploadUtils;
import com.future.domain.DTO.MediaResourceDTO;
import com.future.domain.MediaResource;
import com.future.domain.vo.MediaResourceVO;
import com.future.exception.ServiceException;
import com.future.domain.Result;
import com.future.mapper.MediaResourceMapper;
import com.future.service.MediaResourceService;
import io.minio.*;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;


@Slf4j
@Service
public class MediaResourceServiceImpl extends ServiceImpl<MediaResourceMapper, MediaResource> implements MediaResourceService {
    @Autowired
    private UploadUtils uploadUtils;
    @Autowired
    private MinioClient minioClient;
    @Autowired
    private MediaResourceMapper mediaResourceMapper;

    // 异常处理方法
    private void handleUploadException(Exception e, String bucketName, String objectName) {
        // 1. 记录原始异常

        log.error("文件上传失败: {}", e.getMessage());
        // 2. 尝试清理已上传的部分
        if (objectName != null) {
            try {
                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(bucketName)
                                .object(objectName)
                                .build()
                );
                log.info("已清理未完成的上传: {}", objectName);
            } catch (Exception cleanupEx) {
                log.error("清理上传文件失败: {}", cleanupEx.getMessage());
            }
        }

        // 3. 转换特定异常类型
        if (e instanceof InsufficientDataException) {
            throw new ServiceException("上传数据不完整，请重试");
        } else if (e instanceof ErrorResponseException) {
            ErrorResponseException ere = (ErrorResponseException) e;
            switch (ere.errorResponse().code()) {
                case "EntityTooLarge":
                    throw new ServiceException("文件大小超过限制");
                case "AccessDenied":
                    throw new ServiceException("存储桶访问权限不足");
                default:
                    throw new ServiceException("存储服务错误: " + ere.getMessage());
            }
        } else if (e instanceof IOException) {
            throw new ServiceException("文件读取失败: " + e.getMessage());
        }
    }

    // 辅助方法：获取文件扩展名
    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf('.') == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }

    // 辅助方法：生成唯一对象名
    private String generateObjectName(String extension) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return StringUtils.isNotBlank(extension) ?
                uuid + "." + extension.toLowerCase() :
                uuid;
    }

    //只存minio作为预览
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result uploadMedia(MultipartFile file,int type) {
        if (file.isEmpty()){
            return Result.fail("请选择文件");
        }
        if (type != 1 && type != 2){
            return Result.fail("请选择正确的文件类型");
        }

        Long uploaderId = SecurityUtils.getCurrentUserId();
        String bucketName = type == 1 ? "picture" : "video";
        String originalFilename = file.getOriginalFilename();
        String filePath = null;
        String objectName = null;

        try {
            // 1. 准备上传参数
            String fileExtension = getFileExtension(originalFilename);
            objectName = generateObjectName(fileExtension);

            // 2. 使用 putObject 进行上传（SDK 内部自动处理分片）
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            // 3. 构建访问路径
            filePath = "http://47.110.147.12:19000/" + bucketName + "/" + objectName;

            // 4.
            MediaResource media = new MediaResource();
            media.setFileName(originalFilename);
            media.setFilePath(filePath);
            media.setFileType(type == 1 ? "图片" : "视频");
            media.setFileSize(file.getSize());
            media.setUploaderId(uploaderId);
            media.setIsApproved(0);
            media.setDownloadCount(0);
            media.setCreatedAt(new Date());


            return Result.ok(convertToVO(media));

        } catch (Exception e) {
            // 统一异常处理
            handleUploadException(e, bucketName, objectName);
            throw new ServiceException("文件上传失败: " + e.getMessage());
        }
    }



    @Override
    public Result deleteMinioMedia(String fileType,String filePath) {

        //  从MinIO删除文件
        String bucketName = fileType.equals("图片") ? "picture" : "video";
        String objectName = filePath.substring(filePath.lastIndexOf("/") + 1);

        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
        } catch (Exception e) {
            throw new ServiceException("MinIO删除失败: " + e.getMessage(), e);
        }

        return Result.ok();
    }

    //TODO 视频图片文件插入数据库 类似于发布文章的逻辑
    /**
     * 上传媒体资源信息到数据库（完整发布逻辑）
     * 前提：文件已通过 uploadMedia 方法上传至 MinIO，且返回的 filePath 有效
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result uploadTODB(MediaResourceDTO mediaResourceDTO) {
        // 1. 参数校验
        if (mediaResourceDTO == null) {
            throw new ServiceException("参数不能为空");
        }
        if (StringUtils.isBlank(mediaResourceDTO.getTitle())) {
            throw new ServiceException("资源名称不能为空");
        }
        if (StringUtils.isBlank(mediaResourceDTO.getFilePath())) {
            throw new ServiceException("文件路径不能为空，请先上传文件");
        }
        if (mediaResourceDTO.getFileType() == null) {
            throw new ServiceException("文件类型不能为空");
        }

        // 2. 获取当前登录用户ID（上传者）
        Long uploaderId = SecurityUtils.getCurrentUserId();
        if (uploaderId == null) {
            throw new ServiceException("未获取到当前用户信息，请登录");
        }

        // 3. 构建 MediaResource 实体（复制DTO属性并补充默认值）
        MediaResource mediaResource = new MediaResource();
        BeanUtils.copyProperties(mediaResourceDTO, mediaResource);

        // 补充必要字段
        mediaResource.setUploaderId(uploaderId);
        mediaResource.setIsApproved(0); // 默认未审核
        mediaResource.setDownloadCount(0);
        mediaResource.setViews(0L); // 初始浏览量为0
        mediaResource.setLikeCount(0L); // 初始点赞数为0
        mediaResource.setCollectionCount(0L); // 初始收藏数为0
        mediaResource.setCreatedAt(new Date()); // 发布时间为当前时间

        // 4. 验证文件路径合法性（检查MinIO中是否存在该文件）
        try {
            String bucketName = mediaResourceDTO.getFileType().equals("图片") ? "picture" : "video";
            String objectName = mediaResourceDTO.getFilePath().substring(mediaResourceDTO.getFilePath().lastIndexOf("/") + 1);

            // 检查文件是否存在于MinIO
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
        } catch (Exception e) {
            log.error("文件不存在或验证失败: {}", e.getMessage());
            throw new ServiceException("文件不存在，请重新上传");
        }

        // 5. 存入数据库
        boolean saveSuccess = this.save(mediaResource);
        if (!saveSuccess) {
            throw new ServiceException("数据库存储失败");
        }

        return Result.ok(convertToVO(mediaResource));
    }

    @Override
    @Transactional
    public Result deleteMedia(Long id) {
        // 1. 获取媒体信息
        MediaResource media = this.getById(id);
        if (media == null) return Result.fail("数据库未获取到媒体信息");
        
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
            throw new ServiceException("MinIO删除失败: " + e.getMessage(), e);
        }
        
        // 3. 从数据库删除记录
        boolean deleted = this.removeById(id);
        return deleted ? Result.ok() : Result.fail("删除失败");
    }

    @Override
    public Result getMediaInfo(Long id) {
        //浏览数+1
        MediaResource media = this.getById(id);
        media.setViews(media.getViews() + 1);
        this.updateById(media);
        return Result.ok(mediaResourceMapper.selectMediaResourceById(id));
    }

    @Override
    public Result listByType(String fileType) {
        QueryWrapper<MediaResource> wrapper = new QueryWrapper<>();
        wrapper.eq("file_type", fileType);
        List<MediaResourceVO> result = convertToVOList(this.list(wrapper));
        return Result.ok(result);
    }

    @Override
    public Result listByUser() {
        QueryWrapper<MediaResource> wrapper = new QueryWrapper<>();
        wrapper.eq("uploader_id", SecurityUtils.getCurrentUserId());
        List<MediaResourceVO> result = convertToVOList(this.list(wrapper));
        return Result.ok(result);
    }

    @Override
    public Result downloadMedia(Long id) {
        // 1. 获取媒体信息
        MediaResource media = this.getById(id);
        if (media == null) return Result.fail("数据库未获取到媒体信息");
        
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
            return Result.ok(buffer.toByteArray());
        } catch (Exception e) {
            throw new ServiceException("下载失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Result approveMedia(Long id) {
        MediaResource media = this.getById(id);
        if (media == null) return Result.fail("数据库未获取到媒体信息");
        
        media.setIsApproved(1);
        boolean updated = this.updateById(media);
        return updated ? Result.ok(true) : Result.fail("更新失败");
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

    @Override
    public Result listByUserAndType(String fileType) {
        LambdaQueryWrapper<MediaResource> lqw = new LambdaQueryWrapper<>();
        lqw.eq(MediaResource::getUploaderId, SecurityUtils.getCurrentUserId());
        lqw.eq(MediaResource::getFileType, fileType);
        List<MediaResource> mediaResources = mediaResourceMapper.selectList(lqw);
        if (mediaResources.isEmpty()){
            return Result.ok(new ArrayList<>());
        }
        System.out.println("mediaResources = " + mediaResources);
        return Result.ok(convertToVOList(mediaResources));
    }
}