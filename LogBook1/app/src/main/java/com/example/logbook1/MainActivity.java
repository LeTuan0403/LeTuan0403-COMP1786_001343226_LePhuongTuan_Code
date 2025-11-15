package com.example.logbook1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

// MainActivity – the main class that controls the calculator app
public class MainActivity extends AppCompatActivity {
    EditText etDisplay;   // Display box for showing input and results
    String input = "";    // Stores the user’s input expression

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Link this activity with its layout XML
        etDisplay = findViewById(R.id.etDisplay); // Connect EditText from the layout

        int[] nums = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
                R.id.btnDot
        };
        // When a number button is clicked, add the number to the input string
        for (int id : nums)
            findViewById(id).setOnClickListener(v -> add(((Button) v).getText().toString()));

        findViewById(R.id.btnAdd).setOnClickListener(v -> addOp("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> addOp("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> addOp("*"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> addOp("/"));
        findViewById(R.id.btnClear).setOnClickListener(v -> show(input = ""));
        findViewById(R.id.btnDelete).setOnClickListener(v -> {
            if (!input.isEmpty())
                input = input.substring(0, input.length() - 1); // remove last char
            show(input.isEmpty() ? "0" : input); // if empty, display "0"
        });

        findViewById(R.id.btnEqual).setOnClickListener(v -> calc());
    }

    private void add(String s) {
        input += s;     // Append the pressed button text to the input string
        show(input);    // Update the display
    }

    private void addOp(String op) {
        if (input.isEmpty() && !op.equals("-")) return; // cannot start with +, *, or /
        char last = input.isEmpty() ? ' ' : input.charAt(input.length() - 1);

        // If the last character is already an operator, replace it
        if ("+-*/".indexOf(last) != -1)
            input = input.substring(0, input.length() - 1);

        input += op;
        show(input);
    }

    private void show(String text) {
        etDisplay.setText(text); // Show the text on the screen
        // Move the cursor to the end of the text
        etDisplay.post(() -> etDisplay.setSelection(text.length()));
    }

    private void calc() {
        try {
            double result = eval(toRPN(tokenize(input)));
            // If the result is an integer, show it without decimal part
            String r = (result == (long) result)
                    ? String.valueOf((long) result)
                    : String.valueOf(result);

            // Display result
            show(input + " = " + r);
            input = r; // Store result as new input for further calculation
        } catch (Exception e) {
            // If an error occurs (invalid syntax, division by zero, etc.)
            show(input + " = Error");
        }
    }

    private List<String> tokenize(String expr) {
        List<String> t = new ArrayList<>();
        StringBuilder num = new StringBuilder();

        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                // Build number (including decimal)
                num.append(c);
            } else if ("+-*/".indexOf(c) != -1) {
                // Handle operators
                // Handle negative number (minus at start or after another operator)
                if (c == '-' && (i == 0 || "+-*/".indexOf(expr.charAt(i - 1)) != -1))
                    num.append(c);
                else {
                    // Finish the current number and add it to the token list
                    if (num.length() > 0) {
                        t.add(num.toString());
                        num.setLength(0);
                    }
                    // Add the operator to the token list
                    t.add(String.valueOf(c));
                }
            }
        }

        // Add the final number if exists
        if (num.length() > 0) t.add(num.toString());
        return t;
    }

    private List<String> toRPN(List<String> in) {
        List<String> out = new ArrayList<>();
        Stack<String> ops = new Stack<>();

        for (String s : in) {
            if (s.matches("-?\\d+(\\.\\d+)?")) {
                // If it's a number, add to output
                out.add(s);
            } else {
                // If it's an operator, handle precedence
                while (!ops.isEmpty() && prec(ops.peek()) >= prec(s))
                    out.add(ops.pop());
                ops.push(s);
            }
        }

        // Pop remaining operators to output
        while (!ops.isEmpty()) out.add(ops.pop());
        return out;
    }

    private int prec(String o) {
        // + and - have lower precedence (1), * and / higher (2)
        return (o.equals("+") || o.equals("-")) ? 1 : 2;
    }

    private double eval(List<String> rpn) throws Exception {
        Stack<Double> st = new Stack<>();

        for (String s : rpn) {
            if (s.matches("-?\\d+(\\.\\d+)?")) {
                // Push number to stack
                st.push(Double.parseDouble(s));
            } else {
                // Pop two operands for the operator
                double b = st.pop();
                double a = st.pop();

                // Perform the correct operation
                switch (s) {
                    case "+":
                        st.push(a + b);
                        break;
                    case "-":
                        st.push(a - b);
                        break;
                    case "*":
                        st.push(a * b);
                        break;
                    case "/":
                        if (b == 0)
                            throw new Exception("Divide by zero");
                        st.push(a / b);
                        break;
                }
            }
        }
        // Final result is on top of the stack
        return st.pop();
    }
}
