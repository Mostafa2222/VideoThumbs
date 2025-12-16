package com.opencv.springboot;

import nu.pattern.OpenCV;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class OpencvApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpencvApplication.class, args);
        OpenCV.loadShared();
    }
}
