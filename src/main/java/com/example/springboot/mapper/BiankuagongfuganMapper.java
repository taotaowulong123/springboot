package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.Biankuagongfugan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BiankuagongfuganMapper extends BaseMapper<Biankuagongfugan> {

    @Select("SELECT * FROM ${tableName} WHERE id = #{componentId}") // 根据表名和构件ID查询数据
    List<Biankuagongfugan> selectDataByTableNameAndId(@Param("tableName") String tableName, @Param("componentId") Long componentId);
}