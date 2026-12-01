package com.kenzie.appserver;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.mock.env.MockPropertySource;
import org.testcontainers.containers.GenericContainer;

/**
 * Points the app at a real DynamoDB for integration tests.
 * If DYNAMODB_ENDPOINT is set (for example DynamoDB Local on http://localhost:8000) it is used.
 * Otherwise a DynamoDB Local container is started with Docker.
 */
public class DynamoDbInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static GenericContainer<?> dynamoDb;

    private static synchronized String containerEndpoint() {
        if (dynamoDb == null) {
            dynamoDb = new GenericContainer<>("amazon/dynamodb-local:latest").withExposedPorts(8000);
            dynamoDb.start();
        }
        return "http://localhost:" + dynamoDb.getMappedPort(8000);
    }

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        String endpoint = System.getenv("DYNAMODB_ENDPOINT");
        if (endpoint == null || endpoint.isBlank()) {
            endpoint = containerEndpoint();
        }
        context.getEnvironment().getPropertySources().addFirst(
                new MockPropertySource("dynamodb-initializer-properties")
                        .withProperty("dynamodb.override_endpoint", "true")
                        .withProperty("dynamodb.endpoint", endpoint));
    }
}
