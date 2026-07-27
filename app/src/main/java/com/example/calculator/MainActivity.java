package com.example.calculator;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvExpression;
    private TextView tvResult;
    private HorizontalScrollView scrollExpression;
    private HorizontalScrollView scrollResult;

    private final StringBuilder expressionBuilder = new StringBuilder();
    private boolean isEvaluated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bind Views
        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);
        scrollExpression = findViewById(R.id.scrollExpression);
        scrollResult = findViewById(R.id.scrollResult);

        // Setup OnClickListeners for all buttons
        setupButtonListeners();
    }

    private void setupButtonListeners() {
        int[] buttonIds = new int[]{
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
                R.id.btnDot, R.id.btnAdd, R.id.btnSubtract, R.id.btnMultiply,
                R.id.btnDivide, R.id.btnPercent, R.id.btnParens, R.id.btnClear,
                R.id.btnBackspace, R.id.btnEquals
        };

        for (int id : buttonIds) {
            View button = findViewById(id);
            if (button != null) {
                button.setOnClickListener(this);
            }
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btnClear) {
            clearAll();
        } else if (id == R.id.btnBackspace) {
            deleteLastCharacter();
        } else if (id == R.id.btnEquals) {
            evaluateFinalResult();
        } else if (id == R.id.btnDot) {
            appendDecimal();
        } else if (id == R.id.btnParens) {
            appendParenthesis();
        } else if (id == R.id.btnAdd || id == R.id.btnSubtract ||
                   id == R.id.btnMultiply || id == R.id.btnDivide ||
                   id == R.id.btnPercent) {
            MaterialButton btn = (MaterialButton) v;
            appendOperator(btn.getText().toString());
        } else {
            // Digit buttons 0-9
            MaterialButton btn = (MaterialButton) v;
            appendDigit(btn.getText().toString());
        }

        updateDisplay();
    }

    private void appendDigit(String digit) {
        if (isEvaluated) {
            expressionBuilder.setLength(0);
            isEvaluated = false;
        }
        expressionBuilder.append(digit);
        calculateLiveResult();
    }

    private void appendOperator(String op) {
        if (isEvaluated) {
            isEvaluated = false;
        }

        if (expressionBuilder.length() == 0) {
            // Allow negative sign as starting character
            if (op.equals("−") || op.equals("-")) {
                expressionBuilder.append("−");
            }
            return;
        }

        char lastChar = expressionBuilder.charAt(expressionBuilder.length() - 1);
        if (isOperatorChar(lastChar)) {
            // Replace previous operator with new operator
            expressionBuilder.setCharAt(expressionBuilder.length() - 1, op.charAt(0));
        } else if (lastChar != '.') {
            expressionBuilder.append(op);
        }
    }

    private void appendDecimal() {
        if (isEvaluated) {
            expressionBuilder.setLength(0);
            isEvaluated = false;
        }

        if (expressionBuilder.length() == 0) {
            expressionBuilder.append("0.");
            return;
        }

        char lastChar = expressionBuilder.charAt(expressionBuilder.length() - 1);
        if (isOperatorChar(lastChar) || lastChar == '(') {
            expressionBuilder.append("0.");
            return;
        }

        // Check if current number segment already has a decimal point
        String currentExpr = expressionBuilder.toString();
        int lastOpIndex = -1;
        for (int i = currentExpr.length() - 1; i >= 0; i--) {
            if (isOperatorChar(currentExpr.charAt(i)) || currentExpr.charAt(i) == '(' || currentExpr.charAt(i) == ')') {
                lastOpIndex = i;
                break;
            }
        }

        String currentSegment = currentExpr.substring(lastOpIndex + 1);
        if (!currentSegment.contains(".")) {
            expressionBuilder.append(".");
        }
    }

    private void appendParenthesis() {
        if (isEvaluated) {
            isEvaluated = false;
        }

        String expr = expressionBuilder.toString();
        int openParens = 0;
        int closeParens = 0;

        for (char c : expr.toCharArray()) {
            if (c == '(') openParens++;
            if (c == ')') closeParens++;
        }

        if (expr.isEmpty()) {
            expressionBuilder.append("(");
            return;
        }

        char lastChar = expr.charAt(expr.length() - 1);
        if (isOperatorChar(lastChar) || lastChar == '(') {
            expressionBuilder.append("(");
        } else if (openParens > closeParens) {
            expressionBuilder.append(")");
        } else {
            expressionBuilder.append("×(");
        }
        calculateLiveResult();
    }

    private void deleteLastCharacter() {
        if (isEvaluated) {
            clearAll();
            return;
        }
        if (expressionBuilder.length() > 0) {
            expressionBuilder.deleteCharAt(expressionBuilder.length() - 1);
            calculateLiveResult();
        }
    }

    private void clearAll() {
        expressionBuilder.setLength(0);
        isEvaluated = false;
        tvExpression.setText("");
        tvResult.setText("0");
        tvResult.setTextColor(getResources().getColor(R.color.text_result, getTheme()));
    }

    private void calculateLiveResult() {
        String expr = expressionBuilder.toString();
        if (expr.isEmpty()) {
            tvResult.setText("0");
            tvResult.setTextColor(getResources().getColor(R.color.text_result, getTheme()));
            return;
        }

        // Strip trailing operator for live evaluation preview
        char lastChar = expr.charAt(expr.length() - 1);
        if (isOperatorChar(lastChar) || lastChar == '.') {
            expr = expr.substring(0, expr.length() - 1);
        }

        if (expr.isEmpty()) {
            return;
        }

        String res = ExpressionEvaluator.evaluate(expr);
        if (ExpressionEvaluator.ERROR_MSG.equals(res)) {
            // Live preview doesn't show error while user is mid-typing unless it's direct evaluation
            return;
        }
        tvResult.setText(res);
        tvResult.setTextColor(getResources().getColor(R.color.text_result, getTheme()));
    }

    private void evaluateFinalResult() {
        String expr = expressionBuilder.toString();
        if (expr.isEmpty()) return;

        String res = ExpressionEvaluator.evaluate(expr);

        if (ExpressionEvaluator.ERROR_MSG.equals(res)) {
            tvResult.setText(ExpressionEvaluator.ERROR_MSG);
            tvResult.setTextColor(getResources().getColor(R.color.text_error, getTheme()));
        } else {
            tvResult.setText(res);
            tvResult.setTextColor(getResources().getColor(R.color.text_result, getTheme()));
            expressionBuilder.setLength(0);
            expressionBuilder.append(res);
            isEvaluated = true;
        }
    }

    private void updateDisplay() {
        tvExpression.setText(expressionBuilder.toString());

        // Scroll display scrollviews to the right edge to keep recent input visible
        scrollExpression.post(() -> scrollExpression.fullScroll(HorizontalScrollView.FOCUS_RIGHT));
        scrollResult.post(() -> scrollResult.fullScroll(HorizontalScrollView.FOCUS_RIGHT));
    }

    private boolean isOperatorChar(char c) {
        return c == '+' || c == '−' || c == '-' || c == '×' || c == '*' || c == '÷' || c == '/' || c == '%';
    }
}
