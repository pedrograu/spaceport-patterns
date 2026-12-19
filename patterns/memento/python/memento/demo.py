from memento.flight_recorder import FlightRecorder
from memento.navigation_computer import NavigationComputer


def main() -> None:
    swift = NavigationComputer("Luna-Mars transfer", heading=90, fuel=120)
    recorder = FlightRecorder(swift, print)

    report(swift)
    recorder.save()

    print("Crew:     correction to heading 135, burning 50 t")
    swift.correct_course(new_heading=135, burn_tonnes=50)
    report(swift)

    recorder.restore_last()
    report(swift)


def report(swift: NavigationComputer) -> None:
    print(f"Swift:    {swift.status}")


if __name__ == "__main__":
    main()
