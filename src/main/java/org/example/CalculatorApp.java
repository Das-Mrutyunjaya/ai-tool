package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;

/**
 * A simple scientific calculator implemented with Swing. test 123
 * - Supports basic binary operations (+, -, *, /, ^)
 * - Supports unary functions (sin, cos, tan, sqrt, log10, ln, +/-)
 * - Provides Clear (C) and Backspace
 */
public class CalculatorApp {
    private JFrame frame;
    private JTextField display;

    private double storedValue = 0;
    private String pendingOp = "";
    private boolean startNewNumber = true;

    private static final DecimalFormat FORMAT = new DecimalFormat("0.##########");

    public static void createAndShowGUI() {
        CalculatorApp app = new CalculatorApp();
        app.init();
    }

    private void init() {
        frame = new JFrame("Scientific Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(6, 6));

        display = new JTextField("0");
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setEditable(false);
        display.setFont(display.getFont().deriveFont(24f));
        display.setBackground(Color.WHITE);
        frame.add(display, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(6, 5, 5, 5));

        // Row 1
        addButton(buttons, "sin", e -> applyUnary(Math::sin));
        addButton(buttons, "cos", e -> applyUnary(Math::cos));
        addButton(buttons, "tan", e -> applyUnary(Math::tan));
        addButton(buttons, "sqrt", e -> applyUnary(v -> Math.sqrt(Math.max(0, v))));
        addButton(buttons, "^", e -> applyBinary("^"));

        // Row 2
        addButton(buttons, "ln", e -> applyUnary(Math::log));
        addButton(buttons, "log", e -> applyUnary(Math::log10));
        addButton(buttons, "pi", e -> setDisplayValue(Math.PI));
        addButton(buttons, "e", e -> setDisplayValue(Math.E));
        addButton(buttons, "C", e -> clearAll());

        // Row 3
        addButton(buttons, "7", e -> appendDigit("7"));
        addButton(buttons, "8", e -> appendDigit("8"));
        addButton(buttons, "9", e -> appendDigit("9"));
        addButton(buttons, "/", e -> applyBinary("/"));
        addButton(buttons, "<-", e -> backspace());

        // Row 4
        addButton(buttons, "4", e -> appendDigit("4"));
        addButton(buttons, "5", e -> appendDigit("5"));
        addButton(buttons, "6", e -> appendDigit("6"));
        addButton(buttons, "*", e -> applyBinary("*"));
        addButton(buttons, "+/-", e -> negate());

        // Row 5
        addButton(buttons, "1", e -> appendDigit("1"));
        addButton(buttons, "2", e -> appendDigit("2"));
        addButton(buttons, "3", e -> appendDigit("3"));
        addButton(buttons, "-", e -> applyBinary("-"));
        addButton(buttons, "=", e -> calculateResult());

        // Row 6
        addButton(buttons, "0", e -> appendDigit("0"));
        addButton(buttons, ".", e -> appendDecimalPoint());
        addButton(buttons, " ", e -> {}); // spacer
        addButton(buttons, "+", e -> applyBinary("+"));
        addButton(buttons, "mod", e -> applyBinary("%"));

        frame.add(buttons, BorderLayout.CENTER);

        frame.setSize(420, 360);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void addButton(JPanel parent, String label, ActionListener listener) {
        JButton b = new JButton(label);
        b.setFont(b.getFont().deriveFont(16f));
        b.addActionListener(listener);
        parent.add(b);
    }

    private double getDisplayValue() {
        try {
            return Double.parseDouble(display.getText());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private void setDisplayValue(double v) {
        display.setText(FORMAT.format(v));
        startNewNumber = true;
    }

    private void appendDigit(String d) {
        if (startNewNumber || display.getText().equals("0")) {
            display.setText(d);
            startNewNumber = false;
        } else {
            display.setText(display.getText() + d);
        }
    }

    private void appendDecimalPoint() {
        if (startNewNumber) {
            display.setText("0.");
            startNewNumber = false;
            return;
        }
        if (!display.getText().contains(".")) {
            display.setText(display.getText() + ".");
        }
    }

    private void negate() {
        double v = getDisplayValue();
        setDisplayValue(-v);
    }

    private void clearAll() {
        storedValue = 0;
        pendingOp = "";
        display.setText("0");
        startNewNumber = true;
    }

    private void backspace() {
        if (startNewNumber) return;
        String s = display.getText();
        if (s.length() <= 1) {
            display.setText("0");
            startNewNumber = true;
        } else {
            display.setText(s.substring(0, s.length() - 1));
        }
    }

    private void applyUnary(DoubleUnary op) {
        double v = getDisplayValue();
        double res = op.apply(v);
        if (Double.isNaN(res) || Double.isInfinite(res)) {
            display.setText("Error");
            startNewNumber = true;
        } else {
            setDisplayValue(res);
        }
    }

    private void applyBinary(String op) {
        double current = getDisplayValue();
        if (!pendingOp.isEmpty()) {
            storedValue = compute(storedValue, current, pendingOp);
            display.setText(FORMAT.format(storedValue));
        } else {
            storedValue = current;
        }
        pendingOp = op;
        startNewNumber = true;
    }

    private void calculateResult() {
        double current = getDisplayValue();
        if (pendingOp.isEmpty()) return;
        double res = compute(storedValue, current, pendingOp);
        display.setText(FORMAT.format(res));
        pendingOp = "";
        storedValue = 0;
        startNewNumber = true;
    }

    private double compute(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return b == 0 ? Double.NaN : a / b;
            case "^": return Math.pow(a, b);
            case "%": return a % b;
            default: return b;
        }
    }

    @FunctionalInterface
    private interface DoubleUnary {
        double apply(double v);
    }
}


