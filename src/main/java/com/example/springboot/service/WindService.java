package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Wind;
import com.example.springboot.mapper.WindMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class WindService extends ServiceImpl<WindMapper, Wind> {

    @Resource
    private WindMapper windMapper;

    public List<Wind> findByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        QueryWrapper<Wind> wrapper = new QueryWrapper<>();
        wrapper.between("time", startDateTime, endDateTime);
        return windMapper.selectList(wrapper);
    }

}
