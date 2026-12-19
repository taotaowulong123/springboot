package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Stress2;
import com.example.springboot.mapper.Stress2Mapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class Stress2Service extends ServiceImpl<Stress2Mapper, Stress2> {

    @Resource
    private Stress2Mapper stress2Mapper;

    public List<Stress2> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<Stress2> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return stress2Mapper.selectList(wrapper);
    }


}
