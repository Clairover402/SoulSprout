package com.future.service;

import com.future.domain.DTO.SearchDTO;
import com.future.domain.DTO.SearchResultDTO;

public interface SearchService {
    SearchResultDTO receptionSearch(SearchDTO searchDTO);

    SearchResultDTO backgroundSearch(SearchDTO searchDTO);

    SearchResultDTO teacherSearch(SearchDTO searchDTO);

}
