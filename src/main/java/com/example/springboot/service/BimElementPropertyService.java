package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.BimElementProperty;
import com.example.springboot.mapper.BimElementPropertyMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BimElementPropertyService extends ServiceImpl<BimElementPropertyMapper, BimElementProperty> {

    /**
     * 根据模型ID和ElementID查询单个构件属性
     */
    public BimElementProperty getByModelAndElementId(String modelId, Integer elementId) {
        QueryWrapper<BimElementProperty> qw = new QueryWrapper<>();
        qw.eq("model_id", modelId);
        qw.eq("element_id", elementId);
        return getOne(qw);
    }

    /**
     * 根据UniqueId查询单个构件属性
     */
    public BimElementProperty getByUniqueId(String uniqueId) {
        QueryWrapper<BimElementProperty> qw = new QueryWrapper<>();
        qw.eq("unique_id", uniqueId);
        return getOne(qw);
    }

    /**
     * 查询某个模型的所有构件属性（用于前端批量预加载缓存）
     */
    public List<BimElementProperty> listByModelId(String modelId) {
        QueryWrapper<BimElementProperty> qw = new QueryWrapper<>();
        qw.eq("model_id", modelId);
        return list(qw);
    }

    /**
     * 根据UniqueId列表批量查询构件属性（协调缓存 - 合并请求用）
     */
    public List<BimElementProperty> listByUniqueIds(List<String> uniqueIds) {
        QueryWrapper<BimElementProperty> qw = new QueryWrapper<>();
        qw.in("unique_id", uniqueIds);
        return list(qw);
    }
}
