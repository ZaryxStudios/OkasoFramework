package com.zaryxstudios.okaso.scripting.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public final class ScriptExpressionEvaluator {

    private ScriptExpressionEvaluator() {
    }

    public static double evaluate(String expr, Map<String, Double> vars, double defaultValue) {
        if (expr == null) {
            return defaultValue;
        }
        String trimmed = expr.trim();
        if (trimmed.isEmpty()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(trimmed);
        } catch (NumberFormatException ignored) {
        }
        try {
            return new Parser(trimmed, vars).parse();
        } catch (RuntimeException e) {
            return defaultValue;
        }
    }

    public static boolean evaluateCondition(String conditionExpr, Map<String, Double> vars) {
        if (conditionExpr == null || conditionExpr.trim().isEmpty()) {
            return true;
        }
        String trimmed = conditionExpr.trim();
        int orIdx = trimmed.indexOf("||");
        if (orIdx > 0) {
            return evaluateCondition(trimmed.substring(0, orIdx), vars)
                    || evaluateCondition(trimmed.substring(orIdx + 2), vars);
        }
        int andIdx = trimmed.indexOf("&&");
        if (andIdx > 0) {
            return evaluateCondition(trimmed.substring(0, andIdx), vars)
                    && evaluateCondition(trimmed.substring(andIdx + 2), vars);
        }
        if (trimmed.startsWith("!") && !trimmed.startsWith("!=")) {
            return !evaluateCondition(trimmed.substring(1), vars);
        }
        String[] operators = {">=", "<=", "!=", "==", ">", "<"};
        for (String op : operators) {
            int idx = trimmed.indexOf(op);
            if (idx > 0) {
                double left = evaluate(trimmed.substring(0, idx), vars, 0.0);
                double right = evaluate(trimmed.substring(idx + op.length()), vars, 0.0);
                switch (op) {
                    case ">=":
                        return left >= right;
                    case "<=":
                        return left <= right;
                    case "!=":
                        return Math.abs(left - right) > 1e-9;
                    case "==":
                        return Math.abs(left - right) <= 1e-9;
                    case ">":
                        return left > right;
                    case "<":
                        return left < right;
                    default:
                        return false;
                }
            }
        }
        return Math.abs(evaluate(trimmed, vars, 0.0)) > 1e-9;
    }

    private static final class Parser {
        private final String input;
        private final Map<String, Double> vars;
        private int pos = -1;
        private int ch;

        private Parser(String input, Map<String, Double> vars) {
            this.input = input;
            this.vars = vars;
            nextChar();
        }

        private void nextChar() {
            ch = (++pos < input.length()) ? input.charAt(pos) : -1;
        }

        private boolean eat(int charToEat) {
            while (ch == ' ' || ch == '\t') {
                nextChar();
            }
            if (ch == charToEat) {
                nextChar();
                return true;
            }
            return false;
        }

        private double parse() {
            double x = parseExpression();
            if (pos < input.length()) {
                throw new RuntimeException("Unexpected: " + (char) ch);
            }
            return x;
        }

        private double parseExpression() {
            double x = parseTerm();
            for (;;) {
                if (eat('+')) {
                    x += parseTerm();
                } else if (eat('-')) {
                    x -= parseTerm();
                } else {
                    return x;
                }
            }
        }

        private double parseTerm() {
            double x = parseFactor();
            for (;;) {
                if (eat('*')) {
                    x *= parseFactor();
                } else if (eat('/')) {
                    double d = parseFactor();
                    x = (Math.abs(d) < 1e-12) ? 0.0 : x / d;
                } else if (eat('%')) {
                    double d = parseFactor();
                    x = (Math.abs(d) < 1e-12) ? 0.0 : x % d;
                } else {
                    return x;
                }
            }
        }

        private double parseFactor() {
            if (eat('+')) {
                return parseFactor();
            }
            if (eat('-')) {
                return -parseFactor();
            }
            double x;
            int startPos = this.pos;
            if (eat('(')) {
                x = parseExpression();
                eat(')');
            } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                while ((ch >= '0' && ch <= '9') || ch == '.') {
                    nextChar();
                }
                x = Double.parseDouble(input.substring(startPos, this.pos));
            } else if ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || ch == '_') {
                while ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || (ch >= '0' && ch <= '9') || ch == '_') {
                    nextChar();
                }
                String name = input.substring(startPos, this.pos).toLowerCase();
                if (eat('(')) {
                    List<Double> args = new ArrayList<>();
                    if (!eat(')')) {
                        do {
                            args.add(parseExpression());
                        } while (eat(','));
                        eat(')');
                    }
                    x = applyFunction(name, args);
                } else {
                    x = resolveVariable(name);
                }
            } else {
                throw new RuntimeException("Unexpected: " + (char) ch);
            }
            if (eat('^')) {
                x = Math.pow(x, parseFactor());
            }
            return x;
        }

        private double resolveVariable(String name) {
            switch (name) {
                case "pi":
                    return Math.PI;
                case "tau":
                    return Math.PI * 2.0;
                case "e":
                    return Math.E;
                default:
                    if (vars != null && vars.containsKey(name)) {
                        return vars.get(name);
                    }
                    return 0.0;
            }
        }

        private double applyFunction(String name, List<Double> args) {
            double a0 = args.isEmpty() ? 0.0 : args.get(0);
            double a1 = args.size() > 1 ? args.get(1) : 0.0;
            double a2 = args.size() > 2 ? args.get(2) : 0.0;
            switch (name) {
                case "pi":
                    return Math.PI;
                case "tau":
                    return Math.PI * 2.0;
                case "e":
                    return Math.E;
                case "sin":
                    return Math.sin(a0);
                case "cos":
                    return Math.cos(a0);
                case "tan":
                    return Math.tan(a0);
                case "abs":
                    return Math.abs(a0);
                case "sqrt":
                    return a0 < 0.0 ? 0.0 : Math.sqrt(a0);
                case "floor":
                    return Math.floor(a0);
                case "ceil":
                    return Math.ceil(a0);
                case "round":
                    return Math.round(a0);
                case "min":
                    return Math.min(a0, a1);
                case "max":
                    return Math.max(a0, a1);
                case "clamp":
                    return Math.max(a1, Math.min(a2, a0));
                case "lerp":
                    return a0 + (a1 - a0) * a2;
                case "rand":
                    return ThreadLocalRandom.current().nextDouble();
                case "randrange":
                    return a1 <= a0 ? a0 : ThreadLocalRandom.current().nextDouble(a0, a1);
                case "atan2":
                    return Math.atan2(a0, a1);
                case "pow":
                    return Math.pow(a0, a1);
                case "mod":
                    return Math.abs(a1) < 1e-12 ? 0.0 : a0 % a1;
                case "sign":
                    return Math.signum(a0);
                case "deg":
                    return Math.toDegrees(a0);
                case "rad":
                    return Math.toRadians(a0);
                case "easein":
                    return a0 * a0;
                case "easeout":
                    return 1.0 - (1.0 - a0) * (1.0 - a0);
                case "easeinout":
                    return a0 < 0.5 ? 2.0 * a0 * a0 : 1.0 - Math.pow(-2.0 * a0 + 2.0, 2.0) / 2.0;
                case "pingpong":
                    double mod = a0 % 2.0;
                    if (mod < 0.0) {
                        mod += 2.0;
                    }
                    return mod <= 1.0 ? mod : 2.0 - mod;
                case "smoothstep":
                    double denom = a1 - a0;
                    double t = Math.abs(denom) < 1e-12 ? 0.0 : Math.max(0.0, Math.min(1.0, (a2 - a0) / denom));
                    return t * t * (3.0 - 2.0 * t);
                default:
                    ScriptFunction custom = ScriptFunctionRegistry.get(name);
                    if (custom != null) {
                        double[] arr = new double[args.size()];
                        for (int i = 0; i < args.size(); i++) {
                            arr[i] = args.get(i);
                        }
                        return custom.apply(arr);
                    }
                    return 0.0;
            }
        }
    }
}
