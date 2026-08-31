package com.example.lab.mapper;

import com.example.lab.entity.Maintenance;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface MaintenanceMapper {

    @Insert("INSERT INTO maintenance(equipment_id, report_user_id, fault_description, maintenance_reason, start_time, status) " +
            "VALUES(#{equipmentId}, #{reportUserId}, #{faultDescription}, #{maintenanceReason}, NOW(), #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Maintenance m);

    @Select("SELECT m.*, e.equipment_no, e.equipment_name FROM maintenance m " +
            "LEFT JOIN equipment e ON m.equipment_id = e.id ORDER BY m.id DESC")
    List<Maintenance> findAll();

    @Select("SELECT * FROM maintenance WHERE id = #{id}")
    Maintenance findById(Long id);

    @Update("UPDATE maintenance SET status='DONE', end_time=NOW(), maintenance_result=#{result} WHERE id=#{id}")
    int finish(@Param("id") Long id, @Param("result") String result);
}
