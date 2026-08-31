package com.example.lab.mapper;

import com.example.lab.entity.Equipment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface EquipmentMapper {

    @Select("<script>" +
            "SELECT e.*, c.category_name, l.lab_name FROM equipment e " +
            "LEFT JOIN equipment_category c ON e.category_id = c.id " +
            "LEFT JOIN laboratory l ON e.laboratory_id = l.id WHERE 1=1 " +
            "<if test='categoryId != null'> AND e.category_id = #{categoryId}</if>" +
            "<if test='status != null and status != \"\"'> AND e.status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (e.equipment_name LIKE CONCAT('%',#{keyword},'%') OR e.equipment_no LIKE CONCAT('%',#{keyword},'%'))</if>" +
            " ORDER BY e.id DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<Equipment> findByCondition(@Param("categoryId") Long categoryId,
                                    @Param("status") String status,
                                    @Param("keyword") String keyword,
                                    @Param("offset") int offset,
                                    @Param("size") int size);

    @Select("<script>" +
            "SELECT COUNT(*) FROM equipment e WHERE 1=1 " +
            "<if test='categoryId != null'> AND e.category_id = #{categoryId}</if>" +
            "<if test='status != null and status != \"\"'> AND e.status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (e.equipment_name LIKE CONCAT('%',#{keyword},'%') OR e.equipment_no LIKE CONCAT('%',#{keyword},'%'))</if>" +
            "</script>")
    long countByCondition(@Param("categoryId") Long categoryId,
                          @Param("status") String status,
                          @Param("keyword") String keyword);

    @Select("SELECT e.*, c.category_name, l.lab_name FROM equipment e " +
            "LEFT JOIN equipment_category c ON e.category_id = c.id " +
            "LEFT JOIN laboratory l ON e.laboratory_id = l.id WHERE e.id = #{id}")
    Equipment findById(Long id);

    @Insert("INSERT INTO equipment(equipment_no, equipment_name, category_id, laboratory_id, brand, model, description, status, image_url) " +
            "VALUES(#{equipmentNo}, #{equipmentName}, #{categoryId}, #{laboratoryId}, #{brand}, #{model}, #{description}, #{status}, #{imageUrl})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Equipment e);

    @Update("UPDATE equipment SET equipment_name=#{equipmentName}, category_id=#{categoryId}, " +
            "laboratory_id=#{laboratoryId}, brand=#{brand}, model=#{model}, description=#{description}, " +
            "image_url=#{imageUrl}, update_time=NOW() WHERE id=#{id}")
    int update(Equipment e);

    @Update("UPDATE equipment SET status=#{status}, update_time=NOW() WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Delete("DELETE FROM equipment WHERE id=#{id}")
    int delete(Long id);
}
