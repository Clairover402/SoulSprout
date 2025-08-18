package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.domain.*;
import com.future.domain.DTO.PageDTO;
import com.future.domain.DTO.SearchDTO;
import com.future.domain.DTO.SearchResultDTO;
import com.future.domain.DTO.UserDTO;
import com.future.mapper.ArticleMapper;
import com.future.mapper.StudentClassMapper;
import com.future.mapper.UserClassMapper;
import com.future.mapper.UserMapper;
import com.future.service.SearchService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SearchServiceImpl implements SearchService {
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private UserClassMapper userClassMapper;
    @Autowired
    private StudentClassMapper studentClassMapper;

    @Override
    public SearchResultDTO receptionSearch(SearchDTO searchDTO) {

        // 分页参数校验
        if (searchDTO.getPageNum() == null || searchDTO.getPageNum() <= 0) {
            searchDTO.setPageNum(1);
        }
        if (searchDTO.getPageSize() == null || searchDTO.getPageSize() <= 0) {
            searchDTO.setPageSize(10);
        }
        SearchResultDTO resultDTO = new SearchResultDTO();
        if (searchDTO.getType()<0||searchDTO.getType()>2){
            searchDTO.setType(0);
        }
       if (searchDTO.getType()==0){

           //搜索文章
           Page<Article> articlePage=new Page<>(searchDTO.getPageNum(),searchDTO.getPageSize());
           Page<Article> articles=articleMapper.receptionSearchArticles(articlePage,searchDTO.getKeyword());
           List<Article> articleList=articles.getRecords().stream()
                   .map(article -> {
                       article.setAuthorName(userMapper.selectById(article.getAuthorId()).getUsername());
                       return article;
                   }).collect(Collectors.toList());
           resultDTO.setPageDTO(new PageDTO<>(articleList,articles.getTotal(),articles.getPages()));
           //搜索用户
           Page<User> userPage=new Page<>(searchDTO.getPageNum(),searchDTO.getPageSize());
           Page<User> users=userMapper.receptionSearchUsers(userPage,searchDTO.getKeyword());
           List<UserDTO> userDTOList=users.getRecords().stream()
                   .map(user -> {
                       UserDTO dto=new UserDTO();
                       BeanUtils.copyProperties(user,dto);
                       if (user.getLastLoginAt() != null) {
                           dto.setLastLoginAt(user.getLastLoginAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                       }
                       if (user.getCreatedAt() != null) {
                           dto.setCreatedAt(user.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                       }
                       if (user.getUpdatedAt() != null) {
                           dto.setUpdatedAt(user.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                       }
                       // 查询班级信息
                       LambdaQueryWrapper<UserClass> queryWrapper = new LambdaQueryWrapper<>();
                       queryWrapper.eq(UserClass::getUserId, user.getId());
                       UserClass userClass = userClassMapper.selectOne(queryWrapper);
                       if (userClass != null) {
                           dto.setStudentClassId(userClass.getClassId());
                           dto.setStudentClass(studentClassMapper.selectById(userClass.getClassId()).getClassName());
                       }
                       return dto;
                   }).collect(Collectors.toList());
           resultDTO.setUserDTOs(new PageDTO<>(userDTOList,users.getTotal(),users.getPages()));
       }
       if (searchDTO.getType()==2){
           //搜索文章
           Page<Article> articlePage=new Page<>(searchDTO.getPageNum(),searchDTO.getPageSize());
           Page<Article> articles=articleMapper.receptionSearchArticles(articlePage,searchDTO.getKeyword());
           List<Article> articleList=articles.getRecords().stream()
                   .map(article -> {
                       article.setAuthorName(userMapper.selectById(article.getAuthorId()).getUsername());
                       return article;
                   }).collect(Collectors.toList());
           resultDTO.setPageDTO(new PageDTO<>(articleList,articles.getTotal(),articles.getPages()));
       }
       if (searchDTO.getType()==1){
           //搜索用户
           Page<User> userPage=new Page<>(searchDTO.getPageNum(),searchDTO.getPageSize());
           Page<User> users=userMapper.receptionSearchUsers(userPage,searchDTO.getKeyword());
           List<UserDTO> userDTOList=users.getRecords().stream()
                   .map(user -> {
                       UserDTO dto=new UserDTO();
                       BeanUtils.copyProperties(user,dto);
                       if (user.getLastLoginAt() != null) {
                           dto.setLastLoginAt(user.getLastLoginAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                       }
                       if (user.getCreatedAt() != null) {
                           dto.setCreatedAt(user.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                       }
                       if (user.getUpdatedAt() != null) {
                           dto.setUpdatedAt(user.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                       }
                       // 查询班级信息
                       LambdaQueryWrapper<UserClass> queryWrapper = new LambdaQueryWrapper<>();
                       queryWrapper.eq(UserClass::getUserId, user.getId());
                       UserClass userClass = userClassMapper.selectOne(queryWrapper);
                       if (userClass != null) {
                           dto.setStudentClassId(userClass.getClassId());
                           dto.setStudentClass(studentClassMapper.selectById(userClass.getClassId()).getClassName());
                       }
                       return dto;
                   }).collect(Collectors.toList());
           resultDTO.setUserDTOs(new PageDTO<>(userDTOList,users.getTotal(),users.getPages()));
       }
       return resultDTO;
    }

    @Override
    public SearchResultDTO backgroundSearch(SearchDTO searchDTO) {

        // 分页参数校验
        if (searchDTO.getPageNum() == null || searchDTO.getPageNum() <= 0) {
            searchDTO.setPageNum(1);
        }
        if (searchDTO.getPageSize() == null || searchDTO.getPageSize() <= 0) {
            searchDTO.setPageSize(10);
        }
        SearchResultDTO resultDTO = new SearchResultDTO();
        if (searchDTO.getType()<0||searchDTO.getType()>2){
            searchDTO.setType(0);
        }
        if (searchDTO.getType()==0){

            //搜索文章
            Page<Article> articlePage=new Page<>(searchDTO.getPageNum(),searchDTO.getPageSize());
            Page<Article> articles=articleMapper.backgroundSearchArticles(articlePage,searchDTO.getKeyword());
            List<Article> articleList=articles.getRecords().stream()
                    .map(article -> {
                        article.setAuthorName(userMapper.selectById(article.getAuthorId()).getUsername());
                        return article;
                    }).collect(Collectors.toList());
            resultDTO.setPageDTO(new PageDTO<>(articleList,articles.getTotal(),articles.getPages()));
            //搜索用户
            Page<User> userPage=new Page<>(searchDTO.getPageNum(),searchDTO.getPageSize());
            Page<User> users=userMapper.backgroundSearchUsers(userPage,searchDTO.getKeyword());
            List<UserDTO> userDTOList=users.getRecords().stream()
                    .map(user -> {
                        UserDTO dto=new UserDTO();
                        BeanUtils.copyProperties(user,dto);
                        if (user.getLastLoginAt() != null) {
                            dto.setLastLoginAt(user.getLastLoginAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                        }
                        if (user.getCreatedAt() != null) {
                            dto.setCreatedAt(user.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                        }
                        if (user.getUpdatedAt() != null) {
                            dto.setUpdatedAt(user.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                        }
                        // 查询班级信息
                        LambdaQueryWrapper<UserClass> queryWrapper = new LambdaQueryWrapper<>();
                        queryWrapper.eq(UserClass::getUserId, user.getId());
                        UserClass userClass = userClassMapper.selectOne(queryWrapper);
                        if (userClass != null) {
                            dto.setStudentClassId(userClass.getClassId());
                            dto.setStudentClass(studentClassMapper.selectById(userClass.getClassId()).getClassName());
                        }
                        return dto;
                    }).collect(Collectors.toList());
            resultDTO.setUserDTOs(new PageDTO<>(userDTOList,users.getTotal(),users.getPages()));
            return resultDTO;
        }
        if (searchDTO.getType()==2){
            //搜索文章
            Page<Article> articlePage=new Page<>(searchDTO.getPageNum(),searchDTO.getPageSize());
            Page<Article> articles=articleMapper.backgroundSearchArticles(articlePage,searchDTO.getKeyword());
            List<Article> articleList=articles.getRecords().stream()
                    .map(article -> {
                        article.setAuthorName(userMapper.selectById(article.getAuthorId()).getUsername());
                        return article;
                    }).collect(Collectors.toList());
            resultDTO.setPageDTO(new PageDTO<>(articleList,articles.getTotal(),articles.getPages()));
        }
        if (searchDTO.getType()==1){
            //搜索用户
            Page<User> userPage=new Page<>(searchDTO.getPageNum(),searchDTO.getPageSize());
            Page<User> users=userMapper.backgroundSearchUsers(userPage,searchDTO.getKeyword());
            List<UserDTO> userDTOList=users.getRecords().stream()
                    .map(user -> {
                        UserDTO dto=new UserDTO();
                        BeanUtils.copyProperties(user,dto);
                        if (user.getLastLoginAt() != null) {
                            dto.setLastLoginAt(user.getLastLoginAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                        }
                        if (user.getCreatedAt() != null) {
                            dto.setCreatedAt(user.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                        }
                        if (user.getUpdatedAt() != null) {
                            dto.setUpdatedAt(user.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                        }
                        // 查询班级信息
                        LambdaQueryWrapper<UserClass> queryWrapper = new LambdaQueryWrapper<>();
                        queryWrapper.eq(UserClass::getUserId, user.getId());
                        UserClass userClass = userClassMapper.selectOne(queryWrapper);
                        if (userClass != null) {
                            dto.setStudentClassId(userClass.getClassId());
                            dto.setStudentClass(studentClassMapper.selectById(userClass.getClassId()).getClassName());
                        }
                        return dto;
                    }).collect(Collectors.toList());
            resultDTO.setUserDTOs(new PageDTO<>(userDTOList,users.getTotal(),users.getPages()));
        }
        return resultDTO;
    }
}
