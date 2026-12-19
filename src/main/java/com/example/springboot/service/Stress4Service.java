package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Stress4;
import com.example.springboot.mapper.Stress4Mapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class Stress4Service extends ServiceImpl<Stress4Mapper, Stress4> {

    @Resource
    private Stress4Mapper stress4Mapper;

    public List<Stress4> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<Stress4> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return stress4Mapper.selectList(wrapper);
    }


}
