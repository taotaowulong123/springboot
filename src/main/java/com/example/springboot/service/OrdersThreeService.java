package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.OrdersThree;
import com.example.springboot.mapper.OrdersThreeMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrdersThreeService extends ServiceImpl<OrdersThreeMapper, OrdersThree> {

    @Resource
    private OrdersThreeMapper ordersThreeMapper;

    public List<OrdersThree> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<OrdersThree> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return ordersThreeMapper.selectList(wrapper);
    }

}
