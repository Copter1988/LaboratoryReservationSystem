package com.example.lab.service;

import com.example.lab.entity.Maintenance;

import java.util.List;

public interface MaintenanceService {

    void create(Long adminId, Maintenance m);

    void finish(Long id, String result);

    List<Maintenance> list();
}
