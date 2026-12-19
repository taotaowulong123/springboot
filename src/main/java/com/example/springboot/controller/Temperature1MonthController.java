package com.example.springboot.controller;

import cn.hutool.core.lang.Dict;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Temperature1;
import com.example.springboot.service.Temperature1Service;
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
public class Temperature1MonthController {

    @Resource
    Temperature1Service temperature1Service;

    @GetMapping("/temperature100")
    public Result temperature100(@RequestParam("date") String date) {
        // 将日期字符串转换为 LocalDateTime
        LocalDateTime startDateTime = LocalDateTime.parse(date + " 00:00:00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        LocalDateTime endDateTime = startDateTime.plusDays(1);

        // 查询指定日期范围内的所有数据
        List<Temperature1> list = temperature1Service.findByDateRange(startDateTime, endDateTime);

        // 将查询到的数据转换为 Dict 列表
        List<Dict> lineList = list.stream()
                .map(orders -> Dict.create()
                        .set("date", orders.getTime())
                        .set("value", String.format("%.2f", orders.getData())))
                .collect(Collectors.toList());

        return Result.success(Dict.create().set("line", lineList));
    }

    // ✅ 补全的方法：生成指定日期内每分钟的时间字符串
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
