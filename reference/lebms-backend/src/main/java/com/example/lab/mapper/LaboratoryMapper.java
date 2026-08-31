package com.example.lab.mapper;

import com.example.lab.entity.Laboratory;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface LaboratoryMapper {

    @Select("SELECT * FROM laboratory ORDER BY id")
    List<Laboratory> findAll();

    @Select("SELECT * FROM laboratory WHERE id = #{id}")
    Laboratory findById(Long id);

    @Insert("INSERT INTO laboratory(lab_name, location, manager_id, status) " +
            "VALUES(#{labName}, #{location}, #{managerId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Laboratory lab);

    @Update("UPDATE laboratory SET lab_name=#{labName}, location=#{location}, " +
            "manager_id=#{managerId}, status=#{status} WHERE id=#{id}")
    int update(Laboratory lab);

    @Delete("DELETE FROM laboratory WHERE id=#{id}")
    int delete(Long id);
}
