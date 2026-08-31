package com.example.lab.service;

import com.example.lab.dto.AuditDTO;
import com.example.lab.dto.ReservationDTO;
import com.example.lab.entity.Reservation;

import java.util.List;

public interface ReservationService {

    Reservation create(ReservationDTO dto);

    List<Reservation> listMy(Long userId);

    List<Reservation> listPending();

    List<Reservation> listApproved();

    void cancel(Long userId, Long id);

    void audit(Long adminId, Long id, AuditDTO dto);
}
