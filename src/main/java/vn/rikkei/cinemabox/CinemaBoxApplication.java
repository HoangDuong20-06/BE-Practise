package vn.rikkei.cinemabox;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"vn.rikkei.cinemabox", "vn.rikkei.cinemabox.booking"})
public class CinemaBoxApplication {

    public static void main(String[] args) {
        SpringApplication.run(CinemaBoxApplication.class, args);
    }
}
