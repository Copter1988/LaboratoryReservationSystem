package com.example.lab.controller;

import com.example.lab.common.Result;
import com.example.lab.entity.Maintenance;
import com.example.lab.interceptor.RequireRole;
import com.example.lab.service.MaintenanceService;
import com.example.lab.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping("/api/maintenance")
@RequireRole({"LAB_ADMIN", "SYS_ADMIN"})
public class MaintenanceController {

    @Autowired
    private MaintenanceService maintenanceService;

    @PostMapping
    public Result<Void> create(@RequestBody Maintenance m) {
        maintenanceService.create(UserContext.getUserId(), m);
        return Result.ok();
    }

    @PutMapping("/{id}/finish")
    public Result<Void> finish(@PathVariable Long id, @RequestParam String result) {
        maintenanceService.finish(id, result);
        return Result.ok();
    }

    @GetMapping
    public Result<List<Maintenance>> list() {
        return Result.ok(maintenanceService.list());
    }
}
