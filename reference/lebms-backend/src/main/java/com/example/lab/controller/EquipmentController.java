package com.example.lab.controller;

import com.example.lab.common.PageResult;
import com.example.lab.common.Result;
import com.example.lab.entity.Equipment;
import com.example.lab.entity.EquipmentCategory;
import com.example.lab.entity.Laboratory;
import com.example.lab.interceptor.RequireRole;
import com.example.lab.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    /** 设备分页查询（分类/状态/关键词筛选） */
    @GetMapping("/equipment")
    public Result<PageResult<Equipment>> page(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "12") int size,
                                              @RequestParam(required = false) Long categoryId,
                                              @RequestParam(required = false) String status,
                                              @RequestParam(required = false) String keyword) {
        return Result.ok(equipmentService.page(categoryId, status, keyword, page, size));
    }

    @GetMapping("/equipment/{id}")
    public Result<Equipment> get(@PathVariable Long id) {
        return Result.ok(equipmentService.getById(id));
    }

    @PostMapping("/equipment")
    @RequireRole({"LAB_ADMIN", "SYS_ADMIN"})
    public Result<Void> add(@RequestBody Equipment e) {
        equipmentService.add(e);
        return Result.ok();
    }

    @PutMapping("/equipment/{id}")
    @RequireRole({"LAB_ADMIN", "SYS_ADMIN"})
    public Result<Void> update(@PathVariable Long id, @RequestBody Equipment e) {
        e.setId(id);
        equipmentService.update(e);
        return Result.ok();
    }

    @DeleteMapping("/equipment/{id}")
    @RequireRole({"LAB_ADMIN", "SYS_ADMIN"})
    public Result<Void> delete(@PathVariable Long id) {
        equipmentService.delete(id);
        return Result.ok();
    }

    @PutMapping("/equipment/{id}/status")
    @RequireRole({"LAB_ADMIN", "SYS_ADMIN"})
    public Result<Void> status(@PathVariable Long id, @RequestParam String status) {
        equipmentService.updateStatus(id, status);
        return Result.ok();
    }

    @GetMapping("/categories")
    public Result<List<EquipmentCategory>> categories() {
        return Result.ok(equipmentService.listCategories());
    }

    @GetMapping("/laboratories")
    public Result<List<Laboratory>> laboratories() {
        return Result.ok(equipmentService.listLabs());
    }
}
