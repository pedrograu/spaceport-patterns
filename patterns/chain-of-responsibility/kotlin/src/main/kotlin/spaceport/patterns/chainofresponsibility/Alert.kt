package spaceport.patterns.chainofresponsibility

enum class Severity { MINOR, MODERATE, SERIOUS, EMERGENCY }

data class Alert(val ship: String, val description: String, val severity: Severity)

data class Resolution(val alert: Alert, val handledBy: String?) {
    val handled: Boolean get() = handledBy != null
}
