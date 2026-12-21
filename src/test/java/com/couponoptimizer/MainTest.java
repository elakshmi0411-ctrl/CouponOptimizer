
package com.couponoptimizer;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import com.couponoptimizer.app.Main;

public class MainTest {

    private String runMain(String input) throws Exception {

        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;

        ByteArrayInputStream testIn =
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));

        ByteArrayOutputStream testOut = new ByteArrayOutputStream();

        try (PrintStream capturedOut =
                     new PrintStream(testOut, true, StandardCharsets.UTF_8)) {

            System.setIn(testIn);
            System.setOut(capturedOut);

            Main.main(new String[] {});

        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        return testOut.toString(StandardCharsets.UTF_8);
    }

    // Test 1: Verify empty cart
    @Test
    public void testEmptyCart() throws Exception {

        String output = runMain("0\n");

        assertTrue(output.contains("Your cart is empty."));
    }

    // Test 2: Verify invalid product ID
    @Test
    public void testInvalidProductId() throws Exception {

        String output = runMain("99\n0\n");

        assertTrue(output.contains("Invalid product ID."));
    }

    // Test 3: Verify invalid quantity
    @Test
    public void testInvalidQuantity() throws Exception {

        String output = runMain("1\n0\n0\n");

        assertTrue(output.contains("Quantity must be greater than zero."));
    }

    // Test 4: Verify valid product selection
    @Test
    public void testValidProductSelection() throws Exception {

        String output = runMain("1\n1\n0\n0\n");

        assertTrue(output.contains("Rice"));
        assertTrue(output.contains("500"));
    }
}
