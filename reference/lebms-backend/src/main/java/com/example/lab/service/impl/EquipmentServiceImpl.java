package com.example.lab.service.impl;

import com.example.lab.common.BusinessException;
import com.example.lab.common.PageResult;
import com.example.lab.common.ResultCode;
import com.example.lab.entity.Equipment;
import com.example.lab.entity.EquipmentCategory;
import com.example.lab.entity.Laboratory;
import com.example.lab.entity.enums.EquipmentStatus;
import com.example.lab.mapper.EquipmentCategoryMapper;
import com.example.lab.mapper.EquipmentMapper;
import com.example.lab.mapper.LaboratoryMapper;
import com.example.lab.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipmentServiceImpl implements EquipmentService {

    @Autowired
    private EquipmentMapper equipmentMapper;

    @Autowired
    private EquipmentCategoryMapper categoryMapper;

    @Autowired
    private LaboratoryMapper laboratoryMapper;

    @Override
    public PageResult<Equipment> page(Long categoryId, String status, String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<Equipment> list = equipmentMapper.findByCondition(categoryId, status, keyword, offset, size);
        long total = equipmentMapper.countByCondition(categoryId, status, keyword);
        return new PageResult<>(list, total);
    }

    @Override
    public Equipment getById(Long id) {
        Equipment e = equipmentMapper.findById(id);
        if (e == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "设备不存在");
        }
        return e;
    }

    @Override
    public void add(Equipment e) {
        if (e.getStatus() == null) {
            e.setStatus(EquipmentStatus.AVAILABLE);
        }
        equipmentMapper.insert(e);
    }

    @Override
    public void update(Equipment e) {
        equipmentMapper.update(e);
    }

    @Override
    public void delete(Long id) {
        equipmentMapper.delete(id);
    }

    @Override
    public void updateStatus(Long id, String status) {
        try {
            EquipmentStatus.valueOf(status);
        } catch (Exception ex) {
            throw new BusinessException("非法的设备状态");
        }
        equipmentMapper.updateStatus(id, status);
    }

    @Override
    public List<EquipmentCategory> listCategories() {
        return categoryMapper.findAll();
    }

    @Override
    public List<Laboratory> listLabs() {
        return laboratoryMapper.findAll();
    }
}
