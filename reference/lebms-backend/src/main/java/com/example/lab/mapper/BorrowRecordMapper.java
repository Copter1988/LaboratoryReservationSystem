package com.example.lab.mapper;

import com.example.lab.entity.BorrowRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface BorrowRecordMapper {

    @Insert("INSERT INTO borrow_record(reservation_id, equipment_id, user_id, borrow_time, expected_return_time, borrow_operator, status, remark) " +
            "VALUES(#{reservationId}, #{equipmentId}, #{userId}, NOW(), #{expectedReturnTime}, #{borrowOperator}, 'BORROWED', #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BorrowRecord b);

    @Select("SELECT * FROM borrow_record WHERE id = #{id}")
    BorrowRecord findById(Long id);

    @Select("SELECT b.*, e.equipment_no, e.equipment_name, u.username FROM borrow_record b " +
            "LEFT JOIN equipment e ON b.equipment_id = e.id " +
            "LEFT JOIN user u ON b.user_id = u.id " +
            "WHERE b.user_id = #{userId} ORDER BY b.id DESC")
    List<BorrowRecord> findByUser(Long userId);

    @Select("SELECT b.*, e.equipment_no, e.equipment_name, u.username FROM borrow_record b " +
            "LEFT JOIN equipment e ON b.equipment_id = e.id " +
            "LEFT JOIN user u ON b.user_id = u.id ORDER BY b.id DESC")
    List<BorrowRecord> findAll();

    @Update("UPDATE borrow_record SET actual_return_time=NOW(), return_operator=#{returnOperator}, " +
            "status='RETURNED', remark=#{remark} WHERE id=#{id}")
    int returnRecord(@Param("id") Long id,
                     @Param("returnOperator") Long returnOperator,
                     @Param("remark") String remark);
}
