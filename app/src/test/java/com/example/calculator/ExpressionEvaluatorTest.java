package com.example.calculator;

import org.junit.Test;
import static org.junit.Assert.*;

public class ExpressionEvaluatorTest {

    @Test
    public void testBasicAddition() {
        assertEquals("5", ExpressionEvaluator.evaluate("2+3"));
    }

    @Test
    public void testBasicSubtraction() {
        assertEquals("7", ExpressionEvaluator.evaluate("10-3"));
        assertEquals("7", ExpressionEvaluator.evaluate("10−3"));
    }

    @Test
    public void testBasicMultiplication() {
        assertEquals("15", ExpressionEvaluator.evaluate("3*5"));
        assertEquals("15", ExpressionEvaluator.evaluate("3×5"));
    }

    @Test
    public void testBasicDivision() {
        assertEquals("4", ExpressionEvaluator.evaluate("12/3"));
        assertEquals("4", ExpressionEvaluator.evaluate("12÷3"));
    }

    @Test
    public void testOperatorPrecedence() {
        assertEquals("14", ExpressionEvaluator.evaluate("2+3*4"));
        assertEquals("20", ExpressionEvaluator.evaluate("(2+3)*4"));
    }

    @Test
    public void testDecimalEvaluation() {
        assertEquals("5.5", ExpressionEvaluator.evaluate("2.5+3"));
        assertEquals("0.75", ExpressionEvaluator.evaluate("3/4"));
    }

    @Test
    public void testDivisionByZero() {
        assertEquals("Error", ExpressionEvaluator.evaluate("5/0"));
        assertEquals("Error", ExpressionEvaluator.evaluate("12÷0"));
    }

    @Test
    public void testModulo() {
        assertEquals("1", ExpressionEvaluator.evaluate("10%3"));
    }

    @Test
    public void testEmptyAndInvalidInput() {
        assertEquals("0", ExpressionEvaluator.evaluate(""));
        assertEquals("0", ExpressionEvaluator.evaluate("   "));
        assertEquals("Error", ExpressionEvaluator.evaluate("2++3"));
        assertEquals("Error", ExpressionEvaluator.evaluate("3.1.4+2"));
    }
}
