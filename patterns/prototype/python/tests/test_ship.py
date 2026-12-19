import pytest


class TestWhenCopied:
    def test_copies_the_name_crew_and_modules(self, a_ship):
        under_test = a_ship(name="Standard courier", modules=["chemical engine", "life support"])

        copy = under_test.copy()

        assert copy == under_test

    def test_returns_a_new_ship(self, any_ship):
        under_test = any_ship

        copy = under_test.copy()

        assert copy is not under_test


class TestWhenACopyChanges:
    def test_leaves_the_prototype_modules_unchanged(self, a_ship):
        under_test = a_ship(modules=["chemical engine"])

        under_test.copy().add_module("deep-space comms")

        assert under_test.modules == ["chemical engine"]

    def test_leaves_the_prototype_name_unchanged(self, a_ship):
        under_test = a_ship(name="Standard courier")

        under_test.copy().rename("Swift")

        assert under_test.name == "Standard courier"


class TestWhenThePrototypeChanges:
    def test_leaves_earlier_copies_unchanged(self, a_ship):
        under_test = a_ship(modules=["chemical engine"])
        copy = under_test.copy()

        under_test.add_module("deep-space comms")

        assert copy.modules == ["chemical engine"]

    def test_ignores_changes_to_the_list_it_was_built_from(self, a_ship):
        modules = ["chemical engine"]
        under_test = a_ship(modules=modules)

        modules.append("deep-space comms")

        assert under_test.modules == ["chemical engine"]


class TestOnError:
    def test_rejects_a_blank_name(self, a_ship):
        with pytest.raises(ValueError, match="^A ship needs a name$"):
            a_ship(name="  ")

    def test_rejects_renaming_to_a_blank_name(self, any_ship):
        under_test = any_ship

        with pytest.raises(ValueError, match="^A ship needs a name$"):
            under_test.rename("")
