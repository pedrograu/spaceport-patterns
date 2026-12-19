package spaceport.patterns.chainofresponsibility

class AlertChain(private vararg val handlers: AlertHandler) {

    fun handle(alert: Alert): Resolution =
        handlers.firstNotNullOfOrNull { it.handle(alert) } ?: Resolution(alert, handledBy = null)
}
