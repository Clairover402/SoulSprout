package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.future.domain.DTO.UserDTO;
import com.future.domain.StudentClass;
import com.future.domain.vo.StudentClassVO;
import com.github.pagehelper.PageInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface StudentClassMapper extends BaseMapper<StudentClass> {
    public List<StudentClassVO> selectAllStudentClass(Long userId);
    public StudentClassVO selectStudentClass(Long userId);
}
