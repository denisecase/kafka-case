package edu.nwmissouri.isl.professorcase.kafka.util;

import java.util.List;

/**
 * Anything that can supply messages for a producer to send.
 */
public interface PostSource {
    List<String> fetchPosts() throws InterruptedException;
}
