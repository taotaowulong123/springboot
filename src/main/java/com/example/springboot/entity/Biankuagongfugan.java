package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("边跨拱腹杆")
public class Biankuagongfugan {
    @TableId(type = IdType.AUTO)
    private int ID;
    private String 族与类型;
    private String 构件长;
    private String 截面宽b;
    private String 截面高h;
    private String 面积;
    private String 体积;
    private String 标高;

//    @TableField(exist = false)
//    private String user;
}