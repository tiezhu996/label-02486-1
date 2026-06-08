package com.dormitory.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库配置类 - 单例模式
 * 使用 HikariCP 连接池管理数据库连接
 */
public class DatabaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);

    private static volatile DatabaseConfig instance;

    private final HikariDataSource dataSource;

    private DatabaseConfig() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (is == null) {
                throw new RuntimeException("无法找到 application.properties 配置文件");
            }
            props.load(is);
        } catch (IOException e) {
            logger.error("加载数据库配置文件失败", e);
            throw new RuntimeException("加载数据库配置文件失败", e);
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(props.getProperty("db.url"));
        config.setUsername(props.getProperty("db.username"));
        config.setPassword(props.getProperty("db.password"));
        config.setDriverClassName(props.getProperty("db.driver"));
        config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.size", "10")));
        config.setPoolName(props.getProperty("db.pool.name", "DormitoryPool"));
        config.setConnectionTimeout(5000);
        config.setInitializationFailTimeout(5000);

        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.addDataSourceProperty("useServerPrepStmts", "true");

        this.dataSource = new HikariDataSource(config);
        logger.info("数据库连接池初始化成功，池名称: {}", config.getPoolName());
    }

    /**
     * 获取单例实例（双重检查锁定）
     */
    public static DatabaseConfig getInstance() {
        if (instance == null) {
            synchronized (DatabaseConfig.class) {
                if (instance == null) {
                    instance = new DatabaseConfig();
                }
            }
        }
        return instance;
    }

    /**
     * 获取数据源
     */
    public static DataSource getDataSource() {
        return getInstance().dataSource;
    }

    /**
     * 获取数据库连接
     */
    public static Connection getConnection() throws SQLException {
        return getInstance().dataSource.getConnection();
    }

    /**
     * 关闭连接池
     */
    public static void close() {
        if (instance != null && instance.dataSource != null && !instance.dataSource.isClosed()) {
            instance.dataSource.close();
            logger.info("数据库连接池已关闭");
        }
    }
}
