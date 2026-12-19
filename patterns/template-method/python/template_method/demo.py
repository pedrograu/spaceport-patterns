from template_method.preflight_checklist import HaulerPreflight, ProbePreflight


def main() -> None:
    checklists = [HaulerPreflight(), ProbePreflight()]

    for checklist in checklists:
        checklist.run()


if __name__ == "__main__":
    main()
