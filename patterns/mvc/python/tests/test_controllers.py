import pytest

from mvc.controllers import LiveController, TrainingController


@pytest.fixture
def ore_mule(a_ship):
    return a_ship(name="Ore Mule", fuel_percent=35, priority=2)


@pytest.fixture
def model(a_model, ore_mule):
    return a_model(ore_mule)


class TestLive:
    def test_refuels_the_ship_in_the_model(self, model):
        under_test = LiveController(model)

        under_test.refuel("Ore Mule")

        assert model.ship("Ore Mule").fuel_percent == 100

    def test_raises_the_priority_in_the_model(self, model):
        under_test = LiveController(model)

        under_test.raise_priority("Ore Mule")

        assert model.ship("Ore Mule").priority == 1


class TestTraining:
    def test_logs_the_refuel_it_would_do(self, model):
        log = []
        under_test = TrainingController(model, log.append)

        under_test.refuel("Ore Mule")

        assert log == ["training: would refuel Ore Mule from 35%"]

    def test_leaves_the_model_unchanged_when_refuelling(self, model, ore_mule):
        under_test = TrainingController(model, lambda line: None)

        under_test.refuel("Ore Mule")

        assert model.ship("Ore Mule") == ore_mule

    def test_logs_the_priority_raise_it_would_do(self, model):
        log = []
        under_test = TrainingController(model, log.append)

        under_test.raise_priority("Ore Mule")

        assert log == ["training: would raise the priority of Ore Mule from 2"]

    def test_leaves_the_model_unchanged_when_raising_the_priority(self, model, ore_mule):
        under_test = TrainingController(model, lambda line: None)

        under_test.raise_priority("Ore Mule")

        assert model.ship("Ore Mule") == ore_mule


class TestContract:
    @pytest.fixture(params=["live", "training"])
    def under_test(self, request, a_model, any_ship):
        model = a_model(any_ship)
        controllers = {
            "live": lambda: LiveController(model),
            "training": lambda: TrainingController(model, lambda line: None),
        }
        return controllers[request.param]()

    def test_rejects_refuelling_an_unknown_ship(self, under_test):
        with pytest.raises(ValueError, match="^Unknown ship: Lookout$"):
            under_test.refuel("Lookout")

    def test_rejects_raising_the_priority_of_an_unknown_ship(self, under_test):
        with pytest.raises(ValueError, match="^Unknown ship: Lookout$"):
            under_test.raise_priority("Lookout")
