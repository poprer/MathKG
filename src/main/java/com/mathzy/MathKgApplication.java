package com.mathzy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.mathzy.repository.mysql")
@EnableNeo4jRepositories(basePackages = "com.mathzy.repository.neo4j")
public class MathKgApplication
{
    public static void main( String[] args )
    {
        SpringApplication.run(MathKgApplication.class,args);
    }
}
