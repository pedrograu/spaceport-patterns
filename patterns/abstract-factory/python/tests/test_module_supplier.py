import pytest

from abstract_factory.europa_modules import EuropaModules
from abstract_factory.mars_modules import MarsModules
from abstract_factory.modules import Site


class TestMarsModules:
    def test_supplies_only_modules_made_for_mars(self):
        under_test = MarsModules()

        sites = {under_test.engine().site, under_test.life_support().site, under_test.comms().site}

        assert sites == {Site.MARS}


class TestEuropaModules:
    def test_supplies_only_modules_made_for_europa(self):
        under_test = EuropaModules()

        sites = {under_test.engine().site, under_test.life_support().site, under_test.comms().site}

        assert sites == {Site.EUROPA}


SUPPLIERS = pytest.mark.parametrize(
    "under_test", [MarsModules(), EuropaModules()], ids=["MarsModules", "EuropaModules"]
)


class TestContract:
    @SUPPLIERS
    def test_supplies_modules_that_all_suit_the_same_site(self, under_test):
        sites = {under_test.engine().site, under_test.life_support().site, under_test.comms().site}

        assert len(sites) == 1

    @SUPPLIERS
    def test_supplies_new_modules_for_every_hauler(self, under_test):
        assert under_test.engine() is not under_test.engine()
        assert under_test.life_support() is not under_test.life_support()
        assert under_test.comms() is not under_test.comms()
