package com.example.unappspring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 启动类。
 * 在 IDEA 中右键此类 -> Run 'UniappSpringApplication' 即可启动。
 * @SpringBootApplication 等价于 @Configuration + @EnableAutoConfiguration + @ComponentScan，
 * 会自动扫描本包及子包下的 Controller / Config。
 */
@SpringBootApplication
public class UniappSpringApplication {

    public static void main(String[] args) {

        SpringApplication.run(UniappSpringApplication.class, args);
    }
}
