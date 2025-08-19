package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.domain.*;
import com.future.domain.DTO.*;
import com.future.domain.vo.MediaResourceVO;
import com.future.mapper.*;
import com.future.service.SearchService;
import org.bouncycastle.asn1.x509.CertificateList;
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
    @Autowired
    private MediaResourceMapper mediaResourceMapper;
    @Autowired
    private CertificationMapper certificationMapper;
    //0搜索所有，1搜索用户，2搜索文章，3搜索视频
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
        if (searchDTO.getType()<0||searchDTO.getType()>3){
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
           resultDTO.setArticle(new PageDTO<>(articleList,articles.getTotal(),articles.getPages()));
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
           //搜索视频
               Page<MediaResource> mediaResourcePage = new Page<>(searchDTO.getPageNum(), searchDTO.getPageSize());
               Page<MediaResource> medias = mediaResourceMapper.receptionSearchMediaResources(mediaResourcePage, searchDTO.getKeyword());
               List<MediaResourceVO> mediaVOlist = medias.getRecords().stream()
                       .map(media -> {
                           MediaResourceVO vo = new MediaResourceVO();
                           BeanUtils.copyProperties(media, vo);

                           User upLoader = userMapper.selectById(media.getUploaderId());
                           if (upLoader != null) {
                               vo.setAvatar(upLoader.getAvatar());
                               vo.setUsername(upLoader.getUsername());
                           }
                           return vo;
                       }).collect(Collectors.toList());
               resultDTO.setMediaResourceVo(new PageDTO<>(mediaVOlist, medias.getTotal(), medias.getPages()));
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
           resultDTO.setArticle(new PageDTO<>(articleList,articles.getTotal(),articles.getPages()));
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
        //搜索视频
        if (searchDTO.getType()==3) {
            Page<MediaResource> mediaResourcePage = new Page<>(searchDTO.getPageNum(), searchDTO.getPageSize());
            Page<MediaResource> medias = mediaResourceMapper.receptionSearchMediaResources(mediaResourcePage, searchDTO.getKeyword());
            List<MediaResourceVO> mediaVOlist = medias.getRecords().stream()
                    .map(media -> {
                        MediaResourceVO vo = new MediaResourceVO();
                        BeanUtils.copyProperties(media, vo);

                        User upLoader = userMapper.selectById(media.getUploaderId());
                        if (upLoader != null) {
                            vo.setAvatar(upLoader.getAvatar());
                            vo.setUsername(upLoader.getUsername());
                        }
                        return vo;
                    }).collect(Collectors.toList());
            resultDTO.setMediaResourceVo(new PageDTO<>(mediaVOlist, medias.getTotal(), medias.getPages()));
        }
            return resultDTO;
    }
    //0搜索所有，1搜索用户，2搜索文章，3搜索视频，4搜索审核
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
        if (searchDTO.getType()<0||searchDTO.getType()>4){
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
            resultDTO.setArticle(new PageDTO<>(articleList,articles.getTotal(),articles.getPages()));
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
            //搜索视频
                Page<MediaResource> mediaResourcePage = new Page<>(searchDTO.getPageNum(), searchDTO.getPageSize());
                Page<MediaResource> medias = mediaResourceMapper.backgroundSearchMediaResources(mediaResourcePage, searchDTO.getKeyword());
                List<MediaResourceVO> mediaVOlist = medias.getRecords().stream()
                        .map(media -> {
                            MediaResourceVO vo = new MediaResourceVO();
                            BeanUtils.copyProperties(media, vo);

                            User upLoader = userMapper.selectById(media.getUploaderId());
                            if (upLoader != null) {
                                vo.setAvatar(upLoader.getAvatar());
                                vo.setUsername(upLoader.getUsername());
                            }
                            return vo;
                        }).collect(Collectors.toList());
                resultDTO.setMediaResourceVo(new PageDTO<>(mediaVOlist, medias.getTotal(), medias.getPages()));
            //搜索认证
                // 1. 分页查询认证记录（需在 CertificationMapper 中定义 backgroundSearchCertifications 方法）
                Page<Certification> certificationPage = new Page<>(searchDTO.getPageNum(), searchDTO.getPageSize());
                Page<Certification> certifications = certificationMapper.searchCertifications(certificationPage, searchDTO.getKeyword());

                List<Certification> certificationList = certifications.getRecords().stream()
                        .map(cert -> {
                            // 补充申请人用户名和头像
                            User applicant = userMapper.selectById(cert.getUserId());
                            if (applicant != null) {
                                cert.setUsername(applicant.getUsername());
                                cert.setAvatar(applicant.getAvatar());
                            }

                            return cert;
                        }).collect(Collectors.toList());

                // 3. 设置认证分页结果到返回对象（需在 SearchResultDTO 中添加 certificationDTOs 字段）
                resultDTO.setCertification(new PageDTO<>(certificationList, certifications.getTotal(), certifications.getPages()));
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
            resultDTO.setArticle(new PageDTO<>(articleList,articles.getTotal(),articles.getPages()));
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
        //搜索视频
        if (searchDTO.getType()==3) {
            Page<MediaResource> mediaResourcePage = new Page<>(searchDTO.getPageNum(), searchDTO.getPageSize());
            Page<MediaResource> medias = mediaResourceMapper.backgroundSearchMediaResources(mediaResourcePage, searchDTO.getKeyword());
            List<MediaResourceVO> mediaVOlist = medias.getRecords().stream()
                    .map(media -> {
                        MediaResourceVO vo = new MediaResourceVO();
                        BeanUtils.copyProperties(media, vo);

                        User upLoader = userMapper.selectById(media.getUploaderId());
                        if (upLoader != null) {
                            vo.setAvatar(upLoader.getAvatar());
                            vo.setUsername(upLoader.getUsername());
                        }
                        return vo;
                    }).collect(Collectors.toList());
            resultDTO.setMediaResourceVo(new PageDTO<>(mediaVOlist, medias.getTotal(), medias.getPages()));
        }
        //搜索认证
        if (searchDTO.getType() == 4) {
            // 1. 分页查询认证记录（需在 CertificationMapper 中定义 backgroundSearchCertifications 方法）
            Page<Certification> certificationPage = new Page<>(searchDTO.getPageNum(), searchDTO.getPageSize());
            Page<Certification> certifications = certificationMapper.searchCertifications(certificationPage, searchDTO.getKeyword());

            List<Certification> certificationList = certifications.getRecords().stream()
                    .map(cert -> {
                        // 补充申请人用户名和头像
                        User applicant = userMapper.selectById(cert.getUserId());
                        if (applicant != null) {
                            cert.setUsername(applicant.getUsername());
                            cert.setAvatar(applicant.getAvatar());
                        }

                        return cert;
                    }).collect(Collectors.toList());

            // 3. 设置认证分页结果到返回对象（需在 SearchResultDTO 中添加 certificationDTOs 字段）
            resultDTO.setCertification(new PageDTO<>(certificationList, certifications.getTotal(), certifications.getPages()));
        }
        return resultDTO;
    }
}
