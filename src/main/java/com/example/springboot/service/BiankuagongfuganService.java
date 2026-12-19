package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Biankuagongfugan;
import com.example.springboot.mapper.BiankuagongfuganMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BiankuagongfuganService extends ServiceImpl<BiankuagongfuganMapper, Biankuagongfugan> {

    @Autowired
    private BiankuagongfuganMapper biankuagongfuganMapper;

    public List<Biankuagongfugan> getDataByComponentNameAndId(String componentName, Long componentId) {
        // 根据构件名称查询数据库中与之名称相同的表名，这里假设查询的方法为 selectTableByName
        String tableName = selectTableByName(componentName);
        // 根据表名和构件ID查询表中对应的数据
        return biankuagongfuganMapper.selectDataByTableNameAndId(tableName, componentId);
    }

    // 模拟查询与构件名称匹配的表名的方法，实际应根据你的业务逻辑进行实现
    private String selectTableByName(String componentName) {
        // 这里简单地返回构件名称，实际应根据业务逻辑查询与构件名称匹配的表名
        return componentName;
    }
}
