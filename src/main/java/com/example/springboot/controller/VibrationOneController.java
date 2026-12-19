package com.example.springboot.controller;

import cn.hutool.core.lang.Dict;
import com.example.springboot.common.Result;
import com.example.springboot.entity.OrdersOne;
import com.example.springboot.entity.VibrationOne;
import com.example.springboot.service.OrdersOneService;
import com.example.springboot.service.VibrationOneService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
public class VibrationOneController {

    @Resource
    VibrationOneService vibrationOneService;

    @GetMapping("/vibration1")
    public Result vibration1(@RequestParam("date") String date) {
        // 将日期字符串转换为 LocalDateTime
        LocalDateTime startDateTime = LocalDateTime.parse(date + " 00:00:00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        LocalDateTime endDateTime = startDateTime.plusDays(1);

        // 查询指定日期范围内的所有数据
        List<VibrationOne> list = vibrationOneService.findByDateRange(startDateTime, endDateTime);

        // 将查询到的数据转换为 Dict 列表
        List<Dict> lineList = list.stream()
                .map(orders -> Dict.create().set("date", orders.getTime()).set("value", String.format("%.4f", orders.getData())))
                .collect(Collectors.toList());

        return Result.success(Dict.create().set("line", lineList));
    }


    // 生成指定日期内所有分钟的列表
    private List<String> generateAllMinutes(String date) {
        LocalDateTime startDateTime = LocalDateTime.parse(date + " 00:00:00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        LocalDateTime endDateTime = startDateTime.plusDays(1);

        List<String> allMinutes = new ArrayList<>();
        LocalDateTime currentDateTime = startDateTime;
        while (currentDateTime.isBefore(endDateTime)) {
            allMinutes.add(currentDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            currentDateTime = currentDateTime.plusMinutes(1);
        }

        return allMinutes;
    }

}
