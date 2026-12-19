package com.example.springboot.controller;

import com.example.springboot.common.Result;
import com.example.springboot.entity.BimElementProperty;
import com.example.springboot.service.BimElementPropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/bim/property")
public class BimElementPropertyController {

    @Autowired
    BimElementPropertyService bimElementPropertyService;

    /**
     * 根据模型ID和ElementID查询单个构件属性
     * GET /bim/property?modelId=test&elementId=123
     */
    @GetMapping
    public Result getProperty(@RequestParam String modelId, @RequestParam Integer elementId) {
        BimElementProperty property = bimElementPropertyService.getByModelAndElementId(modelId, elementId);
        return Result.success(property);
    }

    /**
     * 根据UniqueId查询单个构件属性
     * GET /bim/property/byUniqueId?uniqueId=xxx
     */
    @GetMapping("/byUniqueId")
    public Result getByUniqueId(@RequestParam String uniqueId) {
        BimElementProperty property = bimElementPropertyService.getByUniqueId(uniqueId);
        return Result.success(property);
    }

    /**
     * 查询某个模型的所有构件属性（前端批量预加载）
     * GET /bim/property/all?modelId=test
     */
    @GetMapping("/all")
    public Result getAllByModel(@RequestParam String modelId) {
        List<BimElementProperty> list = bimElementPropertyService.listByModelId(modelId);
        return Result.success(list);
    }

    /**
     * 批量导入构件属性（Revit插件调用）
     * POST /bim/property/batch
     */
    @PostMapping("/batch")
    public Result batchImport(@RequestBody List<BimElementProperty> propertyList) {
        bimElementPropertyService.saveBatch(propertyList);
        return Result.success();
    }

    /**
     * 按模型ID删除所有属性（重新导入前清理）
     * DELETE /bim/property?modelId=test
     */
    @DeleteMapping
    public Result deleteByModel(@RequestParam String modelId) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<BimElementProperty> qw =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        qw.eq("model_id", modelId);
        bimElementPropertyService.remove(qw);
        return Result.success();
    }

    /**
     * 诊断接口：查看数据库中的UniqueId样本（调试用）
     * GET /bim/property/debug/sample
     * 可选参数 prefix：按UniqueId前缀搜索
     */
    @GetMapping("/debug/sample")
    public Result debugSample(@RequestParam(required = false) String prefix) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<BimElementProperty> qw =
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        qw.select("unique_id", "name", "element_id");
        if (prefix != null && !prefix.isEmpty()) {
            qw.likeRight("unique_id", prefix);
        }
        qw.last("LIMIT 10");
        List<BimElementProperty> sample = bimElementPropertyService.list(qw);
        long total = bimElementPropertyService.count();

        // 统计数据库中不同的UniqueId前缀（取前36位，即EpisodeId部分）
        List<BimElementProperty> all = bimElementPropertyService.list(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<BimElementProperty>()
                .select("unique_id")
        );
        java.util.Map<String, Integer> prefixCount = new java.util.LinkedHashMap<>();
        for (BimElementProperty p : all) {
            if (p.getUniqueId() != null && p.getUniqueId().length() >= 36) {
                String ep = p.getUniqueId().substring(0, 36);
                prefixCount.put(ep, prefixCount.getOrDefault(ep, 0) + 1);
            }
        }

        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("totalCount", total);
        result.put("sampleRecords", sample);
        result.put("uniqueIdPrefixes", prefixCount);
        return Result.success(result);
    }

    /**
     * 根据UniqueId列表批量查询构件属性（协调缓存 - 合并请求）
     * POST /bim/property/byUniqueIds
     */
    @PostMapping("/byUniqueIds")
    public Result getByUniqueIds(@RequestBody List<String> uniqueIds) {
        if (uniqueIds == null || uniqueIds.isEmpty()) {
            return Result.success(java.util.Collections.emptyList());
        }
        System.out.println("[BIM DEBUG] 收到查询请求，UniqueId数量: " + uniqueIds.size());
        System.out.println("[BIM DEBUG] 前几个UniqueId: " + uniqueIds.subList(0, Math.min(3, uniqueIds.size())));
        List<BimElementProperty> list = bimElementPropertyService.listByUniqueIds(uniqueIds);
        System.out.println("[BIM DEBUG] 数据库查询结果数量: " + list.size());
        if (list.isEmpty()) {
            // 打印数据库中前3条记录的uniqueId，帮助对比
            List<BimElementProperty> sample = bimElementPropertyService.list(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<BimElementProperty>()
                    .last("LIMIT 3")
            );
            System.out.println("[BIM DEBUG] 数据库中前3条记录的uniqueId: ");
            for (BimElementProperty p : sample) {
                System.out.println("  -> " + p.getUniqueId());
            }
        }
        return Result.success(list);
    }
}
