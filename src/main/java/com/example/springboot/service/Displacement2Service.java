package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Displacement2;
import com.example.springboot.mapper.Displacement2Mapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class Displacement2Service extends ServiceImpl<Displacement2Mapper, Displacement2> {

    @Resource
    private Displacement2Mapper displacement2Mapper;

    public List<Displacement2> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<Displacement2> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return displacement2Mapper.selectList(wrapper);
    }


}
