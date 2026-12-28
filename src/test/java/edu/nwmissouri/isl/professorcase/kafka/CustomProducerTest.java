package edu.nwmissouri.isl.professorcase.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.apache.kafka.clients.producer.MockProducer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;

class CustomProducerTest {
    @Test
    void sendsEveryPostInOrder() throws Exception {
        MockProducer<String, String> producer =
                new MockProducer<>(true, null, new StringSerializer(), new StringSerializer());

        CustomProducer.sendPosts(producer, "test-topic", List.of("one", "two"), 0);

        assertEquals(List.of("one", "two"),
                producer.history().stream().map(record -> record.value()).toList());
    }
}
