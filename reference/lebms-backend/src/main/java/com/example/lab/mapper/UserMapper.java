package com.example.lab.mapper;

import com.example.lab.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface UserMapper {

    @Select("SELECT u.*, r.role_name FROM user u LEFT JOIN role r ON u.role_id = r.id WHERE u.username = #{username}")
    User findByUsername(String username);

    @Select("SELECT u.*, r.role_name FROM user u LEFT JOIN role r ON u.role_id = r.id WHERE u.id = #{id}")
    User findById(Long id);

    @Select("SELECT COUNT(*) FROM user WHERE username = #{username}")
    int countByUsername(String username);

    @Insert("INSERT INTO user(username, password, real_name, phone, role_id, status) " +
            "VALUES(#{username}, #{password}, #{realName}, #{phone}, #{roleId}, 1)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE user SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Update("UPDATE user SET real_name = #{realName}, phone = #{phone} WHERE id = #{id}")
    int updateProfile(User user);

    @Update("UPDATE user SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Select("<script>" +
            "SELECT u.*, r.role_name FROM user u LEFT JOIN role r ON u.role_id = r.id WHERE 1=1" +
            "<if test='keyword != null and keyword != \"\"'> AND (u.username LIKE CONCAT('%',#{keyword},'%') OR u.real_name LIKE CONCAT('%',#{keyword},'%'))</if>" +
            " ORDER BY u.id DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<User> listUsers(@Param("keyword") String keyword,
                         @Param("offset") int offset,
                         @Param("size") int size);
}
