package com.example.lab.service.impl;

import com.example.lab.common.BusinessException;
import com.example.lab.entity.Equipment;
import com.example.lab.entity.Maintenance;
import com.example.lab.entity.enums.EquipmentStatus;
import com.example.lab.entity.enums.MaintenanceStatus;
import com.example.lab.mapper.EquipmentMapper;
import com.example.lab.mapper.MaintenanceMapper;
import com.example.lab.service.MaintenanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MaintenanceServiceImpl implements MaintenanceService {

    @Autowired
    private MaintenanceMapper maintenanceMapper;

    @Autowired
    private EquipmentMapper equipmentMapper;

    @Override
    @Transactional
    public void create(Long adminId, Maintenance m) {
        Equipment e = equipmentMapper.findById(m.getEquipmentId());
        if (e == null) {
            throw new BusinessException("设备不存在");
        }
        m.setReportUserId(adminId);
        if (m.getStatus() == null) {
            m.setStatus(MaintenanceStatus.PENDING);
        }
        maintenanceMapper.insert(m);
        equipmentMapper.updateStatus(m.getEquipmentId(), EquipmentStatus.MAINTENANCE.name());
    }

    @Override
    @Transactional
    public void finish(Long id, String result) {
        Maintenance m = maintenanceMapper.findById(id);
        if (m == null) {
            throw new BusinessException("维修记录不存在");
        }
        maintenanceMapper.finish(id, result);
        equipmentMapper.updateStatus(m.getEquipmentId(), EquipmentStatus.AVAILABLE.name());
    }

    @Override
    public List<Maintenance> list() {
        return maintenanceMapper.findAll();
    }
}
