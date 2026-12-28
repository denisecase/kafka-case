package edu.nwmissouri.isl.professorcase.kafka.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

class BlueskySourceTest {
    @Test
    void skipsRepostsAndBlankPosts() throws Exception {
        String json = """
                {"feed": [
                  {"post": {"record": {"text": "hello"}}},
                  {"post": {"record": {"text": "a repost"}}, "reason": {}},
                  {"post": {"record": {"text": "  "}}}
                ]}
                """;

        assertEquals(List.of("@me: hello"), BlueskySource.parsePosts(json, "me"));
    }
}
