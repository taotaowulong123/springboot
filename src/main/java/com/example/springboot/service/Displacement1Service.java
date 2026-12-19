package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Displacement1;
import com.example.springboot.mapper.Displacement1Mapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class Displacement1Service extends ServiceImpl<Displacement1Mapper, Displacement1> {

    @Resource
    private Displacement1Mapper displacement1Mapper;

    public List<Displacement1> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<Displacement1> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return displacement1Mapper.selectList(wrapper);
    }


}
