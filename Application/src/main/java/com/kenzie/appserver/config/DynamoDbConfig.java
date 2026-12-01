package com.kenzie.appserver.config;

import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import org.socialsignin.spring.data.dynamodb.repository.config.EnableDynamoDBRepositories;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Creates exactly one DynamoDB client.
 * With dynamodb.override_endpoint=true it talks to a local endpoint (DynamoDB Local).
 * Otherwise it uses the default AWS client chain.
 */
@Configuration
@EnableDynamoDBRepositories(basePackages = "com.kenzie.appserver.repositories")
public class DynamoDbConfig {

    @Bean(name = "amazonDynamoDB")
    @ConditionalOnProperty(name = "dynamodb.override_endpoint", havingValue = "true")
    public AmazonDynamoDB localAmazonDynamoDb(@Value("${dynamodb.endpoint}") String endpoint,
                                              @Value("${dynamodb.region:us-east-1}") String region) {
        return AmazonDynamoDBClientBuilder.standard()
                .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(endpoint, region))
                .build();
    }

    @Bean(name = "amazonDynamoDB")
    @ConditionalOnProperty(name = "dynamodb.override_endpoint", havingValue = "false", matchIfMissing = true)
    public AmazonDynamoDB defaultAmazonDynamoDb() {
        return AmazonDynamoDBClientBuilder.defaultClient();
    }
}
