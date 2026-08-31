package com.example.lab.service;

import com.example.lab.entity.Laboratory;
import com.example.lab.entity.OperationLog;
import com.example.lab.entity.User;

import java.util.List;

public interface SystemService {

    List<User> listUsers(String keyword, int page, int size);

    void updateUserStatus(Long id, Integer status);

    void saveLab(Laboratory lab);

    void updateLab(Laboratory lab);

    List<OperationLog> listLogs(int limit);
}
