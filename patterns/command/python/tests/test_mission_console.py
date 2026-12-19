import pytest

from command.mission_console import MissionConsole


@pytest.fixture
def screen() -> list[str]:
    return []


@pytest.fixture
def under_test(screen) -> MissionConsole:
    return MissionConsole(screen.append)


class TestWhenRunning:
    def test_executes_the_command(self, under_test, a_command):
        calls = []

        under_test.run(a_command("open bay", calls))

        assert calls == ["execute open bay"]

    def test_shows_the_command_on_the_screen(self, under_test, screen, a_command):
        under_test.run(a_command("Open cargo bay", []))

        assert screen == ["Run:  Open cargo bay"]


class TestWhenUndoing:
    def test_undoes_the_last_command(self, under_test, a_command):
        calls = []
        under_test.run(a_command("open bay", calls))
        calls.clear()

        under_test.undo_last()

        assert calls == ["undo open bay"]

    def test_undoes_commands_from_newest_to_oldest(self, under_test, a_command):
        calls = []
        under_test.run(a_command("deploy panels", calls))
        under_test.run(a_command("open bay", calls))
        calls.clear()

        under_test.undo_last()
        under_test.undo_last()

        assert calls == ["undo open bay", "undo deploy panels"]

    def test_shows_the_undone_command_on_the_screen(self, under_test, screen, a_command):
        under_test.run(a_command("Open cargo bay", []))
        screen.clear()

        under_test.undo_last()

        assert screen == ["Undo: Open cargo bay"]


class TestOnError:
    def test_rejects_an_undo_before_any_command_ran(self, under_test):
        with pytest.raises(RuntimeError, match="^Nothing to undo$"):
            under_test.undo_last()

    def test_rejects_an_undo_once_every_command_is_undone(self, under_test, any_command):
        under_test.run(any_command)
        under_test.undo_last()

        with pytest.raises(RuntimeError, match="^Nothing to undo$"):
            under_test.undo_last()
