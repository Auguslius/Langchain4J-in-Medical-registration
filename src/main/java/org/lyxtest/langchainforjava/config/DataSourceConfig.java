package org.lyxtest.langchainforjava.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import jakarta.annotation.PostConstruct;
import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    // MySQL 关键配置信息
    private static final String DRIVER_CLASS_NAME = "com.mysql.cj.jdbc.Driver";
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/medical_assistant?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8&allowPublicKeyRetrieval=true&useSSL=false";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "123456";
    
    // 从配置文件读取连接池配置
    @Value("${spring.datasource.hikari.minimum-idle:5}")
    private int minIdle;
    
    @Value("${spring.datasource.hikari.maximum-pool-size:20}")
    private int maxPoolSize;
    
    @Value("${spring.datasource.hikari.connection-timeout:30000}")
    private long connectionTimeout;
    
    @Value("${spring.datasource.hikari.idle-timeout:600000}")
    private long idleTimeout;

    @PostConstruct
    public void printConfig() {
        System.out.println("=== MySQL 数据源配置 ===");
        System.out.println("数据库: " + JDBC_URL);
        System.out.println("用户名: " + USERNAME);
        System.out.println("连接池大小: " + minIdle + " - " + maxPoolSize);
        System.out.println("连接超时: " + connectionTimeout + "ms");
        System.out.println("================================");
    }

    @Bean
    @Primary
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();
        
        // 基本配置
        config.setDriverClassName(DRIVER_CLASS_NAME);
        config.setJdbcUrl(JDBC_URL);
        config.setUsername(USERNAME);
        config.setPassword(PASSWORD);
        
        // 连接池关键配置（从配置文件读取）
        config.setPoolName("HikariCP-MySQL");
        config.setMinimumIdle(minIdle);
        config.setMaximumPoolSize(maxPoolSize);
        config.setConnectionTimeout(connectionTimeout);
        config.setIdleTimeout(idleTimeout);
        config.setConnectionTestQuery("SELECT 1");
        
        System.out.println("✅ MySQL 数据源创建成功");
        
        return new HikariDataSource(config);
    }
} 