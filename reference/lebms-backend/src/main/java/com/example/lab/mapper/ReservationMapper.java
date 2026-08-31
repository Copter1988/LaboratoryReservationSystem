package com.example.lab.mapper;

import com.example.lab.entity.Reservation;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

public interface ReservationMapper {

    @Insert("INSERT INTO reservation(user_id, equipment_id, reserve_date, start_time, end_time, reason, status) " +
            "VALUES(#{userId}, #{equipmentId}, #{reserveDate}, #{startTime}, #{endTime}, #{reason}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Reservation r);

    @Select("SELECT * FROM reservation WHERE id = #{id}")
    Reservation findById(Long id);

    /** 冲突检测核心查询：该设备当天所有有效预约（设计书 3.4 节） */
    @Select("SELECT * FROM reservation WHERE equipment_id = #{equipmentId} " +
            "AND reserve_date = #{date} AND status IN ('PENDING','APPROVED')")
    List<Reservation> findConflicting(@Param("equipmentId") Long equipmentId,
                                      @Param("date") LocalDate date);

    @Select("SELECT r.*, e.equipment_no, e.equipment_name, u.username FROM reservation r " +
            "LEFT JOIN equipment e ON r.equipment_id = e.id " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.user_id = #{userId} ORDER BY r.id DESC")
    List<Reservation> findByUser(Long userId);

    @Select("SELECT r.*, e.equipment_no, e.equipment_name, u.username FROM reservation r " +
            "LEFT JOIN equipment e ON r.equipment_id = e.id " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.status = 'PENDING' ORDER BY r.create_time ASC")
    List<Reservation> findPending();

    @Select("SELECT r.*, e.equipment_no, e.equipment_name, u.username FROM reservation r " +
            "LEFT JOIN equipment e ON r.equipment_id = e.id " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.status = 'APPROVED' ORDER BY r.audit_time ASC")
    List<Reservation> findApproved();

    @Update("UPDATE reservation SET status=#{status}, audit_user_id=#{auditUserId}, " +
            "audit_time=NOW(), reject_reason=#{rejectReason} WHERE id=#{id}")
    int audit(@Param("id") Long id,
              @Param("status") String status,
              @Param("auditUserId") Long auditUserId,
              @Param("rejectReason") String rejectReason);

    @Update("UPDATE reservation SET status='CANCELLED' WHERE id=#{id}")
    int cancel(Long id);

    @Update("UPDATE reservation SET status='COMPLETED' WHERE id=#{id}")
    int complete(Long id);
}
