package com.example.lab.service;

import com.example.lab.common.PageResult;
import com.example.lab.entity.Equipment;
import com.example.lab.entity.EquipmentCategory;
import com.example.lab.entity.Laboratory;

import java.util.List;

public interface EquipmentService {

    PageResult<Equipment> page(Long categoryId, String status, String keyword, int page, int size);

    Equipment getById(Long id);

    void add(Equipment e);

    void update(Equipment e);

    void delete(Long id);

    void updateStatus(Long id, String status);

    List<EquipmentCategory> listCategories();

    List<Laboratory> listLabs();
}
