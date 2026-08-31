package com.example.lab.mapper;

import org.apache.ibatis.annotations.Select;

import java.util.Map;

/**
 * 数据统计聚合查询（设计书 3.3.6 数据统计模块）
 */
public interface StatisticsMapper {

    @Select("SELECT COUNT(*) AS total, " +
            "SUM(CASE WHEN status='AVAILABLE' THEN 1 ELSE 0 END) AS available, " +
            "SUM(CASE WHEN status='RESERVED' THEN 1 ELSE 0 END) AS reserved, " +
            "SUM(CASE WHEN status='BORROWED' THEN 1 ELSE 0 END) AS borrowed, " +
            "SUM(CASE WHEN status='MAINTENANCE' THEN 1 ELSE 0 END) AS maintenance, " +
            "SUM(CASE WHEN status='DISABLED' THEN 1 ELSE 0 END) AS disabled " +
            "FROM equipment")
    Map<String, Object> equipmentStats();

    @Select("SELECT COUNT(*) AS pending FROM reservation WHERE status='PENDING'")
    Map<String, Object> pendingReservation();

    @Select("SELECT COUNT(*) AS active FROM borrow_record WHERE status='BORROWED'")
    Map<String, Object> activeBorrow();

    @Select("SELECT COUNT(*) AS total FROM user")
    Map<String, Object> userTotal();
}
