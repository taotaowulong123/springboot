package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Stress3;
import com.example.springboot.mapper.Stress3Mapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class Stress3Service extends ServiceImpl<Stress3Mapper, Stress3> {

    @Resource
    private Stress3Mapper stress3Mapper;

    public List<Stress3> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<Stress3> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return stress3Mapper.selectList(wrapper);
    }


}
