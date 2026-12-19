package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Temperature2;
import com.example.springboot.mapper.Temperature2Mapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class Temperature2Service extends ServiceImpl<Temperature2Mapper, Temperature2> {

    @Resource
    private Temperature2Mapper temperature2Mapper;

    public List<Temperature2> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<Temperature2> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return temperature2Mapper.selectList(wrapper);
    }


}
