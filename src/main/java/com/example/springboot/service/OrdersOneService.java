package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.OrdersOne;
import com.example.springboot.mapper.OrdersOneMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrdersOneService extends ServiceImpl<OrdersOneMapper, OrdersOne> {

    @Resource
    private OrdersOneMapper ordersOneMapper;

    public List<OrdersOne> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<OrdersOne> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return ordersOneMapper.selectList(wrapper);
    }
}

