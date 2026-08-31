package com.example.lab.mapper;

import com.example.lab.entity.EquipmentCategory;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface EquipmentCategoryMapper {

    @Select("SELECT * FROM equipment_category ORDER BY id")
    List<EquipmentCategory> findAll();

    @Insert("INSERT INTO equipment_category(category_name, description) " +
            "VALUES(#{categoryName}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(EquipmentCategory c);

    @Update("UPDATE equipment_category SET category_name=#{categoryName}, description=#{description} WHERE id=#{id}")
    int update(EquipmentCategory c);

    @Delete("DELETE FROM equipment_category WHERE id=#{id}")
    int delete(Long id);
}
