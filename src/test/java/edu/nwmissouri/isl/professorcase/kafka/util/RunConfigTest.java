package edu.nwmissouri.isl.professorcase.kafka.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RunConfigTest {
    @TempDir
    Path folder;

    @Test
    void readsSettingsAndReportsMissingOnes() throws Exception {
        Path file = Files.writeString(folder.resolve("run.properties"), "TOPIC=demo\n");

        RunConfig config = RunConfig.load(file);

        assertEquals("demo", config.require("TOPIC"));
        assertThrows(AppException.class, () -> config.require("DELAY_MS"));
    }

    @Test
    void reportsMissingFile() {
        assertThrows(AppException.class, () -> RunConfig.load(folder.resolve("none.properties")));
    }
}
