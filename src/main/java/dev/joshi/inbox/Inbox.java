package dev.joshi.inbox;

import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
@EnableCaching
@EnableAsync
public class Inbox {
    public static void main(String[] args){SpringApplication.run(Inbox.class,args);}
    @Bean ApplicationRunner setup(JdbcTemplate db){
        return args->{
            db.execute("CREATE EXTENSION IF NOT EXISTS vector");
            db.execute("""
                CREATE TABLE IF NOT EXISTS memories(
                  id BIGSERIAL PRIMARY KEY, account TEXT NOT NULL,
                  content TEXT NOT NULL, embedding vector(768) NOT NULL,
                  UNIQUE(account,content))
                """);
        };
    }
}
