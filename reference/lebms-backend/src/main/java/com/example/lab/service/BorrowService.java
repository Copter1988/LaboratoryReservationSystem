package com.example.lab.service;

import com.example.lab.dto.BorrowDTO;
import com.example.lab.dto.ReturnDTO;
import com.example.lab.entity.BorrowRecord;

import java.util.List;

public interface BorrowService {

    void borrow(Long adminId, BorrowDTO dto);

    void returnEquipment(Long adminId, Long borrowId, ReturnDTO dto);

    List<BorrowRecord> listMine(Long userId);

    List<BorrowRecord> listAll();
}
