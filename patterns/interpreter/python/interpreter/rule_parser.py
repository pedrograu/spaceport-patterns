import re

from interpreter.expressions import And, Constant, Expression, Fuel, GreaterThan, Hull, LessThan, Or, Value


class RuleParser:
    def parse(self, rule: str) -> Expression:
        tokens = _Tokens(rule)
        expression = self._comparison(tokens)
        while tokens.has_next():
            match tokens.next("'and' or 'or'"):
                case "and":
                    expression = And(expression, self._comparison(tokens))
                case "or":
                    expression = Or(expression, self._comparison(tokens))
                case connective:
                    raise ValueError(f"Expected 'and' or 'or' but found '{connective}'")
        return expression

    def _comparison(self, tokens: "_Tokens") -> Expression:
        left = self._variable(tokens.next("a variable"))
        operator = tokens.next("'<' or '>'")
        right = self._number(tokens.next("a number"))
        match operator:
            case "<":
                return LessThan(left, right)
            case ">":
                return GreaterThan(left, right)
            case _:
                raise ValueError(f"Expected '<' or '>' but found '{operator}'")

    def _variable(self, token: str) -> Value:
        match token:
            case "fuel":
                return Fuel()
            case "hull":
                return Hull()
            case _:
                raise ValueError(f"Unknown variable '{token}'")

    def _number(self, token: str) -> Value:
        if not re.fullmatch(r"[0-9]+", token):
            raise ValueError(f"Expected a number but found '{token}'")
        return Constant(int(token))


class _Tokens:
    def __init__(self, rule: str) -> None:
        self._tokens = rule.split()
        self._position = 0

    def has_next(self) -> bool:
        return self._position < len(self._tokens)

    def next(self, expected: str) -> str:
        if not self.has_next():
            if self._position == 0:
                raise ValueError("Rule is empty")
            raise ValueError(f"Expected {expected} after '{self._tokens[self._position - 1]}'")
        token = self._tokens[self._position]
        self._position += 1
        return token
