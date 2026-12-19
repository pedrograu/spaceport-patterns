package spaceport.patterns.interpreter

fun interface Value {
    fun interpret(reading: TelemetryReading): Int
}

fun interface Expression {
    fun interpret(reading: TelemetryReading): Boolean
}

data object Fuel : Value {
    override fun interpret(reading: TelemetryReading) = reading.fuelPercent
}

data object Hull : Value {
    override fun interpret(reading: TelemetryReading) = reading.hullKelvin
}

data class Constant(val number: Int) : Value {
    override fun interpret(reading: TelemetryReading) = number
}

data class LessThan(val left: Value, val right: Value) : Expression {
    override fun interpret(reading: TelemetryReading) = left.interpret(reading) < right.interpret(reading)
}

data class GreaterThan(val left: Value, val right: Value) : Expression {
    override fun interpret(reading: TelemetryReading) = left.interpret(reading) > right.interpret(reading)
}

data class And(val left: Expression, val right: Expression) : Expression {
    override fun interpret(reading: TelemetryReading) = left.interpret(reading) && right.interpret(reading)
}

data class Or(val left: Expression, val right: Expression) : Expression {
    override fun interpret(reading: TelemetryReading) = left.interpret(reading) || right.interpret(reading)
}

infix fun Expression.and(other: Expression) = And(this, other)

infix fun Expression.or(other: Expression) = Or(this, other)
