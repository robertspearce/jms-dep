package com.neasden.jmsapp.listener;

import com.neasden.jmsapp.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.localstack.LocalStackContainer;
import org.testcontainers.containers.localstack.LocalStackContainer.Service;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.CreateQueueRequest;

import java.net.URI;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Testcontainers
class SqsIntegrationTest {

    private static final String QUEUE_NAME = "mediamanager-queue";

    @Container
    static LocalStackContainer localStack = new LocalStackContainer(
            DockerImageName.parse("localstack/localstack:4.14.0"))
            .withServices(Service.SQS);

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        // Wait for LocalStack SQS to be reachable and create the queue NOW,
        // before the Spring context finishes initialization and the auto-listener starts.
        URI endpoint = localStack.getEndpointOverride(Service.SQS);
        var client = SqsClient.builder()
                .endpointOverride(endpoint)
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(localStack.getAccessKey(), localStack.getSecretKey())))
                .region(Region.of(localStack.getRegion()))
                .build();

        await().atMost(30, TimeUnit.SECONDS).until(() -> {
            try { client.listQueues(); return true; }
            catch (Exception e) { return false; }
        });

        client.createQueue(CreateQueueRequest.builder()
                .queueName(QUEUE_NAME)
                .build());

        // Now register dynamic properties for the Spring context
        registry.add("spring.cloud.aws.endpoint",
                () -> localStack.getEndpoint().toString());
        registry.add("spring.cloud.aws.sqs.endpoint",
                () -> localStack.getEndpointOverride(Service.SQS).toString());
        registry.add("spring.cloud.aws.credentials.access-key",
                () -> localStack.getAccessKey());
        registry.add("spring.cloud.aws.credentials.secret-key",
                () -> localStack.getSecretKey());
        registry.add("spring.cloud.aws.region.static",
                () -> localStack.getRegion());
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private SqsClient sqsClient;
    private String queueUrl;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM mediamanager.status");

        URI endpoint = localStack.getEndpointOverride(Service.SQS);
        sqsClient = SqsClient.builder()
                .endpointOverride(endpoint)
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(localStack.getAccessKey(), localStack.getSecretKey())))
                .region(Region.of(localStack.getRegion()))
                .build();

        queueUrl = sqsClient.getQueueUrl(b -> b.queueName(QUEUE_NAME)).queueUrl();
    }

    @Test
    void shouldProcessSqsMessageAndInsertIntoDatabase() {
        sqsClient.sendMessage(b -> b
                .queueUrl(queueUrl)
                .messageBody("{\"id\": 42}"));

        await().atMost(30, TimeUnit.SECONDS).untilAsserted(() -> {
            var rows = jdbcTemplate.queryForList(
                    "SELECT id, last_access FROM mediamanager.status WHERE id = ?", 42);
            assertThat(rows).hasSize(1);
            assertThat(rows.getFirst().get("last_access")).isNotNull();
        });
    }

    @Test
    void shouldProcessSqsMessageAndUpdateExistingRecord() {
        jdbcTemplate.update(
                "INSERT INTO mediamanager.status (id, last_access) VALUES (?, '2020-01-01 00:00:00')", 99);

        sqsClient.sendMessage(b -> b
                .queueUrl(queueUrl)
                .messageBody("{\"id\": 99}"));

        await().atMost(30, TimeUnit.SECONDS).untilAsserted(() -> {
            var rows = jdbcTemplate.queryForList(
                    "SELECT id, last_access FROM mediamanager.status WHERE id = ?", 99);
            assertThat(rows).hasSize(1);
            assertThat(rows.getFirst().get("last_access")).isNotNull();
            assertThat(rows.getFirst().get("last_access").toString()).doesNotStartWith("2020-");
        });
    }
}
