package com.example.mobileapp;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.CrossOrigin;

@SpringBootApplication
@CrossOrigin(origins = "http://localhost:3000")
public class MobileAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(MobileAppApplication.class, args);
        System.out.println("手机应用后端服务启动成功！");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("API测试: http://localhost:8080/hello");
    }

}