package com.example.calculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class ExpressionEvaluator {

    public static final String ERROR_MSG = "Error";

    /**
     * Evaluates a mathematical expression string and returns formatted output or "Error".
     */
    public static String evaluate(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return "0";
        }

        try {
            // Clean up unicode operators
            String sanitized = expression
                    .replace('×', '*')
                    .replace('÷', '/')
                    .replace('−', '-')
                    .replaceAll("\\s+", "");

            List<String> tokens = tokenize(sanitized);
            if (tokens.isEmpty()) {
                return "0";
            }

            double result = parseAndEvaluate(tokens);
            
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                return ERROR_MSG;
            }

            return formatResult(result);

        } catch (ArithmeticException e) {
            return ERROR_MSG;
        } catch (Exception e) {
            return ERROR_MSG;
        }
    }

    private static List<String> tokenize(String expr) throws Exception {
        List<String> tokens = new ArrayList<>();
        int len = expr.length();
        int i = 0;

        while (i < len) {
            char c = expr.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                int dotCount = 0;
                while (i < len && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    if (expr.charAt(i) == '.') {
                        dotCount++;
                        if (dotCount > 1) {
                            throw new IllegalArgumentException("Multiple decimals in single number");
                        }
                    }
                    sb.append(expr.charAt(i));
                    i++;
                }
                tokens.add(sb.toString());
            } else if (c == '+' || c == '-' || c == '*' || c == '/' || c == '%' || c == '(' || c == ')') {
                // Check for unary minus/plus
                if ((c == '-' || c == '+') && (tokens.isEmpty() || isOperator(tokens.get(tokens.size() - 1)) || tokens.get(tokens.size() - 1).equals("("))) {
                    // It's a unary operator
                    if (c == '-') {
                        // Read the following number as negative if applicable
                        if (i + 1 < len && (Character.isDigit(expr.charAt(i + 1)) || expr.charAt(i + 1) == '.')) {
                            i++;
                            StringBuilder sb = new StringBuilder("-");
                            int dotCount = 0;
                            while (i < len && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                                if (expr.charAt(i) == '.') {
                                    dotCount++;
                                    if (dotCount > 1) {
                                        throw new IllegalArgumentException("Multiple decimals in single number");
                                    }
                                }
                                sb.append(expr.charAt(i));
                                i++;
                            }
                            tokens.add(sb.toString());
                            continue;
                        }
                    }
                }
                tokens.add(String.valueOf(c));
                i++;
            } else {
                throw new IllegalArgumentException("Invalid character: " + c);
            }
        }
        return tokens;
    }

    private static boolean isOperator(String token) {
        return token.equals("+") || token.equals("-") || token.equals("*") || token.equals("/") || token.equals("%");
    }

    private static int precedence(String op) {
        switch (op) {
            case "+":
            case "-":
                return 1;
            case "*":
            case "/":
            case "%":
                return 2;
            default:
                return -1;
        }
    }

    private static double parseAndEvaluate(List<String> tokens) throws ArithmeticException, Exception {
        Stack<Double> values = new Stack<>();
        Stack<String> ops = new Stack<>();

        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);

            if (isNumber(token)) {
                values.push(Double.parseDouble(token));
            } else if (token.equals("(")) {
                ops.push(token);
            } else if (token.equals(")")) {
                while (!ops.isEmpty() && !ops.peek().equals("(")) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                }
                if (!ops.isEmpty() && ops.peek().equals("(")) {
                    ops.pop();
                } else {
                    throw new IllegalArgumentException("Mismatched parentheses");
                }
            } else if (isOperator(token)) {
                while (!ops.isEmpty() && precedence(ops.peek()) >= precedence(token)) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                }
                ops.push(token);
            }
        }

        while (!ops.isEmpty()) {
            if (ops.peek().equals("(")) {
                throw new IllegalArgumentException("Mismatched parentheses");
            }
            values.push(applyOp(ops.pop(), values.pop(), values.pop()));
        }

        if (values.size() != 1) {
            throw new IllegalArgumentException("Invalid expression evaluation state");
        }

        return values.pop();
    }

    private static boolean isNumber(String token) {
        try {
            Double.parseDouble(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static double applyOp(String op, double b, double a) throws ArithmeticException {
        switch (op) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "*":
                return a * b;
            case "/":
                if (b == 0) {
                    throw new ArithmeticException("Division by zero");
                }
                return a / b;
            case "%":
                if (b == 0) {
                    throw new ArithmeticException("Modulo by zero");
                }
                return a % b;
            default:
                return 0;
        }
    }

    private static String formatResult(double val) {
        if (val == (long) val) {
            return String.format("%d", (long) val);
        } else {
            // Trim precision if needed to avoid precision floating artifacts
            String res = String.valueOf(val);
            if (res.length() > 12) {
                res = String.format("%.8f", val).replaceAll("0+$", "").replaceAll("\\.$", "");
            }
            return res;
        }
    }
}
