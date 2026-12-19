from facade.launch_sequence import LaunchSequence


def main() -> None:
    launch_sequence = LaunchSequence.on(print)

    launch_sequence.launch("Swift")

    print("Engine warning before lift-off: launch control aborts.")
    launch_sequence.abort("Swift")


if __name__ == "__main__":
    main()
