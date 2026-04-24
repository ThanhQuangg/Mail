package com.ntq.mailserver;

//import com.ntq.mailserver.service.EmailConnectionTest;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Date;

@SpringBootApplication
public class MailserverApplication {
    public static void main(String[] args) {
        SpringApplication.run(MailserverApplication.class, args);
    }


}