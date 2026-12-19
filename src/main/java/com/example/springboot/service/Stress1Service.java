package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Stress1;
import com.example.springboot.mapper.Stress1Mapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class Stress1Service extends ServiceImpl<Stress1Mapper, Stress1> {

    @Resource
    private Stress1Mapper stress1Mapper;

    public List<Stress1> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<Stress1> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return stress1Mapper.selectList(wrapper);
    }


}
