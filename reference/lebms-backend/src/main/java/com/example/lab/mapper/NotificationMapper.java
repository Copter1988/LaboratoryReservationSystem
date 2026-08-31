package com.example.lab.mapper;

import com.example.lab.entity.Notification;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface NotificationMapper {

    @Insert("INSERT INTO notification(user_id, title, content) VALUES(#{userId}, #{title}, #{content})")
    int insert(Notification n);

    @Select("SELECT * FROM notification WHERE user_id = #{userId} ORDER BY id DESC")
    List<Notification> findByUser(Long userId);
}
