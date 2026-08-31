package com.example.lab.controller;

import com.example.lab.common.Result;
import com.example.lab.dto.AuditDTO;
import com.example.lab.dto.ReservationDTO;
import com.example.lab.entity.Reservation;
import com.example.lab.interceptor.RequireRole;
import com.example.lab.service.ReservationService;
import com.example.lab.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    /** 学生提交预约（含冲突检测） */
    @PostMapping
    public Result<Reservation> create(@Valid @RequestBody ReservationDTO dto) {
        return Result.ok(reservationService.create(dto));
    }

    @GetMapping("/my")
    public Result<List<Reservation>> my() {
        return Result.ok(reservationService.listMy(UserContext.getUserId()));
    }

    @GetMapping("/pending")
    @RequireRole({"LAB_ADMIN", "SYS_ADMIN"})
    public Result<List<Reservation>> pending() {
        return Result.ok(reservationService.listPending());
    }

    @GetMapping("/approved")
    @RequireRole({"LAB_ADMIN", "SYS_ADMIN"})
    public Result<List<Reservation>> approved() {
        return Result.ok(reservationService.listApproved());
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        reservationService.cancel(UserContext.getUserId(), id);
        return Result.ok();
    }

    @PutMapping("/{id}/audit")
    @RequireRole({"LAB_ADMIN", "SYS_ADMIN"})
    public Result<Void> audit(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        reservationService.audit(UserContext.getUserId(), id, dto);
        return Result.ok();
    }
}
