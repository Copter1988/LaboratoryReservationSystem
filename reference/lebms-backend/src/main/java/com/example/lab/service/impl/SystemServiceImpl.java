package com.example.lab.service.impl;

import com.example.lab.entity.Laboratory;
import com.example.lab.entity.OperationLog;
import com.example.lab.entity.User;
import com.example.lab.mapper.LaboratoryMapper;
import com.example.lab.mapper.OperationLogMapper;
import com.example.lab.mapper.UserMapper;
import com.example.lab.service.SystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SystemServiceImpl implements SystemService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LaboratoryMapper laboratoryMapper;

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Override
    public List<User> listUsers(String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<User> users = userMapper.listUsers(keyword, offset, size);
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    @Override
    public void updateUserStatus(Long id, Integer status) {
        userMapper.updateStatus(id, status);
    }

    @Override
    public void saveLab(Laboratory lab) {
        if (lab.getStatus() == null) {
            lab.setStatus(1);
        }
        laboratoryMapper.insert(lab);
    }

    @Override
    public void updateLab(Laboratory lab) {
        laboratoryMapper.update(lab);
    }

    @Override
    public List<OperationLog> listLogs(int limit) {
        return operationLogMapper.findRecent(limit);
    }
}
