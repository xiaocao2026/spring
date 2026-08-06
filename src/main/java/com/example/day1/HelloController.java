package com.example.day1;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController//负责接待http请求
public class HelloController {
    @GetMapping("/Hello")//访问这个就用下面方法处理
    public String hello(@RequestParam String name) {//取name值
        return "Hello " + name+"这是第一个";
    }
}
