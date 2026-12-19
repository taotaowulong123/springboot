package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Wind2;
import com.example.springboot.mapper.Wind2Mapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class Wind2Service extends ServiceImpl<Wind2Mapper, Wind2> {

    @Resource
    private Wind2Mapper wind2Mapper;

    public List<Wind2> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<Wind2> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return wind2Mapper.selectList(wrapper);
    }


}
