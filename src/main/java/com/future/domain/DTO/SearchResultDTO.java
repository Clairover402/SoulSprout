package com.future.domain.DTO;

import com.future.domain.Article;
import com.future.domain.User;
import lombok.Data;

@Data
public class SearchResultDTO {
    private PageDTO<Article> pageDTO;
    private PageDTO<UserDTO> userDTOs;
}
