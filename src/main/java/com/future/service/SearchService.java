package com.future.service;

import com.future.domain.DTO.SearchDTO;
import com.future.domain.DTO.SearchResultDTO;

public interface SearchService {
    SearchResultDTO search(SearchDTO searchDTO);
}
