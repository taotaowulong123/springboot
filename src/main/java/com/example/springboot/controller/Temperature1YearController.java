package com.example.springboot.controller;

import com.example.springboot.common.Result;
import com.example.springboot.entity.Temperature1;
import com.example.springboot.service.Temperature1Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class Temperature1YearController {

    @Resource
    private Temperature1Service temperature1Service;

    @GetMapping("/temperature1000")
    public Result temperature1000(@RequestParam("year") String yearStr) {
        if (yearStr.isEmpty()) {
            return Result.error("年份不能为空");
        }

        int year;
        try {
            year = Integer.parseInt(yearStr);
        } catch (NumberFormatException e) {
            return Result.error("年份格式不正确");
        }

        // 创建指定年份的第一天和最后一天的日期对象
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = startDate.plusYears(1).minusDays(1);

        // 查询指定日期范围内的所有数据
        List<Temperature1> dataList = temperature1Service.findByDateRange(startDate.atStartOfDay(), endDate.atStartOfDay());

        // 计算每个月的最大值和最小值
        Map<String, Map<String, BigDecimal>> monthlyMinMaxMap = new HashMap<>();
        for (Temperature1 data : dataList) {
            String monthlyDate = data.getTime().split("-")[0] + "-" + data.getTime().split("-")[1]; // 只保留年份和月份部分
            BigDecimal money = data.getData();

            if (!monthlyMinMaxMap.containsKey(monthlyDate)) {
                Map<String, BigDecimal> monthlyData = new HashMap<>();
                monthlyData.put("max", money);
                monthlyData.put("min", money);
                monthlyMinMaxMap.put(monthlyDate, monthlyData);
            } else {
                Map<String, BigDecimal> monthlyData = monthlyMinMaxMap.get(monthlyDate);
                monthlyData.put("max", money.max(monthlyData.get("max")).setScale(1, RoundingMode.HALF_UP));
                monthlyData.put("min", money.min(monthlyData.get("min")).setScale(1, RoundingMode.HALF_UP));
            }
        }

        return Result.success(monthlyMinMaxMap);
    }

}
