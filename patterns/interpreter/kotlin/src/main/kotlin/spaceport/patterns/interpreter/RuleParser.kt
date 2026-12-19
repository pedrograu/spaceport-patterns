package spaceport.patterns.interpreter

class RuleParser {

    fun parse(rule: String): Expression {
        val tokens = Tokens(rule)
        var expression = comparison(tokens)
        while (tokens.hasNext()) {
            expression = when (val connective = tokens.next("'and' or 'or'")) {
                "and" -> expression and comparison(tokens)
                "or" -> expression or comparison(tokens)
                else -> throw IllegalArgumentException("Expected 'and' or 'or' but found '$connective'")
            }
        }
        return expression
    }

    private fun comparison(tokens: Tokens): Expression {
        val left = variable(tokens.next("a variable"))
        val operator = tokens.next("'<' or '>'")
        val right = number(tokens.next("a number"))
        return when (operator) {
            "<" -> LessThan(left, right)
            ">" -> GreaterThan(left, right)
            else -> throw IllegalArgumentException("Expected '<' or '>' but found '$operator'")
        }
    }

    private fun variable(token: String): Value = when (token) {
        "fuel" -> Fuel
        "hull" -> Hull
        else -> throw IllegalArgumentException("Unknown variable '$token'")
    }

    private fun number(token: String): Value {
        require(token.matches(Regex("[0-9]+"))) { "Expected a number but found '$token'" }
        return Constant(token.toInt())
    }

    private class Tokens(rule: String) {

        private val tokens = rule.split(Regex("\\s+")).filter { it.isNotEmpty() }
        private var position = 0

        fun hasNext() = position < tokens.size

        fun next(expected: String): String {
            require(position > 0 || hasNext()) { "Rule is empty" }
            require(hasNext()) { "Expected $expected after '${tokens[position - 1]}'" }
            return tokens[position++]
        }
    }
}
