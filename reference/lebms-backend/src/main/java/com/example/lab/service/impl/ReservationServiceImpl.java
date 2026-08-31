package com.example.lab.service.impl;

import com.example.lab.common.BusinessException;
import com.example.lab.common.ResultCode;
import com.example.lab.dto.AuditDTO;
import com.example.lab.dto.ReservationDTO;
import com.example.lab.entity.Equipment;
import com.example.lab.entity.Notification;
import com.example.lab.entity.Reservation;
import com.example.lab.entity.enums.EquipmentStatus;
import com.example.lab.entity.enums.ReservationStatus;
import com.example.lab.mapper.EquipmentMapper;
import com.example.lab.mapper.NotificationMapper;
import com.example.lab.mapper.ReservationMapper;
import com.example.lab.service.ReservationService;
import com.example.lab.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationServiceImpl implements ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private EquipmentMapper equipmentMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    @Transactional
    public Reservation create(ReservationDTO dto) {
        Equipment equipment = equipmentMapper.findById(dto.getEquipmentId());
        if (equipment == null) {
            throw new BusinessException("设备不存在");
        }
        if (equipment.getStatus() != EquipmentStatus.AVAILABLE) {
            throw new BusinessException("该设备当前不可预约");
        }
        if (!dto.getStartTime().isBefore(dto.getEndTime())) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        if (checkConflict(dto.getEquipmentId(), dto.getReserveDate(),
                dto.getStartTime(), dto.getEndTime(), null)) {
            throw new BusinessException(ResultCode.CONFLICT, "该时间段已被预约，请重新选择");
        }

        Reservation r = new Reservation();
        r.setUserId(UserContext.getUserId());
        r.setEquipmentId(dto.getEquipmentId());
        r.setReserveDate(dto.getReserveDate());
        r.setStartTime(dto.getStartTime());
        r.setEndTime(dto.getEndTime());
        r.setReason(dto.getReason());
        r.setStatus(ReservationStatus.PENDING);
        reservationMapper.insert(r);
        return r;
    }

    @Override
    public List<Reservation> listMy(Long userId) {
        return reservationMapper.findByUser(userId);
    }

    @Override
    public List<Reservation> listPending() {
        return reservationMapper.findPending();
    }

    @Override
    public List<Reservation> listApproved() {
        return reservationMapper.findApproved();
    }

    @Override
    @Transactional
    public void cancel(Long userId, Long id) {
        Reservation r = reservationMapper.findById(id);
        if (r == null || !r.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该预约");
        }
        if (r.getStatus() == ReservationStatus.CANCELLED
                || r.getStatus() == ReservationStatus.COMPLETED) {
            throw new BusinessException("该预约已取消或已完成");
        }
        if (r.getStatus() == ReservationStatus.APPROVED) {
            // 已通过但未借出的预约取消后，设备恢复可用
            equipmentMapper.updateStatus(r.getEquipmentId(), EquipmentStatus.AVAILABLE.name());
        }
        reservationMapper.cancel(id);
    }

    @Override
    @Transactional
    public void audit(Long adminId, Long id, AuditDTO dto) {
        Reservation r = reservationMapper.findById(id);
        if (r == null) {
            throw new BusinessException("预约不存在");
        }
        if (r.getStatus() != ReservationStatus.PENDING) {
            throw new BusinessException("该预约已审核，请勿重复操作");
        }

        if (Boolean.TRUE.equals(dto.getApproved())) {
            Equipment equipment = equipmentMapper.findById(r.getEquipmentId());
            if (equipment == null || equipment.getStatus() != EquipmentStatus.AVAILABLE) {
                throw new BusinessException("设备当前不可用，审核失败");
            }
            if (checkConflict(r.getEquipmentId(), r.getReserveDate(),
                    r.getStartTime(), r.getEndTime(), r.getId())) {
                throw new BusinessException(ResultCode.CONFLICT, "该时间段已被其他预约占用");
            }
            equipmentMapper.updateStatus(r.getEquipmentId(), EquipmentStatus.RESERVED.name());
            reservationMapper.audit(id, ReservationStatus.APPROVED.name(), adminId, null);
        } else {
            reservationMapper.audit(id, ReservationStatus.REJECTED.name(), adminId, dto.getRejectReason());
        }

        Notification n = new Notification();
        n.setUserId(r.getUserId());
        n.setTitle("预约审核结果");
        n.setContent(Boolean.TRUE.equals(dto.getApproved())
                ? "您的预约已通过审核"
                : "您的预约已被拒绝" + (dto.getRejectReason() == null ? "" : "：" + dto.getRejectReason()));
        notificationMapper.insert(n);
    }

    /**
     * 预约时间冲突检测（设计书 3.4 节）：
     * 判定公式 B_start < A_end AND B_end > A_start
     */
    private boolean checkConflict(Long equipmentId, LocalDate date,
                                  LocalTime start, LocalTime end, Long excludeId) {
        List<Reservation> existing = reservationMapper.findConflicting(equipmentId, date);
        return existing.stream()
                .filter(ex -> excludeId == null || !ex.getId().equals(excludeId))
                .anyMatch(ex -> start.isBefore(ex.getEndTime()) && end.isAfter(ex.getStartTime()));
    }
}
