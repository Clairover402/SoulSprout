package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.MediaResource;
import com.future.domain.MediaResource;
import com.future.domain.vo.MediaResourceVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MediaResourceService extends IService<MediaResource> {
    MediaResourceVO uploadMedia(MultipartFile file, String title,  int type);
    boolean deleteMedia(Long id);
    MediaResourceVO getMediaInfo(Long id);
    List<MediaResourceVO> listByType(String fileType);
    List<MediaResourceVO> listByUser(Long userId);
    byte[] downloadMedia(Long id);
    boolean approveMedia(Long id);
}