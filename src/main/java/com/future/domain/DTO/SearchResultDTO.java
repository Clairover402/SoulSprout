package com.future.domain.DTO;

import com.future.domain.Article;
import com.future.domain.Certification;
import com.future.domain.MediaResource;
import com.future.domain.User;
import com.future.domain.vo.MediaResourceVO;
import lombok.Data;

@Data
public class SearchResultDTO {
    private PageDTO<Article> Article;
    private PageDTO<UserBackEndDTO> userDTOs;
    private PageDTO<MediaResourceVO> mediaResourceVo;
    private PageDTO<Certification> certification;
}
