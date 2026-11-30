package com.example.cruddemo3;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
// 扫描 Mapper 接口，SQL 实现放在 resources/mapper/*.xml 中
@MapperScan("com.example.cruddemo3.mapper")
public class Cruddemo3Application {

    public static void main(String[] args) {
        SpringApplication.run(Cruddemo3Application.class, args);
    }
}
