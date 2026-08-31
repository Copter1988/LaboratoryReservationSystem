package com.example.lab.mapper;

import com.example.lab.entity.Role;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface RoleMapper {

    @Select("SELECT * FROM role WHERE id = #{id}")
    Role findById(Long id);

    @Select("SELECT * FROM role ORDER BY id")
    List<Role> findAll();
}
