package kh.com.loankb.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("kh.com.loankb.app.**.mapper")
public class LoankbApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoankbApplication.class, args);
    }
}
