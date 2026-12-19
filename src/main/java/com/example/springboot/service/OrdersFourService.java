package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.OrdersFour;
import com.example.springboot.mapper.OrdersFourMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrdersFourService extends ServiceImpl<OrdersFourMapper, OrdersFour> {
    @Resource
    private OrdersFourMapper ordersFourMapper;

    public List<OrdersFour> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<OrdersFour> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return ordersFourMapper.selectList(wrapper);
    }
}
