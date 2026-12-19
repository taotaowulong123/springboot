package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.OrdersOne;
import com.example.springboot.entity.VibrationOne;
import com.example.springboot.mapper.OrdersOneMapper;
import com.example.springboot.mapper.VibrationOneMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VibrationOneService extends ServiceImpl<VibrationOneMapper, VibrationOne> {

    @Resource
    private VibrationOneMapper vibrationOneMapper;

    public List<VibrationOne> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<VibrationOne> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return vibrationOneMapper.selectList(wrapper);
    }
}

