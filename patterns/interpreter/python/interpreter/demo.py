from interpreter.rule_parser import RuleParser
from interpreter.telemetry_reading import TelemetryReading


def main() -> None:
    parser = RuleParser()
    rules = ["fuel < 20 or hull > 1000", "fuel < 50 and hull > 800"]
    expressions = [parser.parse(rule) for rule in rules]
    for number, rule in enumerate(rules, start=1):
        print(f"Rule {number}: {rule}")

    for reading in [
        TelemetryReading("Swift", fuel_percent=82, hull_kelvin=640),
        TelemetryReading("Swift", fuel_percent=45, hull_kelvin=900),
        TelemetryReading("Swift", fuel_percent=15, hull_kelvin=700),
    ]:
        fired = [f"rule {number}" for number, expression in enumerate(expressions, start=1) if expression.interpret(reading)]
        alert = ", ".join(fired) if fired else "no alert"
        print(f"{reading.ship}, fuel {reading.fuel_percent}%, hull {reading.hull_kelvin} K -> {alert}")

    try:
        parser.parse("fuel < 20 and")
    except ValueError as error:
        print(f'Rejected "fuel < 20 and": {error}')


if __name__ == "__main__":
    main()
