from chain_of_responsibility.alert import Alert, Resolution
from chain_of_responsibility.alert_handler import AlertHandler


class AlertChain:
    def __init__(self, *handlers: AlertHandler) -> None:
        self._handlers = handlers

    def handle(self, alert: Alert) -> Resolution:
        for handler in self._handlers:
            resolution = handler(alert)
            if resolution is not None:
                return resolution
        return Resolution(alert, handled_by=None)
