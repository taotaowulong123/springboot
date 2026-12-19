package com.example.springboot.controller;

import com.example.springboot.entity.OrdersThree;
import com.example.springboot.service.OrdersThreeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
public class OrdersThreeMonthController {

    @Resource
    OrdersThreeService ordersThreeService;

    @GetMapping("/getDailyMinMaxData4")
    public ResponseEntity<Map<String, Object>> getDailyMinMaxData4(@RequestParam("year") int year,
                                                                   @RequestParam("month") int month) {
        // 构造查询起始时间和结束时间
        LocalDateTime startDateTime = LocalDateTime.of(year, month, 1, 0, 0, 0);
        LocalDateTime endDateTime = startDateTime.plusMonths(1).minusSeconds(1);

        List<OrdersThree> ordersFours = ordersThreeService.findByDateRange(startDateTime, endDateTime);
        Map<LocalDate, Double> sumMap = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (OrdersThree ordersThree : ordersFours) {
            String dateString = ordersThree.getTime();
            LocalDateTime dateTime = LocalDateTime.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            LocalDate date = dateTime.toLocalDate();

            double value = ordersThree.getData().doubleValue();
            sumMap.put(date, sumMap.getOrDefault(date, 0.0) + value);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        sumMap.forEach((date, sum) -> {
            Map<String, Object> map = new HashMap<>();
            map.put("date", date.format(formatter));
            map.put("value", sum);
            result.add(map);
        });

        return ResponseEntity.ok().body(Collections.singletonMap("data", result));
    }
}
