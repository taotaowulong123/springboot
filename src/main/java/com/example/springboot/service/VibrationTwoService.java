package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.VibrationOne;
import com.example.springboot.entity.VibrationTwo;
import com.example.springboot.mapper.VibrationOneMapper;
import com.example.springboot.mapper.VibrationTwoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VibrationTwoService extends ServiceImpl<VibrationTwoMapper, VibrationTwo> {

    @Resource
    private VibrationTwoMapper vibrationTwoMapper;

    public List<VibrationTwo> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<VibrationTwo> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return vibrationTwoMapper.selectList(wrapper);
    }
}

