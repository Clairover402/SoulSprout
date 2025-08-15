package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.DTO.MediaResourceDTO;
import com.future.domain.MediaResource;
import com.future.domain.Result;
import com.future.domain.vo.MediaResourceVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MediaResourceService extends IService<MediaResource> {
    Result uploadMedia(MultipartFile file,int type);
    Result deleteMinioMedia(String fileType,String filePath);
    Result deleteMedia(Long id);
    Result getMediaInfo(Long id);
    Result listByType(String fileType, Integer pageNum, Integer pageSize);
    Result listByUser(Integer pageNum, Integer pageSize);
    Result downloadMedia(Long id);

    Result listByUserAndType(String fileType, Integer pageNum, Integer pageSize);

    Result uploadTODB(MediaResourceDTO mediaResourceDTO);

    Result updateMediaById(Long id, MediaResourceDTO mediaResource);
}