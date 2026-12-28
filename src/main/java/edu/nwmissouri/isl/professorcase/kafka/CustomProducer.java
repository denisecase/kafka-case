package edu.nwmissouri.isl.professorcase.kafka;

import java.util.List;
import java.util.Properties;
import java.util.concurrent.ExecutionException;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.KafkaException;

import edu.nwmissouri.isl.professorcase.kafka.util.AppException;
import edu.nwmissouri.isl.professorcase.kafka.util.BlueskySource;
import edu.nwmissouri.isl.professorcase.kafka.util.KafkaSetup;
import edu.nwmissouri.isl.professorcase.kafka.util.PostSource;
import edu.nwmissouri.isl.professorcase.kafka.util.RunConfig;

/**
 * Custom Producer: reads recent Bluesky posts and sends them to Kafka.
 * Reads properties from src/main/resources/run.properties.
 */
public class CustomProducer {

    // === Run the program and report any problem clearly ===
    public static void main(String[] argv) {
        try {
            run();
        } catch (AppException e) {
            System.err.println("\nERROR: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("\nUNEXPECTED ERROR: " + e);
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void run() throws Exception {

        // === Create an input stream ===
        RunConfig run = RunConfig.load();

        // === Read the settings ===
        String topic = run.require("TOPIC");
        String handle = run.require("BLUESKY_HANDLE");
        int delayMs = run.requireNumber("DELAY_MS");
        String servers = run.require("BOOTSTRAP_SERVERS_CONFIG");
        System.out.println("TOPIC = " + topic + ", BLUESKY_HANDLE = " + handle);

        // === Set the producer properties ===
        Properties config = new Properties();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, servers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, run.require("KEY_SERIALIZER_CLASS_CONFIG"));
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, run.require("VALUE_SERIALIZER_CLASS_CONFIG"));
        config.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, KafkaSetup.TIMEOUT_MS);

        // === Check Kafka and the topic ===
        KafkaSetup.prepareTopic(servers, topic);

        // === Get the posts ===
        PostSource source = new BlueskySource(handle); // change this to use your own source
        List<String> posts = source.fetchPosts();
        System.out.println("Total: " + posts.size());
        if (posts.isEmpty()) {
            throw new AppException("No posts with text found for " + handle
                    + ". Try a different BLUESKY_HANDLE in " + run.file());
        }

        // === Remind the user to start a consumer ===
        System.out.println("==========================================");
        System.out.println("You must start a consumer to see messages.");
        System.out.println("==========================================");
        System.out.println("\nStarting custom producer..............\n");

        // === Configure the Producer ===
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(config)) {

            sendPosts(producer, topic, posts, delayMs);
        } catch (KafkaException | ExecutionException e) {
            throw new AppException("Could not send to topic '" + topic + "'.\n"
                    + "Check the serializer settings in " + run.file() + " and that Kafka is still running.\n"
                    + "Details: " + KafkaSetup.rootMessage(e));
        }
        System.out.println("\nDone. Sent " + posts.size() + " posts to topic '" + topic + "'.");
    }

    // === Send each post to the topic ===
    static void sendPosts(Producer<String, String> producer, String topic, List<String> posts, int delayMs)
            throws InterruptedException, ExecutionException {
        int i = 1;
        for (String post : posts) {
            System.out.println("Sending post number " + i++ + ". See Consumer for details.");
            producer.send(new ProducerRecord<>(topic, post)).get(); // wait so errors show up
            Thread.sleep(delayMs);
        }
    }
}
