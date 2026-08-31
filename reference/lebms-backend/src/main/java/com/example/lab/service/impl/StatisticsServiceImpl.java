package com.example.lab.service.impl;

import com.example.lab.mapper.StatisticsMapper;
import com.example.lab.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private StatisticsMapper statisticsMapper;

    @Override
    public Map<String, Object> dashboard() {
        Map<String, Object> result = new HashMap<>();
        result.put("equipment", statisticsMapper.equipmentStats());
        result.put("pendingReservation", statisticsMapper.pendingReservation().get("pending"));
        result.put("activeBorrow", statisticsMapper.activeBorrow().get("active"));
        result.put("userTotal", statisticsMapper.userTotal().get("total"));
        return result;
    }
}
