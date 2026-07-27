package com.example.calculator;

public class TestRunner {
    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;

        passed += assertResult("Basic Addition (2+3)", ExpressionEvaluator.evaluate("2+3"), "5");
        passed += assertResult("Basic Subtraction (10-3)", ExpressionEvaluator.evaluate("10-3"), "7");
        passed += assertResult("Unicode Subtraction (10−3)", ExpressionEvaluator.evaluate("10−3"), "7");
        passed += assertResult("Basic Multiplication (3*5)", ExpressionEvaluator.evaluate("3*5"), "15");
        passed += assertResult("Unicode Multiplication (3×5)", ExpressionEvaluator.evaluate("3×5"), "15");
        passed += assertResult("Basic Division (12/3)", ExpressionEvaluator.evaluate("12/3"), "4");
        passed += assertResult("Unicode Division (12÷3)", ExpressionEvaluator.evaluate("12÷3"), "4");
        passed += assertResult("Precedence (2+3*4)", ExpressionEvaluator.evaluate("2+3*4"), "14");
        passed += assertResult("Parentheses ((2+3)*4)", ExpressionEvaluator.evaluate("(2+3)*4"), "20");
        passed += assertResult("Decimal Addition (2.5+3)", ExpressionEvaluator.evaluate("2.5+3"), "5.5");
        passed += assertResult("Decimal Division (3/4)", ExpressionEvaluator.evaluate("3/4"), "0.75");
        passed += assertResult("Division by Zero (5/0)", ExpressionEvaluator.evaluate("5/0"), "Error");
        passed += assertResult("Unicode Division by Zero (12÷0)", ExpressionEvaluator.evaluate("12÷0"), "Error");
        passed += assertResult("Modulo (10%3)", ExpressionEvaluator.evaluate("10%3"), "1");
        passed += assertResult("Empty String", ExpressionEvaluator.evaluate(""), "0");

        System.out.println("==========================================");
        System.out.println("TOTAL TESTS RUN: " + (passed + failed));
        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);
        System.out.println("==========================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static int assertResult(String testName, String actual, String expected) {
        if (expected.equals(actual)) {
            System.out.println("[PASS] " + testName + " => " + actual);
            return 1;
        } else {
            System.err.println("[FAIL] " + testName + " => Expected: " + expected + ", Got: " + actual);
            return 0;
        }
    }
}
