package com.future.allUtils.utils;

import cn.hutool.core.lang.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;

import org.springframework.stereotype.Component;


@Component
public class UploadUtils {
    @Autowired
    private MinioClient minioClient;

    /**
     * 上传文件
     * @param file
     * @param fileName
     * @param bucketName
     * @return
     */
    private  static List<String> pictureType = new ArrayList<String>();
    static {
        pictureType.add("jpg");
        pictureType.add("jpeg");
        pictureType.add("png");
        pictureType.add("gif");
        pictureType.add("bmp");
        pictureType.add("svg");
        pictureType.add("webp");
    }
   private static List<String> videoType = new ArrayList<String>();
    static {
        videoType.add("mp4");
        videoType.add("flv");
        videoType.add("mkv");
        videoType.add("avi");
    }

    public String uploadFile(MultipartFile file , int type) {
            if(type !=1 && type !=2){
                return "参数传递错误";
            }
            // 1 图片 2 视频
            String bucketName = type ==1 ? "picture" : "video";
             if(file.isEmpty()){
                 return "文件是空的";
             }
            // 获取文件扩展名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return "文件名为空";
            }
            int lastIndex = originalFilename.lastIndexOf('.');
            if (lastIndex == -1) {
                return "无法获取文件扩展名";
            }
            String fileExtension = originalFilename.substring(lastIndex + 1).toLowerCase();
            if (type == 1 && !pictureType.contains(fileExtension)) {
                return "文件类型错误";
            }
            if (type == 2 && !videoType.contains(fileExtension)) {
                return "文件类型错误";
            }

            String objectName = getUrl()+"."+fileExtension;
            // 上传文件
            try {
                  minioClient.putObject(
                        PutObjectArgs.builder()
                                .bucket(bucketName)
                                .object(objectName)
                                // 传入文件流、文件大小和分块大小
                                .stream(file.getInputStream(), file.getSize(), -1)
                                .contentType(file.getContentType())
                                .build()
                );
            }catch (Exception e){
                throw new RuntimeException("上传文件失败");
            }
            return "http://47.110.147.12:19000/"+bucketName+"/"+objectName;
    }
    /**
     *  生成文件的url
     */
    private static String  getUrl(){
        return UUID.randomUUID().toString().replace("-","");
    }

}

