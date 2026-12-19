from abstract_factory.europa_modules import EuropaModules
from abstract_factory.mars_modules import MarsModules
from abstract_factory.modules import Site
from abstract_factory.ship_assembly import ShipAssembly


class TestWithAnySupplier:
    def test_fits_the_engine_the_supplier_provides(self, a_supplier, any_engine):
        under_test = ShipAssembly(a_supplier(engine=any_engine))

        hauler = under_test.build_hauler()

        assert hauler.engine is any_engine

    def test_fits_the_life_support_the_supplier_provides(self, a_supplier, any_life_support):
        under_test = ShipAssembly(a_supplier(life_support=any_life_support))

        hauler = under_test.build_hauler()

        assert hauler.life_support is any_life_support

    def test_fits_the_comms_the_supplier_provides(self, a_supplier, any_comms):
        under_test = ShipAssembly(a_supplier(comms=any_comms))

        hauler = under_test.build_hauler()

        assert hauler.comms is any_comms


class TestWithASiteSupplier:
    def test_builds_a_hauler_fit_for_mars_from_mars_modules(self, sites_of):
        under_test = ShipAssembly(MarsModules())

        hauler = under_test.build_hauler()

        assert set(sites_of(hauler)) == {Site.MARS}

    def test_builds_a_hauler_fit_for_europa_from_europa_modules(self, sites_of):
        under_test = ShipAssembly(EuropaModules())

        hauler = under_test.build_hauler()

        assert set(sites_of(hauler)) == {Site.EUROPA}
