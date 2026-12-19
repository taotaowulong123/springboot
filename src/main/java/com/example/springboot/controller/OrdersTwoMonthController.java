package com.example.springboot.controller;

import com.example.springboot.common.Result;
import com.example.springboot.entity.OrdersTwo;
import com.example.springboot.service.OrdersTwoService;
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
public class OrdersTwoMonthController {

    @Resource
    private OrdersTwoService ordersTwoService;

    @GetMapping("/getDailyMinMaxData2")
    public Result getDailyMinMaxData2(@RequestParam("year") String yearStr, @RequestParam("month") String monthStr) {

        if (yearStr.isEmpty() || monthStr.isEmpty()) {
            // 参数为空，返回错误提示
            return Result.error("年份或月份不能为空");
        }

        int year;
        int month;
        try {
            year = Integer.parseInt(yearStr);
            month = Integer.parseInt(monthStr);
        } catch (NumberFormatException e) {
            return Result.error("年份或月份格式不正确");
        }
        // 创建指定月份的第一天和最后一天的日期对象
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);

        // 查询指定日期范围内的所有数据
        List<OrdersTwo> dataList = ordersTwoService.findByDateRange(startDate.atStartOfDay(), endDate.atStartOfDay());

        // 计算每一天的数据最大值和最小值
        Map<String, Map<String, BigDecimal>> dailyMinMaxMap = new HashMap<>();
        for (OrdersTwo data : dataList) {
            String dailyDate = data.getTime().split(" ")[0]; // 只保留日期部分
            BigDecimal money = data.getData();

            if (!dailyMinMaxMap.containsKey(dailyDate)) {
                Map<String, BigDecimal> dailyData = new HashMap<>();
                dailyData.put("max", money);
                dailyData.put("min", money);
                dailyMinMaxMap.put(dailyDate, dailyData);
            } else {
                Map<String, BigDecimal> dailyData = dailyMinMaxMap.get(dailyDate);
                dailyData.put("max", money.max(dailyData.get("max")).setScale(1, RoundingMode.HALF_UP));
                dailyData.put("min", money.min(dailyData.get("min")).setScale(1, RoundingMode.HALF_UP));
            }
        }

        return Result.success(dailyMinMaxMap);
    }


}
