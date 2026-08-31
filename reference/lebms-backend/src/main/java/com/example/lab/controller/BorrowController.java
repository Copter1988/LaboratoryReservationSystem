package com.example.lab.controller;

import com.example.lab.common.Result;
import com.example.lab.dto.BorrowDTO;
import com.example.lab.dto.ReturnDTO;
import com.example.lab.entity.BorrowRecord;
import com.example.lab.interceptor.RequireRole;
import com.example.lab.service.BorrowService;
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
@RequestMapping("/api/borrow")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    @PostMapping
    @RequireRole({"LAB_ADMIN", "SYS_ADMIN"})
    public Result<Void> borrow(@Valid @RequestBody BorrowDTO dto) {
        borrowService.borrow(UserContext.getUserId(), dto);
        return Result.ok();
    }

    @PutMapping("/{id}/return")
    @RequireRole({"LAB_ADMIN", "SYS_ADMIN"})
    public Result<Void> returnEquipment(@PathVariable Long id, @RequestBody ReturnDTO dto) {
        borrowService.returnEquipment(UserContext.getUserId(), id, dto);
        return Result.ok();
    }

    @GetMapping("/my")
    public Result<List<BorrowRecord>> my() {
        return Result.ok(borrowService.listMine(UserContext.getUserId()));
    }

    @GetMapping
    @RequireRole({"LAB_ADMIN", "SYS_ADMIN"})
    public Result<List<BorrowRecord>> all() {
        return Result.ok(borrowService.listAll());
    }
}
