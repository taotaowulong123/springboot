package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Temperature1;
import com.example.springboot.mapper.Temperature1Mapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class Temperature1Service extends ServiceImpl<Temperature1Mapper, Temperature1> {

    @Resource
    private Temperature1Mapper temperature1Mapper;

    public List<Temperature1> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<Temperature1> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return temperature1Mapper.selectList(wrapper);
    }


}
