package com.example.springboot.controller;

import com.example.springboot.entity.OrdersFour;
import com.example.springboot.entity.OrdersThree;
import com.example.springboot.service.OrdersFourService;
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
public class OrdersThreeYearController {

    @Resource
    OrdersThreeService ordersThreeService;
    @GetMapping("/getMonthlyMinMaxData4")
    public ResponseEntity<Map<String, Object>> getMonthlyMinMaxData4(@RequestParam("year") int year) {
        Map<String, Double> sumMap = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (int month = 1; month <= 12; month++) {
            LocalDateTime startDateTime = LocalDateTime.of(year, month, 1, 0, 0, 0);
            LocalDateTime endDateTime = startDateTime.plusMonths(1).minusSeconds(1);

            List<OrdersThree> ordersThrees = ordersThreeService.findByDateRange(startDateTime, endDateTime);
            double sum = ordersThrees.stream().mapToDouble(ordersFour -> ordersFour.getData().doubleValue()).sum();
            sumMap.put(String.format("%d-%02d", year, month), sum);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        sumMap.forEach((date, sum) -> {
            Map<String, Object> map = new HashMap<>();
            map.put("date", date);
            map.put("value", sum);
            result.add(map);
        });

        return ResponseEntity.ok().body(Collections.singletonMap("data", result));
    }
}
