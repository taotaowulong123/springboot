package com.example.springboot.controller;

import com.example.springboot.entity.OrdersFour;
import com.example.springboot.service.OrdersFourService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
public class OrdersFourController {

    @Resource
    OrdersFourService ordersFourService;

    // 将时间字符串转换为小时数
    private int convertTimeToHour(LocalDateTime time) {
        return time.getHour();
    }

    @GetMapping("/charts4")
    public ResponseEntity<Map<String, Object>> charts4(@RequestParam("date") String dateStr) {
        if (dateStr.isEmpty()) {
            // 参数为空，返回错误提示
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("error", "日期不能为空"));
        }

        LocalDateTime startDateTime = LocalDateTime.parse(dateStr + "T00:00:00");
        LocalDateTime endDateTime = LocalDateTime.parse(dateStr + "T23:59:59");

        List<OrdersFour> ordersFours = ordersFourService.findByDateRange(startDateTime, endDateTime);
        List<Map<String, Object>> result = new ArrayList<>();
        for (OrdersFour ordersFour : ordersFours) {
            Map<String, Object> map = new HashMap<>();
            LocalDateTime time = ordersFour.getTime();
            if (time != null) {
                map.put("line", convertTimeToHour(time));
            } else {
                // 处理空值情况，这里可以设置默认值或者忽略该条数据
            }
            map.put("value", ordersFour.getData());
            result.add(map);
        }
        return ResponseEntity.ok().body(Collections.singletonMap("data", result));
    }

}
