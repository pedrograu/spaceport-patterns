import pytest

from mvc.controllers import TrainingController
from mvc.dashboard_view import DashboardView
from mvc.panels import ShipPanel, SummaryPanel


class RecordingController:
    def __init__(self) -> None:
        self.pressed: list[str] = []

    def refuel(self, ship: str) -> None:
        self.pressed.append(f"refuel {ship}")

    def raise_priority(self, ship: str) -> None:
        self.pressed.append(f"raise {ship}")


@pytest.fixture
def model(a_model, a_ship):
    return a_model(
        a_ship(name="Swift", fuel_percent=40, priority=1),
        a_ship(name="Ore Mule", fuel_percent=35, priority=2),
    )


@pytest.fixture
def recording():
    return RecordingController()


@pytest.fixture
def screen():
    return []


class TestAsAComposite:
    def test_renders_every_panel_in_order(self, model, recording, screen):
        under_test = DashboardView(
            model, recording, screen.append, SummaryPanel(), ShipPanel("Swift"), ShipPanel("Ore Mule")
        )

        assert under_test.render(model.ships) == [
            "Fuel dashboard | low on fuel: 2 of 2",
            "Swift    |  40% fuel | priority 1",
            "Ore Mule |  35% fuel | priority 2",
        ]

    def test_renders_a_dashboard_nested_inside_another(self, model, recording, screen):
        inner = DashboardView(model, recording, screen.append, ShipPanel("Ore Mule"))
        under_test = DashboardView(model, recording, screen.append, SummaryPanel(), inner)

        assert under_test.render(model.ships) == [
            "Fuel dashboard | low on fuel: 2 of 2",
            "Ore Mule |  35% fuel | priority 2",
        ]

    def test_renders_nothing_without_panels(self, model, recording, screen):
        under_test = DashboardView(model, recording, screen.append)

        assert under_test.render(model.ships) == []


class TestAsAnObserver:
    @pytest.fixture
    def under_test(self, model, recording, screen):
        return DashboardView(model, recording, screen.append, ShipPanel("Swift"))

    def test_draws_the_model_on_the_screen(self, under_test, screen):
        under_test.draw()

        assert screen == ["Swift    |  40% fuel | priority 1"]

    def test_redraws_when_the_model_changes(self, under_test, model, screen):
        model.subscribe(under_test.draw)

        model.refuel("Swift")

        assert screen == ["Swift    | 100% fuel | priority 1"]


class TestWhenTheOperatorPressesAButton:
    @pytest.fixture
    def under_test(self, model, recording, screen):
        return DashboardView(model, recording, screen.append)

    def test_passes_a_refuel_to_the_controller(self, under_test, recording):
        under_test.refuel_pressed("Swift")

        assert recording.pressed == ["refuel Swift"]

    def test_passes_a_priority_raise_to_the_controller(self, under_test, recording):
        under_test.raise_priority_pressed("Ore Mule")

        assert recording.pressed == ["raise Ore Mule"]

    def test_uses_the_new_controller_after_a_switch(self, under_test, recording, model):
        log = []
        under_test.controller = TrainingController(model, log.append)

        under_test.refuel_pressed("Swift")

        assert recording.pressed == []
        assert len(log) == 1
