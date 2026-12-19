from singleton.mission_clock import mission_clock


class TestLaunchControl:
    def test_advances_the_mission_clock_by_the_burn(self, a_launch_control):
        under_test = a_launch_control
        before = mission_clock.elapsed_seconds()

        under_test.burn(30)

        assert mission_clock.elapsed_seconds() == before + 30


class TestDockingControl:
    def test_reads_the_time_launch_control_advanced(self, a_docking_control, a_launch_control):
        under_test = a_docking_control
        before = mission_clock.elapsed_seconds()

        a_launch_control.burn(30)

        assert under_test.mission_time() == f"T+{before + 30} s"

    def test_shares_its_clock_with_launch_control(self, a_docking_control, a_launch_control):
        under_test = a_docking_control

        assert under_test.clock is a_launch_control.clock
