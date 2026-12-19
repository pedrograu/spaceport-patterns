package spaceport.patterns.interpreter;

import java.util.List;

public final class RuleParser {

    public Expression parse(String rule) {
        var tokens = new Tokens(rule);
        var expression = comparison(tokens);
        while (tokens.hasNext()) {
            var connective = tokens.next("'and' or 'or'");
            expression = switch (connective) {
                case "and" -> new And(expression, comparison(tokens));
                case "or" -> new Or(expression, comparison(tokens));
                default -> throw new IllegalArgumentException("Expected 'and' or 'or' but found '" + connective + "'");
            };
        }
        return expression;
    }

    private Expression comparison(Tokens tokens) {
        var left = variable(tokens.next("a variable"));
        var operator = tokens.next("'<' or '>'");
        var right = number(tokens.next("a number"));
        return switch (operator) {
            case "<" -> new LessThan(left, right);
            case ">" -> new GreaterThan(left, right);
            default -> throw new IllegalArgumentException("Expected '<' or '>' but found '" + operator + "'");
        };
    }

    private Value variable(String token) {
        return switch (token) {
            case "fuel" -> new Fuel();
            case "hull" -> new Hull();
            default -> throw new IllegalArgumentException("Unknown variable '" + token + "'");
        };
    }

    private Value number(String token) {
        if (!token.matches("[0-9]+")) {
            throw new IllegalArgumentException("Expected a number but found '" + token + "'");
        }
        return new Constant(Integer.parseInt(token));
    }

    private static final class Tokens {

        private final List<String> tokens;
        private int position;

        Tokens(String rule) {
            this.tokens = rule.isBlank() ? List.of() : List.of(rule.strip().split("\\s+"));
        }

        boolean hasNext() {
            return position < tokens.size();
        }

        String next(String expected) {
            if (hasNext()) {
                return tokens.get(position++);
            }
            if (position == 0) {
                throw new IllegalArgumentException("Rule is empty");
            }
            throw new IllegalArgumentException("Expected " + expected + " after '" + tokens.get(position - 1) + "'");
        }
    }
}
