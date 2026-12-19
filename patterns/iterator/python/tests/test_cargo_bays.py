import pytest

from iterator.cargo_bays import PriorityCargoBay, SlottedCargoBay


class TestSlottedCargoBayWhenAllSlotsAreEmpty:
    def test_yields_no_shipments(self):
        under_test = SlottedCargoBay(4)

        assert list(under_test) == []


class TestSlottedCargoBayWhenSomeSlotsAreFilled:
    def test_skips_the_empty_slots(self, a_shipment):
        under_test = SlottedCargoBay(4)
        under_test.load(1, a_shipment(name="Water ice"))
        under_test.load(3, a_shipment(name="Mining drills"))

        assert [s.name for s in under_test] == ["Water ice", "Mining drills"]

    def test_yields_shipments_in_slot_order_not_loading_order(self, a_shipment):
        under_test = SlottedCargoBay(4)
        under_test.load(3, a_shipment(name="Mining drills"))
        under_test.load(0, a_shipment(name="Water ice"))

        assert [s.name for s in under_test] == ["Water ice", "Mining drills"]

    def test_yields_the_last_shipment_loaded_into_a_slot(self, a_shipment):
        under_test = SlottedCargoBay(4)
        under_test.load(2, a_shipment(name="Water ice"))
        under_test.load(2, a_shipment(name="Mining drills"))

        assert [s.name for s in under_test] == ["Mining drills"]


class TestSlottedCargoBayWhenLoadingIntoASlotItDoesNotHave:
    def test_rejects_a_negative_slot(self, any_shipment):
        under_test = SlottedCargoBay(4)

        with pytest.raises(ValueError, match=r"^No slot -1 in a bay of 4 slots$"):
            under_test.load(-1, any_shipment)

    def test_rejects_a_slot_past_the_end(self, any_shipment):
        under_test = SlottedCargoBay(4)

        with pytest.raises(ValueError, match=r"^No slot 4 in a bay of 4 slots$"):
            under_test.load(4, any_shipment)


class TestPriorityCargoBayWhenEmpty:
    def test_yields_no_shipments(self):
        under_test = PriorityCargoBay()

        assert list(under_test) == []


class TestPriorityCargoBayWhenLoaded:
    def test_yields_the_most_urgent_shipments_first(self, a_shipment):
        under_test = PriorityCargoBay()
        under_test.load(3, a_shipment(name="Spare parts"))
        under_test.load(1, a_shipment(name="Medical supplies"))
        under_test.load(2, a_shipment(name="Survey drones"))

        assert [s.name for s in under_test] == ["Medical supplies", "Survey drones", "Spare parts"]

    def test_keeps_the_loading_order_within_a_priority(self, a_shipment):
        under_test = PriorityCargoBay()
        under_test.load(1, a_shipment(name="Medical supplies"))
        under_test.load(1, a_shipment(name="Lab samples"))

        assert [s.name for s in under_test] == ["Medical supplies", "Lab samples"]


class TestContract:
    def test_iterates_every_stored_shipment_exactly_once(self, a_bay_holding, a_shipment):
        shipments = [
            a_shipment(name="Mining drills"),
            a_shipment(name="Water ice"),
            a_shipment(name="Habitat panels"),
        ]
        under_test = a_bay_holding(shipments)

        assert sorted(under_test, key=lambda s: s.name) == sorted(shipments, key=lambda s: s.name)

    def test_yields_nothing_when_empty(self, a_bay_holding):
        under_test = a_bay_holding([])

        assert list(under_test) == []

    def test_starts_again_with_every_new_iterator(self, a_bay_holding, any_shipment):
        under_test = a_bay_holding([any_shipment])
        next(iter(under_test))

        assert list(under_test) == [any_shipment]

    def test_raises_stop_iteration_when_the_iterator_is_exhausted(self, a_bay_holding, any_shipment):
        iterator = iter(a_bay_holding([any_shipment]))
        next(iterator)

        with pytest.raises(StopIteration):
            next(iterator)
