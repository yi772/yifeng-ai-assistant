package com.yizhaoqi.yifengassistant.config;

import co.elastic.clients.transport.endpoints.BooleanResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import org.apache.http.ConnectionClosedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.io.StringReader;

// 实现这个接口，Spring Boot会在启动后自动执行run方法
//public interface CommandLineRunner {
//    void run(String... args) throws Exception;
//}
//
//// 应用场景：
//// 1. 数据初始化（如创建数据库表、索引）
//// 2. 预热缓存
//// 3. 检查外部服务连接
//// 4. 加载配置文件
///
/// Spring Boot启动生命周期
/// 应用启动 → @Component扫描 → Bean创建 → CommandLineRunner执行 → 应用就绪


//Spring Boot应用启动。
//
//自动执行所有CommandLineRunner的实现类，其中包含EsIndexInitializer。
//
//调用EsIndexInitializer的run方法。
//
//在run方法中，首先尝试调用initializeIndex()方法。
//
//在initializeIndex()方法中，检查Elasticsearch中是否存在名为"knowledge_base"的索引。
//
//如果索引不存在，则读取JSON映射文件（knowledge_base.json），然后使用该映射文件创建索引。创建完成后，记录日志并完成初始化。
//
//如果索引已存在，则记录日志并完成初始化。
//
//如果在执行过程中出现异常，判断是否为ConnectionClosedException（连接关闭异常）。
//
//如果是连接关闭异常，则等待5秒后重试，即重新执行initializeIndex()方法。
//
//如果重试成功，则完成初始化；如果重试再次失败，则记录错误日志并抛出异常。
//
//如果不是连接关闭异常，则直接抛出异常，并记录初始化失败。
@Component
public class EsIndexInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(EsIndexInitializer.class);

    @Autowired
    private ElasticsearchClient esClient;

    @Value("classpath:es-mappings/knowledge_base.json") // 加载 JSON 文件
    private org.springframework.core.io.Resource mappingResource;

    @Override
    public void run(String... args) throws Exception {
        try {
            initializeIndex();
        } catch (Exception exception) {
            // 特别处理连接关闭异常，尝试重新连接
            if (exception instanceof ConnectionClosedException || (exception.getCause() != null && exception.getCause() instanceof ConnectionClosedException)) {
                logger.error("Elasticsearch连接已关闭，等待5秒后重试...");
                try {
                    Thread.sleep(5000); // 等待5秒后重试
                    // 重新尝试初始化索引
                    initializeIndex();
                } catch (Exception retryException) {
                    logger.error("重试初始化索引失败，请检查Elasticsearch连接配置，比如说是否开启了 HTTPS 模式: {}", retryException.getMessage());
                    throw new RuntimeException("初始化索引失败，重试也未能成功", retryException);
                }
            } else {
                throw new RuntimeException("初始化索引失败", exception);
            }
        }
    }

    /**
     * 初始化索引的核心逻辑
     * @throws Exception
     */
    private void initializeIndex() throws Exception {
        // 检查索引是否存在
        BooleanResponse existsResponse = esClient.indices().exists(ExistsRequest.of(e -> e.index("knowledge_base")));
        if (!existsResponse.value()) {
            createIndex();
        } else {
            logger.info("索引 'knowledge_base' 已存在");
        }
    }

    /**
     * 创建索引
     * @throws Exception
     */
    private void createIndex() throws Exception {
        // 读取 JSON 文件内容
        String mappingJson = new String(Files.readAllBytes(mappingResource.getFile().toPath()), StandardCharsets.UTF_8);

        // 创建索引并应用映射
        CreateIndexRequest createIndexRequest = CreateIndexRequest.of(c -> c
                .index("knowledge_base") // 索引名称
                .withJson(new StringReader(mappingJson)) // 使用 JSON 文件定义映射
        );
        esClient.indices().create(createIndexRequest);
        logger.info("索引 'knowledge_base' 已创建");
    }
}