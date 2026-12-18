package P12_Gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class KalkulatorScientific extends JFrame implements ActionListener
{
    private static final Color ACTIVE_BG = new Color(205, 222, 242);

    private JLabel exprLabel;
    private JTextField displayField;

    private JButton degButton;
    private JButton feButton;
    private JButton mcButton;
    private JButton mrButton;
    private JButton mPlusButton;
    private JButton mMinusButton;
    private JButton msButton;

    private JButton trigMenuButton;
    private JButton funcMenuButton;
    private JPopupMenu trigPopup;
    private JPopupMenu funcPopup;

    private JButton[] gridButtons;
    private JButton secondButton;
    private JButton trigSecondButton;
    private JButton trigHypButton;
    private JButton[] trigFuncButtons;

    private final List<String> tokens = new ArrayList<>();
    private int openParens = 0;
    private boolean lastWasCloseParen = false;
    private boolean startNewNumber = true;
    private boolean hasError = false;

    private int angleMode = 0;
    private boolean isScientificNotation = false;
    private boolean isSecond = false;
    private boolean isHyp = false;

    private double memoryValue = 0;
    private boolean hasMemory = false;

    private static final String[] ANGLE_MODES =
    {
        "DEG", "RAD", "GRAD"
    };

    private static final String[] MAIN_LABELS =
    {
        "2nd", "pi", "e", "C", "Del",
        "x^2", "1/x", "|x|", "exp", "mod",
        "sqrt", "(", ")", "n!", "/",
        "x^y", "7", "8", "9", "*",
        "10^x", "4", "5", "6", "-",
        "log", "1", "2", "3", "+",
        "ln", "+/-", "0", ".", "="
    };

    private static final String[] MAIN_CMDS =
    {
        "2nd", "pi", "e", "C", "DEL",
        "sq", "inv", "abs", "exp", "mod",
        "sqrt", "(", ")", "fact", "/",
        "pow", "7", "8", "9", "*",
        "pow10", "4", "5", "6", "-",
        "log", "1", "2", "3", "+",
        "ln", "neg", "0", ".", "="
    };

    private static final String[] TRIG_CMDS =
    {
        "sin", "cos", "tan", "sec", "csc", "cot"
    };

    private static final String[] FUNC_LABELS =
    {
        "|x|", "floor", "ceil",
        "rand", "->dms", "->deg"
    };

    private static final String[] FUNC_CMDS =
    {
        "abs", "floor", "ceil",
        "rand", "dms", "deg"
    };

    public KalkulatorScientific()
    {
        setTitle("Kalkulator Scientific");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 600);
        setMinimumSize(new Dimension(390, 540));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 6));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        exprLabel = new JLabel(" ");
        exprLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        exprLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        exprLabel.setBorder(BorderFactory.createEmptyBorder(0, 4, 2, 4));
        JPanel exprRow = new JPanel(new BorderLayout());
        exprRow.add(exprLabel, BorderLayout.CENTER);
        topSection.add(exprRow);

        displayField = new JTextField("0");
        displayField.setFont(new Font("Arial", Font.BOLD, 26));
        displayField.setHorizontalAlignment(JTextField.RIGHT);
        displayField.setEditable(false);
        displayField.setPreferredSize(new Dimension(0, 54));
        topSection.add(displayField);

        JPanel modeRow = new JPanel(new GridLayout(1, 5, 6, 4));
        modeRow.setBorder(BorderFactory.createEmptyBorder(6, 0, 2, 0));
        degButton = createTopButton("DEG", "ANGLE_MODE");
        feButton = createTopButton("F-E", "FE_MODE");
        modeRow.add(degButton);
        modeRow.add(feButton);
        modeRow.add(new JLabel());
        modeRow.add(new JLabel());
        modeRow.add(new JLabel());
        topSection.add(modeRow);

        JPanel memRow = new JPanel(new GridLayout(1, 5, 6, 4));
        memRow.setBorder(BorderFactory.createEmptyBorder(2, 0, 4, 0));
        mcButton = createTopButton("MC", "MC");
        mrButton = createTopButton("MR", "MR");
        mPlusButton = createTopButton("M+", "M+");
        mMinusButton = createTopButton("M-", "M-");
        msButton = createTopButton("MS", "MS");
        memRow.add(mcButton);
        memRow.add(mrButton);
        memRow.add(mPlusButton);
        memRow.add(mMinusButton);
        memRow.add(msButton);
        topSection.add(memRow);
        updateMemoryButtons();

        JPanel menuRow = new JPanel(new GridLayout(1, 2, 6, 4));
        menuRow.setBorder(BorderFactory.createEmptyBorder(2, 0, 6, 0));
        trigMenuButton = createTopButton("Trigonometry v", "OPEN_TRIG");
        funcMenuButton = createTopButton("Function v", "OPEN_FUNC");
        menuRow.add(trigMenuButton);
        menuRow.add(funcMenuButton);
        topSection.add(menuRow);

        root.add(topSection, BorderLayout.NORTH);

        JPanel buttonGrid = new JPanel(new GridLayout(7, 5, 6, 6));
        gridButtons = new JButton[MAIN_LABELS.length];

        for (int i = 0; i < MAIN_LABELS.length; i++)
        {
            JButton btn = createGridButton(MAIN_LABELS[i], MAIN_CMDS[i]);
            gridButtons[i] = btn;
            if ("2nd".equals(MAIN_CMDS[i]))
            {
                secondButton = btn;
            }
            buttonGrid.add(btn);
        }

        root.add(buttonGrid, BorderLayout.CENTER);
        add(root);

        buildTrigPopup();
        buildFuncPopup();
    }

    private JButton createTopButton(String text, String cmd)
    {
        JButton btn = new JButton(text);
        btn.setActionCommand(cmd);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusable(false);
        btn.setMargin(new Insets(4, 4, 4, 4));
        btn.addActionListener(this);
        return btn;
    }

    private JButton createGridButton(String text, String cmd)
    {
        JButton btn = new JButton(text);
        btn.setActionCommand(cmd);
        btn.setFocusable(false);
        btn.setMargin(new Insets(2, 2, 2, 2));

        boolean isDigit = cmd.length() == 1 && cmd.charAt(0) >= '0' && cmd.charAt(0) <= '9';
        if (isDigit || "=".equals(cmd))
        {
            btn.setFont(new Font("Arial", Font.BOLD, 16));
        }
        else
        {
            btn.setFont(new Font("Arial", Font.BOLD, 13));
        }

        btn.addActionListener(this);
        return btn;
    }

    private void buildTrigPopup()
    {
        trigPopup = new JPopupMenu();

        JPanel panel = new JPanel(new GridLayout(2, 4, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        trigSecondButton = createPopupButton("2nd", "2nd");
        trigHypButton = createPopupButton("hyp", "HYP");
        trigFuncButtons = new JButton[6];

        for (int i = 0; i < 6; i++)
        {
            trigFuncButtons[i] = createPopupButton(TRIG_CMDS[i], TRIG_CMDS[i]);
        }

        panel.add(trigSecondButton);
        panel.add(trigFuncButtons[0]);
        panel.add(trigFuncButtons[1]);
        panel.add(trigFuncButtons[2]);
        panel.add(trigHypButton);
        panel.add(trigFuncButtons[3]);
        panel.add(trigFuncButtons[4]);
        panel.add(trigFuncButtons[5]);

        trigPopup.add(panel);
    }

    private void buildFuncPopup()
    {
        funcPopup = new JPopupMenu();

        JPanel panel = new JPanel(new GridLayout(2, 3, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        for (int i = 0; i < FUNC_LABELS.length; i++)
        {
            panel.add(createPopupButton(FUNC_LABELS[i], FUNC_CMDS[i]));
        }

        funcPopup.add(panel);
    }

    private JButton createPopupButton(String text, String cmd)
    {
        JButton btn = createGridButton(text, cmd);
        btn.setPreferredSize(new Dimension(72, 36));
        return btn;
    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        String cmd = e.getActionCommand();

        if ("OPEN_TRIG".equals(cmd))
        {
            trigPopup.show(trigMenuButton, 0, trigMenuButton.getHeight());
            return;
        }

        if ("OPEN_FUNC".equals(cmd))
        {
            funcPopup.show(funcMenuButton, 0, funcMenuButton.getHeight());
            return;
        }

        if (trigPopup.isVisible() && !"2nd".equals(cmd) && !"HYP".equals(cmd))
        {
            trigPopup.setVisible(false);
        }
        if (funcPopup.isVisible())
        {
            funcPopup.setVisible(false);
        }

        if (cmd.length() == 1 && cmd.charAt(0) >= '0' && cmd.charAt(0) <= '9')
        {
            appendDigit(cmd);
            return;
        }

        switch (cmd)
        {
            case ".":
                appendDecimal();
                break;
            case "C":
                clearAll();
                break;
            case "DEL":
                backspace();
                break;
            case "neg":
                toggleSign();
                break;
            case "ANGLE_MODE":
                angleMode = (angleMode + 1) % ANGLE_MODES.length;
                degButton.setText(ANGLE_MODES[angleMode]);
                break;
            case "FE_MODE":
                isScientificNotation = !isScientificNotation;
                feButton.setBackground(isScientificNotation ? ACTIVE_BG : null);
                reformatCurrentDisplay();
                break;
            case "2nd":
                isSecond = !isSecond;
                updateSecondModeUI();
                break;
            case "HYP":
                isHyp = !isHyp;
                updateTrigLabels();
                break;
            case "MC":
                memoryValue = 0;
                hasMemory = false;
                updateMemoryButtons();
                break;
            case "MR":
                if (hasMemory)
                {
                    hasError = false;
                    lastWasCloseParen = false;
                    displayNumber(memoryValue);
                    startNewNumber = true;
                }
                break;
            case "M+":
                applyMemoryAdd(1);
                break;
            case "M-":
                applyMemoryAdd(-1);
                break;
            case "MS":
                applyMemoryStore();
                break;
            case "pi":
                insertConstant(Math.PI);
                break;
            case "e":
                insertConstant(Math.E);
                break;
            case "rand":
                insertConstant(Math.random());
                break;
            case "(":
                handleOpenParen();
                break;
            case ")":
                handleCloseParen();
                break;
            case "+":
            case "-":
            case "*":
            case "/":
            case "mod":
                handleBinaryOperator(cmd);
                break;
            case "pow":
                handleBinaryOperator(isSecond ? "yroot" : "^");
                break;
            case "log":
                if (isSecond)
                {
                    handleBinaryOperator("logbase");
                }
                else
                {
                    applyUnary("log");
                }
                break;
            case "=":
                evaluateExpression();
                break;
            default:
                applyUnary(cmd);
                break;
        }
    }

    private void updateSecondModeUI()
    {
        Color bg = isSecond ? ACTIVE_BG : null;
        secondButton.setBackground(bg);
        trigSecondButton.setBackground(bg);

        gridButtons[5].setText(isSecond ? "x^3" : "x^2");
        gridButtons[10].setText(isSecond ? "cbrt" : "sqrt");
        gridButtons[15].setText(isSecond ? "yroot" : "x^y");
        gridButtons[20].setText(isSecond ? "2^x" : "10^x");
        gridButtons[25].setText(isSecond ? "log_y" : "log");
        gridButtons[30].setText(isSecond ? "e^x" : "ln");

        updateTrigLabels();
    }

    private void updateTrigLabels()
    {
        trigHypButton.setBackground(isHyp ? ACTIVE_BG : null);
        String prefix = isSecond ? "a" : "";
        String suffix = isHyp ? "h" : "";

        for (int i = 0; i < TRIG_CMDS.length; i++)
        {
            trigFuncButtons[i].setText(prefix + TRIG_CMDS[i] + suffix);
        }
    }

    private void updateMemoryButtons()
    {
        mcButton.setEnabled(hasMemory);
        mrButton.setEnabled(hasMemory);
    }

    private void applyMemoryAdd(double sign)
    {
        if (hasError)
        {
            return;
        }
        try
        {
            double val = Double.parseDouble(displayField.getText());
            memoryValue += sign * val;
            hasMemory = true;
            startNewNumber = true;
            updateMemoryButtons();
        }
        catch (NumberFormatException ex)
        {
            showError("Error: Invalid");
        }
    }

    private void applyMemoryStore()
    {
        if (hasError)
        {
            return;
        }
        try
        {
            memoryValue = Double.parseDouble(displayField.getText());
            hasMemory = true;
            startNewNumber = true;
            updateMemoryButtons();
        }
        catch (NumberFormatException ex)
        {
            showError("Error: Invalid");
        }
    }

    private void insertConstant(double value)
    {
        hasError = false;
        lastWasCloseParen = false;
        displayNumber(value);
        startNewNumber = true;
    }

    private void appendDigit(String digit)
    {
        if (hasError || startNewNumber)
        {
            if (lastWasCloseParen)
            {
                tokens.add("*");
                lastWasCloseParen = false;
            }
            displayField.setText(digit);
            hasError = false;
            startNewNumber = false;
            return;
        }

        String current = displayField.getText();
        if ("0".equals(current))
        {
            displayField.setText(digit);
        }
        else
        {
            displayField.setText(current + digit);
        }
    }

    private void appendDecimal()
    {
        if (hasError || startNewNumber)
        {
            if (lastWasCloseParen)
            {
                tokens.add("*");
                lastWasCloseParen = false;
            }
            displayField.setText("0.");
            hasError = false;
            startNewNumber = false;
            return;
        }

        String current = displayField.getText();
        if (!current.contains("."))
        {
            displayField.setText(current + ".");
        }
    }

    private void clearAll()
    {
        tokens.clear();
        openParens = 0;
        lastWasCloseParen = false;
        startNewNumber = true;
        hasError = false;
        displayField.setText("0");
        exprLabel.setText(" ");
    }

    private void backspace()
    {
        if (hasError || startNewNumber)
        {
            displayField.setText("0");
            hasError = false;
            startNewNumber = true;
            return;
        }

        String current = displayField.getText();
        if (current.length() <= 1 || (current.length() == 2 && current.startsWith("-")))
        {
            displayField.setText("0");
            startNewNumber = true;
        }
        else
        {
            displayField.setText(current.substring(0, current.length() - 1));
        }
    }

    private void toggleSign()
    {
        if (hasError)
        {
            return;
        }
        try
        {
            double val = Double.parseDouble(displayField.getText());
            if (val != 0)
            {
                displayNumber(-val);
            }
        }
        catch (NumberFormatException ex)
        {
            showError("Error: Invalid");
        }
    }

    private void handleOpenParen()
    {
        if (hasError)
        {
            clearAll();
        }
        if (lastWasCloseParen || !startNewNumber)
        {
            tokens.add(lastWasCloseParen ? "*" : displayField.getText());
            if (!lastWasCloseParen)
            {
                tokens.add("*");
            }
        }
        tokens.add("(");
        openParens++;
        lastWasCloseParen = false;
        startNewNumber = true;
        updateExprLabel();
    }

    private void handleCloseParen()
    {
        if (hasError || openParens <= 0)
        {
            return;
        }
        if (!lastWasCloseParen)
        {
            tokens.add(displayField.getText());
        }
        tokens.add(")");
        openParens--;
        lastWasCloseParen = true;
        startNewNumber = true;
        updateExprLabel();
    }

    private void handleBinaryOperator(String op)
    {
        if (hasError)
        {
            return;
        }
        if (!lastWasCloseParen)
        {
            if (startNewNumber && !tokens.isEmpty() && isBinaryOp(tokens.get(tokens.size() - 1)))
            {
                tokens.set(tokens.size() - 1, op);
                updateExprLabel();
                return;
            }
            tokens.add(displayField.getText());
        }
        tokens.add(op);
        lastWasCloseParen = false;
        startNewNumber = true;
        updateExprLabel();
    }

    private boolean isBinaryOp(String token)
    {
        return "+".equals(token) || "-".equals(token) || "*".equals(token)
            || "/".equals(token) || "mod".equals(token) || "^".equals(token)
            || "yroot".equals(token) || "logbase".equals(token);
    }

    private void updateExprLabel()
    {
        if (tokens.isEmpty())
        {
            exprLabel.setText(" ");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tokens.size(); i++)
        {
            if (i > 0)
            {
                sb.append(' ');
            }
            sb.append(formatOpDisplay(tokens.get(i)));
        }
        exprLabel.setText(sb.toString());
    }

    private String formatOpDisplay(String token)
    {
        switch (token)
        {
            case "yroot":
                return "yroot";
            case "logbase":
                return "log_y";
            default:
                return token;
        }
    }

    private void evaluateExpression()
    {
        if (hasError)
        {
            return;
        }
        if (tokens.isEmpty())
        {
            return;
        }

        List<String> evalTokens = new ArrayList<>(tokens);
        if (!lastWasCloseParen)
        {
            evalTokens.add(displayField.getText());
        }
        for (int i = 0; i < openParens; i++)
        {
            evalTokens.add(")");
        }

        try
        {
            Parser parser = new Parser(evalTokens);
            double result = parser.parseExpression();
            if (Double.isNaN(result))
            {
                showError("Error: Domain");
                return;
            }
            if (Double.isInfinite(result))
            {
                showError("Error: Overflow");
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < evalTokens.size(); i++)
            {
                if (i > 0)
                {
                    sb.append(' ');
                }
                sb.append(formatOpDisplay(evalTokens.get(i)));
            }
            sb.append(" =");
            exprLabel.setText(sb.toString());

            displayNumber(result);
            tokens.clear();
            openParens = 0;
            lastWasCloseParen = false;
            startNewNumber = true;
        }
        catch (ArithmeticException ex)
        {
            showError(ex.getMessage());
        }
        catch (RuntimeException ex)
        {
            showError("Error: Invalid");
        }
    }

    private void applyUnary(String op)
    {
        if (hasError)
        {
            return;
        }

        try
        {
            double value = Double.parseDouble(displayField.getText());
            double result = 0;

            switch (op)
            {
                case "sq":
                    result = isSecond ? value * value * value : value * value;
                    break;
                case "inv":
                    if (value == 0)
                    {
                        showError("Error: Div by 0");
                        return;
                    }
                    result = 1.0 / value;
                    break;
                case "abs":
                    result = Math.abs(value);
                    break;
                case "floor":
                    result = Math.floor(value);
                    break;
                case "ceil":
                    result = Math.ceil(value);
                    break;
                case "dms":
                    result = toDms(value);
                    break;
                case "deg":
                    result = toDegFromDms(value);
                    break;
                case "exp":
                    result = Math.exp(value);
                    break;
                case "sqrt":
                    if (isSecond)
                    {
                        result = Math.cbrt(value);
                    }
                    else
                    {
                        if (value < 0)
                        {
                            showError("Error: Domain");
                            return;
                        }
                        result = Math.sqrt(value);
                    }
                    break;
                case "fact":
                    if (value < 0 || value != Math.floor(value))
                    {
                        showError("Error: Domain");
                        return;
                    }
                    if (value > 170)
                    {
                        showError("Error: Overflow");
                        return;
                    }
                    result = factorial((int) value);
                    break;
                case "pow10":
                    result = isSecond ? Math.pow(2, value) : Math.pow(10, value);
                    break;
                case "log":
                    if (value <= 0)
                    {
                        showError("Error: Domain");
                        return;
                    }
                    result = Math.log10(value);
                    break;
                case "ln":
                    if (isSecond)
                    {
                        result = Math.exp(value);
                    }
                    else
                    {
                        if (value <= 0)
                        {
                            showError("Error: Domain");
                            return;
                        }
                        result = Math.log(value);
                    }
                    break;
                case "sin":
                case "cos":
                case "tan":
                case "sec":
                case "csc":
                case "cot":
                    result = computeTrig(op, value);
                    break;
                default:
                    return;
            }

            if (Double.isNaN(result))
            {
                showError("Error: Domain");
                return;
            }
            if (Double.isInfinite(result))
            {
                showError("Error: Overflow");
                return;
            }

            displayNumber(result);
            lastWasCloseParen = false;
            startNewNumber = true;
        }
        catch (ArithmeticException ex)
        {
            showError(ex.getMessage());
        }
        catch (NumberFormatException ex)
        {
            showError("Error: Invalid");
        }
    }

    private double computeTrig(String fn, double value)
    {
        if (!isHyp && !isSecond)
        {
            double rad = toRadians(value);
            double res;
            switch (fn)
            {
                case "sin":
                    res = Math.sin(rad);
                    break;
                case "cos":
                    res = Math.cos(rad);
                    break;
                case "tan":
                    if (Math.abs(Math.cos(rad)) < 1e-12)
                    {
                        throw new ArithmeticException("Error: Domain");
                    }
                    res = Math.tan(rad);
                    break;
                case "sec":
                    double c = Math.cos(rad);
                    if (Math.abs(c) < 1e-12)
                    {
                        throw new ArithmeticException("Error: Div by 0");
                    }
                    res = 1.0 / c;
                    break;
                case "csc":
                    double s = Math.sin(rad);
                    if (Math.abs(s) < 1e-12)
                    {
                        throw new ArithmeticException("Error: Div by 0");
                    }
                    res = 1.0 / s;
                    break;
                case "cot":
                    double t = Math.tan(rad);
                    if (Math.abs(Math.sin(rad)) < 1e-12)
                    {
                        throw new ArithmeticException("Error: Div by 0");
                    }
                    res = 1.0 / t;
                    break;
                default:
                    res = 0;
                    break;
            }
            return Math.abs(res) < 1e-15 ? 0 : res;
        }

        if (!isHyp && isSecond)
        {
            double rad;
            switch (fn)
            {
                case "sin":
                    rad = Math.asin(value);
                    break;
                case "cos":
                    rad = Math.acos(value);
                    break;
                case "tan":
                    rad = Math.atan(value);
                    break;
                case "sec":
                    if (value == 0)
                    {
                        throw new ArithmeticException("Error: Domain");
                    }
                    rad = Math.acos(1.0 / value);
                    break;
                case "csc":
                    if (value == 0)
                    {
                        throw new ArithmeticException("Error: Domain");
                    }
                    rad = Math.asin(1.0 / value);
                    break;
                case "cot":
                    rad = Math.atan(1.0 / value);
                    if (value < 0)
                    {
                        rad += Math.PI;
                    }
                    break;
                default:
                    rad = 0;
                    break;
            }
            if (Double.isNaN(rad))
            {
                throw new ArithmeticException("Error: Domain");
            }
            return fromRadians(rad);
        }

        if (isHyp && !isSecond)
        {
            switch (fn)
            {
                case "sin":
                    return Math.sinh(value);
                case "cos":
                    return Math.cosh(value);
                case "tan":
                    return Math.tanh(value);
                case "sec":
                    return 1.0 / Math.cosh(value);
                case "csc":
                    if (value == 0)
                    {
                        throw new ArithmeticException("Error: Div by 0");
                    }
                    return 1.0 / Math.sinh(value);
                case "cot":
                    if (value == 0)
                    {
                        throw new ArithmeticException("Error: Div by 0");
                    }
                    return 1.0 / Math.tanh(value);
                default:
                    return 0;
            }
        }

        switch (fn)
        {
            case "sin":
                return Math.log(value + Math.sqrt(value * value + 1.0));
            case "cos":
                if (value < 1.0)
                {
                    throw new ArithmeticException("Error: Domain");
                }
                return Math.log(value + Math.sqrt(value * value - 1.0));
            case "tan":
                if (Math.abs(value) >= 1.0)
                {
                    throw new ArithmeticException("Error: Domain");
                }
                return 0.5 * Math.log((1.0 + value) / (1.0 - value));
            case "sec":
                if (value <= 0 || value > 1.0)
                {
                    throw new ArithmeticException("Error: Domain");
                }
                return Math.log((1.0 + Math.sqrt(1.0 - value * value)) / value);
            case "csc":
                if (value == 0)
                {
                    throw new ArithmeticException("Error: Domain");
                }
                return Math.log(1.0 / value + Math.sqrt(1.0 / (value * value) + 1.0));
            case "cot":
                if (Math.abs(value) <= 1.0)
                {
                    throw new ArithmeticException("Error: Domain");
                }
                return 0.5 * Math.log((value + 1.0) / (value - 1.0));
            default:
                return 0;
        }
    }

    private double toRadians(double value)
    {
        if (angleMode == 0)
        {
            return Math.toRadians(value);
        }
        if (angleMode == 2)
        {
            return value * Math.PI / 200.0;
        }
        return value;
    }

    private double fromRadians(double rad)
    {
        if (angleMode == 0)
        {
            return Math.toDegrees(rad);
        }
        if (angleMode == 2)
        {
            return rad * 200.0 / Math.PI;
        }
        return rad;
    }

    private double toDms(double deg)
    {
        double sign = deg < 0 ? -1.0 : 1.0;
        double abs = Math.abs(deg);
        double d = Math.floor(abs);
        double remMin = (abs - d) * 60.0;
        double m = Math.floor(remMin);
        double s = (remMin - m) * 60.0;
        return sign * (d + m / 100.0 + s / 10000.0);
    }

    private double toDegFromDms(double dms)
    {
        double sign = dms < 0 ? -1.0 : 1.0;
        double abs = Math.abs(dms);
        double d = Math.floor(abs);
        double mPart = (abs - d) * 100.0;
        double m = Math.floor(mPart);
        double s = (mPart - m) * 100.0;
        return sign * (d + m / 60.0 + s / 3600.0);
    }

    private double factorial(int n)
    {
        double res = 1;
        for (int i = 2; i <= n; i++)
        {
            res *= i;
        }
        return res;
    }

    private void reformatCurrentDisplay()
    {
        if (hasError)
        {
            return;
        }
        try
        {
            double val = Double.parseDouble(displayField.getText());
            displayNumber(val);
        }
        catch (NumberFormatException ex)
        {
        }
    }

    private void displayNumber(double value)
    {
        if (value == 0)
        {
            displayField.setText(isScientificNotation ? "0.e+0" : "0");
            return;
        }

        if (isScientificNotation)
        {
            DecimalFormatSymbols syms = new DecimalFormatSymbols(Locale.US);
            DecimalFormat df = new DecimalFormat("0.##########E0", syms);
            displayField.setText(df.format(value));
            return;
        }

        if (value == Math.rint(value) && Math.abs(value) <= 9e15)
        {
            displayField.setText(String.valueOf((long) value));
        }
        else
        {
            displayField.setText(String.valueOf(value));
        }
    }

    private void showError(String message)
    {
        displayField.setText(message);
        tokens.clear();
        openParens = 0;
        lastWasCloseParen = false;
        startNewNumber = true;
        hasError = true;
    }

    private static class Parser
    {
        private final List<String> tokens;
        private int pos = 0;

        public Parser(List<String> tokens)
        {
            this.tokens = tokens;
        }

        public double parseExpression()
        {
            double left = parseTerm();
            while (pos < tokens.size())
            {
                String op = tokens.get(pos);
                if ("+".equals(op) || "-".equals(op))
                {
                    pos++;
                    double right = parseTerm();
                    left = "+".equals(op) ? left + right : left - right;
                }
                else
                {
                    break;
                }
            }
            return left;
        }

        private double parseTerm()
        {
            double left = parsePower();
            while (pos < tokens.size())
            {
                String op = tokens.get(pos);
                if ("*".equals(op) || "/".equals(op) || "mod".equals(op))
                {
                    pos++;
                    double right = parsePower();
                    if ("*".equals(op))
                    {
                        left *= right;
                    }
                    else
                    {
                        if (right == 0)
                        {
                            throw new ArithmeticException("Error: Div by 0");
                        }
                        left = "/".equals(op) ? left / right : left % right;
                    }
                }
                else
                {
                    break;
                }
            }
            return left;
        }

        private double parsePower()
        {
            double left = parsePrimary();
            if (pos < tokens.size())
            {
                String op = tokens.get(pos);
                if ("^".equals(op) || "yroot".equals(op) || "logbase".equals(op))
                {
                    pos++;
                    double right = parsePower();
                    if ("^".equals(op))
                    {
                        return Math.pow(left, right);
                    }
                    if ("yroot".equals(op))
                    {
                        if (right == 0)
                        {
                            throw new ArithmeticException("Error: Div by 0");
                        }
                        return Math.pow(left, 1.0 / right);
                    }
                    if (left <= 0 || right <= 0 || right == 1)
                    {
                        throw new ArithmeticException("Error: Domain");
                    }
                    return Math.log(left) / Math.log(right);
                }
            }
            return left;
        }

        private double parsePrimary()
        {
            if (pos >= tokens.size())
            {
                throw new IllegalArgumentException("Unexpected end");
            }
            String token = tokens.get(pos++);
            if ("(".equals(token))
            {
                double val = parseExpression();
                if (pos < tokens.size() && ")".equals(tokens.get(pos)))
                {
                    pos++;
                }
                return val;
            }
            return Double.parseDouble(token);
        }
    }

    public String getDisplayText()
    {
        return displayField.getText();
    }

    public void pressCommand(String cmd)
    {
        actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, cmd));
    }

    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(new Runnable()
        {
            @Override
            public void run()
            {
                new KalkulatorScientific().setVisible(true);
            }
        });
    }
}
