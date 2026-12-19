package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.OrdersTwo;
import com.example.springboot.mapper.OrdersTwoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrdersTwoService extends ServiceImpl<OrdersTwoMapper, OrdersTwo> {
    @Resource
    private OrdersTwoMapper ordersTwoMapper;

    public List<OrdersTwo> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<OrdersTwo> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return ordersTwoMapper.selectList(wrapper);
    }

}
