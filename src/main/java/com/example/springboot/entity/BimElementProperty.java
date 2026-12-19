package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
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
@TableName("bim_element_property")
public class BimElementProperty {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String modelId;

    private Integer elementId;

    private String uniqueId;

    private String name;

    /**
     * JSON格式的属性信息
     * [{GroupName: "约束", Parameters: [{name: "明细表标高", value: "0.000"}]}]
     */
    private String properties;
}
