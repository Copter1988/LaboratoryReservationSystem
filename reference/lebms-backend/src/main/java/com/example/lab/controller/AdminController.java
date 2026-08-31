package com.example.lab.controller;

import com.example.lab.common.Result;
import com.example.lab.entity.Laboratory;
import com.example.lab.entity.OperationLog;
import com.example.lab.entity.User;
import com.example.lab.interceptor.RequireRole;
import com.example.lab.service.StatisticsService;
import com.example.lab.service.SystemService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private SystemService systemService;

    @GetMapping("/dashboard")
    @RequireRole({"LAB_ADMIN", "SYS_ADMIN"})
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(statisticsService.dashboard());
    }

    @GetMapping("/users")
    @RequireRole({"SYS_ADMIN"})
    public Result<List<User>> users(@RequestParam(required = false) String keyword,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        return Result.ok(systemService.listUsers(keyword, page, size));
    }

    @PutMapping("/users/{id}/status")
    @RequireRole({"SYS_ADMIN"})
    public Result<Void> userStatus(@PathVariable Long id, @RequestParam Integer status) {
        systemService.updateUserStatus(id, status);
        return Result.ok();
    }

    @PostMapping("/labs")
    @RequireRole({"SYS_ADMIN"})
    public Result<Void> addLab(@RequestBody Laboratory lab) {
        systemService.saveLab(lab);
        return Result.ok();
    }

    @PutMapping("/labs/{id}")
    @RequireRole({"SYS_ADMIN"})
    public Result<Void> updateLab(@PathVariable Long id, @RequestBody Laboratory lab) {
        lab.setId(id);
        systemService.updateLab(lab);
        return Result.ok();
    }

    @GetMapping("/logs")
    @RequireRole({"SYS_ADMIN"})
    public Result<List<OperationLog>> logs() {
        return Result.ok(systemService.listLogs(200));
    }
}
