package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ListLimitTest {

    private static final Clock FIXED = Clock.fixed(
            Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);

    @TempDir
    Path tempDir;

    private Journal journal(Path file) {
        return new Journal(file, FIXED);
    }

    @Test
    void listWithLimitReturnsLastNEntries() throws Exception {
        Path file = tempDir.resolve("journal.txt");
        Files.write(file, List.of(
                "[2026-01-01T00:00:00Z] Первая",
                "[2026-01-01T00:01:00Z] Вторая",
                "[2026-01-01T00:02:00Z] Третья"
        ), StandardCharsets.UTF_8);

        List<String> result = journal(file).list(2);

        assertEquals(2, result.size());
        assertTrue(result.get(0).contains("Вторая"));
        assertTrue(result.get(1).contains("Третья"));
    }

    @Test
    void listWithLimitGreaterThanSizeReturnsAll() throws Exception {
        Path file = tempDir.resolve("journal.txt");
        Files.write(file, List.of(
                "[2026-01-01T00:00:00Z] Первая",
                "[2026-01-01T00:01:00Z] Вторая"
        ), StandardCharsets.UTF_8);

        List<String> result = journal(file).list(5);

        assertEquals(2, result.size());
    }

    @Test
    void listWithEmptyJournalReturnsEmpty() throws Exception {
        Path file = tempDir.resolve("missing.txt");
        List<String> result = journal(file).list(5);
        assertTrue(result.isEmpty());
    }

    @Test
    void listWithInvalidLimitThrows() {
        Path file = tempDir.resolve("journal.txt");
        Journal j = journal(file);
        assertThrows(IllegalArgumentException.class, () -> j.list(0));
        assertThrows(IllegalArgumentException.class, () -> j.list(-1));
    }

    @Test
    void listWithoutLimitReturnsAll() throws Exception {
        Path file = tempDir.resolve("journal.txt");
        Files.write(file, List.of(
                "[2026-01-01T00:00:00Z] Первая",
                "[2026-01-01T00:01:00Z] Вторая"
        ), StandardCharsets.UTF_8);

        List<String> result = journal(file).list(null);
        assertEquals(2, result.size());
    }
}