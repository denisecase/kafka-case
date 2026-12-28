package edu.nwmissouri.isl.professorcase.kafka.util;

import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.ExecutionException;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.errors.TopicExistsException;

/**
 * Checks that Kafka is running and the topic is ready.
 */
public class KafkaSetup {
    // === How long to wait for Kafka before giving up (milliseconds) ===
    public static final int TIMEOUT_MS = 10_000;

    // === Connect to Kafka and create the topic if needed ===
    public static void prepareTopic(String servers, String topic) throws InterruptedException {
        System.out.println("Connecting to Kafka at " + servers);
        Properties config = new Properties();
        config.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, servers);
        config.put(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, TIMEOUT_MS);
        config.put(AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, TIMEOUT_MS);

        try (AdminClient admin = AdminClient.create(config)) {
            boolean exists;
            try {
                exists = admin.listTopics().names().get().contains(topic);
            } catch (ExecutionException e) {
                throw new AppException("Cannot reach Kafka at " + servers
                        + "\nIs Kafka running? Start it, then run this again.\nDetails: " + rootMessage(e));
            }

            if (exists) {
                System.out.println("Topic '" + topic + "' is ready.");
                return;
            }

            try {
                NewTopic newTopic = new NewTopic(topic, Optional.empty(), Optional.empty());
                admin.createTopics(List.of(newTopic)).all().get();
                System.out.println("Created topic '" + topic + "'.");
            } catch (ExecutionException e) {
                if (e.getCause() instanceof TopicExistsException) {
                    System.out.println("Topic '" + topic + "' is ready.");
                    return;
                }
                throw new AppException("Kafka is running, but could not create topic '" + topic
                        + "'.\nTopic names may use letters, numbers, '.', '_' and '-'."
                        + "\nDetails: " + rootMessage(e));
            }
        } catch (KafkaException e) {
            throw new AppException("Invalid Kafka setting BOOTSTRAP_SERVERS_CONFIG=" + servers
                    + "\nDetails: " + rootMessage(e));
        }
    }

    // === Find the underlying cause of an error ===
    public static String rootMessage(Throwable error) {
        while (error.getCause() != null) {
            error = error.getCause();
        }
        return error.getMessage();
    }
}
