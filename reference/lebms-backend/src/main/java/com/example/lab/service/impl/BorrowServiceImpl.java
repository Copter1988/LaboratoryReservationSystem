package com.example.lab.service.impl;

import com.example.lab.common.BusinessException;
import com.example.lab.dto.BorrowDTO;
import com.example.lab.dto.ReturnDTO;
import com.example.lab.entity.BorrowRecord;
import com.example.lab.entity.Equipment;
import com.example.lab.entity.Maintenance;
import com.example.lab.entity.Reservation;
import com.example.lab.entity.enums.BorrowStatus;
import com.example.lab.entity.enums.EquipmentStatus;
import com.example.lab.entity.enums.MaintenanceStatus;
import com.example.lab.entity.enums.ReservationStatus;
import com.example.lab.mapper.BorrowRecordMapper;
import com.example.lab.mapper.EquipmentMapper;
import com.example.lab.mapper.MaintenanceMapper;
import com.example.lab.mapper.ReservationMapper;
import com.example.lab.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BorrowServiceImpl implements BorrowService {

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private EquipmentMapper equipmentMapper;

    @Autowired
    private MaintenanceMapper maintenanceMapper;

    @Override
    @Transactional
    public void borrow(Long adminId, BorrowDTO dto) {
        Reservation r = reservationMapper.findById(dto.getReservationId());
        if (r == null) {
            throw new BusinessException("预约不存在");
        }
        if (r.getStatus() != ReservationStatus.APPROVED) {
            throw new BusinessException("预约未通过审核，无法借出");
        }
        Equipment equipment = equipmentMapper.findById(r.getEquipmentId());
        if (equipment == null || equipment.getStatus() != EquipmentStatus.RESERVED) {
            throw new BusinessException("设备状态异常，无法借出");
        }

        BorrowRecord b = new BorrowRecord();
        b.setReservationId(r.getId());
        b.setEquipmentId(r.getEquipmentId());
        b.setUserId(r.getUserId());
        b.setExpectedReturnTime(dto.getExpectedReturnTime());
        b.setBorrowOperator(adminId);
        b.setRemark(dto.getRemark());
        borrowRecordMapper.insert(b);

        // 设备状态机：已预约 -> 借用中
        equipmentMapper.updateStatus(r.getEquipmentId(), EquipmentStatus.BORROWED.name());
        reservationMapper.complete(r.getId());
    }

    @Override
    @Transactional
    public void returnEquipment(Long adminId, Long borrowId, ReturnDTO dto) {
        BorrowRecord b = borrowRecordMapper.findById(borrowId);
        if (b == null) {
            throw new BusinessException("借用记录不存在");
        }
        if (b.getStatus() != BorrowStatus.BORROWED) {
            throw new BusinessException("该记录已归还");
        }

        if (Boolean.TRUE.equals(dto.getDamaged())) {
            // 损坏：创建维修记录，设备 -> 维修中
            Maintenance m = new Maintenance();
            m.setEquipmentId(b.getEquipmentId());
            m.setReportUserId(adminId);
            m.setFaultDescription(dto.getFaultDescription());
            m.setMaintenanceReason("归还时发现损坏");
            m.setStatus(MaintenanceStatus.PENDING);
            maintenanceMapper.insert(m);
            equipmentMapper.updateStatus(b.getEquipmentId(), EquipmentStatus.MAINTENANCE.name());
        } else {
            // 正常：设备 -> 可用
            equipmentMapper.updateStatus(b.getEquipmentId(), EquipmentStatus.AVAILABLE.name());
        }
        borrowRecordMapper.returnRecord(borrowId, adminId, dto.getRemark());
    }

    @Override
    public List<BorrowRecord> listMine(Long userId) {
        return borrowRecordMapper.findByUser(userId);
    }

    @Override
    public List<BorrowRecord> listAll() {
        return borrowRecordMapper.findAll();
    }
}
