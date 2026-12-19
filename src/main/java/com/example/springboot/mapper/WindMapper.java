package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.Wind;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WindMapper extends BaseMapper<Wind> {

}
