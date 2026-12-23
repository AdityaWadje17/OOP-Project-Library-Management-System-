package com.library.demo;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DemoTest {
    @Test
    void theDemoRunsIssueReturnAndWaitlist() {
        var output = new ByteArrayOutputStream();

        new Demo(new PrintStream(output, true, StandardCharsets.UTF_8)).run();

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("CopyReturned: Clean Code [CC-1] by Asha, charged ₹20"), text);
        assertTrue(text.contains("CopyIssued: Clean Code [CC-1] to Meera"), text);
    }
}
