package com.example.lab.mapper;

import com.example.lab.entity.OperationLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface OperationLogMapper {

    @Insert("INSERT INTO operation_log(user_id, operation, module, ip) VALUES(#{userId}, #{operation}, #{module}, #{ip})")
    int insert(OperationLog log);

    @Select("SELECT l.*, u.username FROM operation_log l " +
            "LEFT JOIN user u ON l.user_id = u.id ORDER BY l.id DESC LIMIT #{limit}")
    List<OperationLog> findRecent(@Param("limit") int limit);
}
