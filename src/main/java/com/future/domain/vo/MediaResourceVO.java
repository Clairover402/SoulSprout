package com.future.domain.vo;

import lombok.Data;

import java.util.Date;

@Data
public class MediaResourceVO {
    private Long id;
    private String title;
    private String fileName;
    private String filePath;
    private String fileType;
    private Long fileSize;
    private Long uploaderId;
    private Boolean isApproved;
    private Integer downloadCount;
    private Date createdAt;
    
    // 添加文件类型图标字段
    public String getFileIcon() {
        if (fileType == null) return "file";
        return fileType.equals("图片") ? "image" : "video";
    }
}