package com.example.simplecalculator;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView display;
    private TextView expression;
    private String input = "0";
    private String pendingOperator;
    private String lastOperator;
    private double storedValue;
    private double lastOperand;
    private boolean waitingForOperand;
    private boolean showingResult;
    private boolean hasError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        display = findViewById(R.id.display);
        expression = findViewById(R.id.expression);

        bindKeys();
        updateDisplay();
    }

    private void bindKeys() {
        View keypad = ((android.view.ViewGroup) findViewById(android.R.id.content)).getChildAt(0);
        bindButtons(keypad);
    }

    private void bindButtons(View view) {
        if (view instanceof Button) {
            Button button = (Button) view;
            button.setOnClickListener(v -> onKeyPressed(button.getText().toString()));
            return;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                bindButtons(group.getChildAt(i));
            }
        }
    }

    private void onKeyPressed(String key) {
        if (hasError && !key.equals("C")) {
            clear();
        }

        if (key.length() == 1 && key.charAt(0) >= '0' && key.charAt(0) <= '9') {
            enterDigit(key);
        } else {
            switch (key) {
                case ".":
                    enterDecimal();
                    break;
                case "C":
                    clear();
                    break;
                case "⌫":
                    deleteDigit();
                    break;
                case "+/−":
                    toggleSign();
                    break;
                case "%":
                    applyPercent();
                    break;
                case "+":
                case "−":
                case "×":
                case "÷":
                    chooseOperator(key);
                    break;
                case "=":
                    calculateResult();
                    break;
                default:
                    break;
            }
        }
        updateDisplay();
    }

    private void enterDigit(String digit) {
        if (waitingForOperand || showingResult) {
            input = digit;
            waitingForOperand = false;
            showingResult = false;
            return;
        }
        if (input.replace("-", "").replace(".", "").length() >= 12) {
            return;
        }
        input = input.equals("0") ? digit : input + digit;
    }

    private void enterDecimal() {
        if (waitingForOperand || showingResult) {
            input = "0.";
            waitingForOperand = false;
            showingResult = false;
        } else if (!input.contains(".")) {
            input += ".";
        }
    }

    private void chooseOperator(String operator) {
        double value = parseInput();
        if (pendingOperator != null && !waitingForOperand) {
            Double result = calculate(storedValue, value, pendingOperator);
            if (result == null) {
                showError();
                return;
            }
            input = format(result);
            value = result;
        }
        storedValue = value;
        pendingOperator = operator;
        lastOperator = null;
        waitingForOperand = true;
        showingResult = false;
        expression.setText(format(storedValue) + " " + operator);
    }

    private void calculateResult() {
        if (pendingOperator != null && !waitingForOperand) {
            lastOperand = parseInput();
            Double result = calculate(storedValue, lastOperand, pendingOperator);
            if (result == null) {
                showError();
                return;
            }
            input = format(result);
            lastOperator = pendingOperator;
            pendingOperator = null;
            showingResult = true;
            waitingForOperand = true;
            expression.setText("");
        } else if (lastOperator != null) {
            Double result = calculate(parseInput(), lastOperand, lastOperator);
            if (result == null) {
                showError();
                return;
            }
            input = format(result);
            showingResult = true;
            waitingForOperand = true;
        }
    }

    private Double calculate(double left, double right, String operator) {
        double result;
        switch (operator) {
            case "+":
                result = left + right;
                break;
            case "−":
                result = left - right;
                break;
            case "×":
                result = left * right;
                break;
            case "÷":
                if (right == 0) {
                    return null;
                }
                result = left / right;
                break;
            default:
                return null;
        }
        return Double.isFinite(result) ? result : null;
    }

    private void applyPercent() {
        input = format(parseInput() / 100.0);
        waitingForOperand = false;
        showingResult = false;
    }

    private void toggleSign() {
        if (!input.equals("0")) {
            input = input.startsWith("-") ? input.substring(1) : "-" + input;
        }
        showingResult = false;
    }

    private void deleteDigit() {
        if (waitingForOperand || showingResult) {
            input = "0";
            waitingForOperand = false;
            showingResult = false;
        } else if (input.length() <= 1 || (input.length() == 2 && input.startsWith("-"))) {
            input = "0";
        } else {
            input = input.substring(0, input.length() - 1);
        }
    }

    private void clear() {
        input = "0";
        storedValue = 0;
        lastOperand = 0;
        pendingOperator = null;
        lastOperator = null;
        waitingForOperand = false;
        showingResult = false;
        hasError = false;
        expression.setText("");
    }

    private void showError() {
        input = "Error";
        pendingOperator = null;
        lastOperator = null;
        hasError = true;
        waitingForOperand = true;
        expression.setText("");
    }

    private double parseInput() {
        return Double.parseDouble(input);
    }

    private String format(double value) {
        if (!Double.isFinite(value)) {
            return "Error";
        }
        if (value == 0) {
            return "0";
        }
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        DecimalFormat formatter = new DecimalFormat("0.##########", symbols);
        formatter.setGroupingUsed(false);
        return formatter.format(value);
    }

    private void updateDisplay() {
        display.setText(input);
    }
}
