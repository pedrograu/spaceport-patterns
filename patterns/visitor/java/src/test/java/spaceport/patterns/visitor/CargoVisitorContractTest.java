package spaceport.patterns.visitor;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.visitor.CargoFixtures.anyBulkCargo;
import static spaceport.patterns.visitor.CargoFixtures.anyHazardousCargo;
import static spaceport.patterns.visitor.CargoFixtures.anyPerishableCargo;

import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CargoVisitorContractTest {

    private static final CargoVisitor<String> KIND_OF_CARGO = new CargoVisitor<>() {

        @Override
        public String visit(BulkCargo cargo) {
            return "bulk";
        }

        @Override
        public String visit(HazardousCargo cargo) {
            return "hazardous";
        }

        @Override
        public String visit(PerishableCargo cargo) {
            return "perishable";
        }
    };

    static Stream<Arguments> cargoKinds() {
        return Stream.of(
                Arguments.of(Named.of("BulkCargo", anyBulkCargo()), "bulk"),
                Arguments.of(Named.of("HazardousCargo", anyHazardousCargo()), "hazardous"),
                Arguments.of(Named.of("PerishableCargo", anyPerishableCargo()), "perishable"));
    }

    static Stream<Arguments> everyVisitorWithEveryCargo() {
        var visitors = Stream.<Named<CargoVisitor<?>>>of(
                Named.of("CustomsInspection", new CustomsInspection()),
                Named.of("InsuranceQuote", new InsuranceQuote()));
        return visitors.flatMap(visitor -> Stream.of(
                        Named.<Cargo>of("BulkCargo", anyBulkCargo()),
                        Named.<Cargo>of("HazardousCargo", anyHazardousCargo()),
                        Named.<Cargo>of("PerishableCargo", anyPerishableCargo()))
                .map(cargo -> Arguments.of(visitor, cargo)));
    }

    @ParameterizedTest
    @MethodSource("cargoKinds")
    void callsTheVisitMethodForItsOwnKind(Cargo underTest, String kind) {
        assertThat(underTest.accept(KIND_OF_CARGO)).isEqualTo(kind);
    }

    @ParameterizedTest
    @MethodSource("everyVisitorWithEveryCargo")
    void everyVisitorAnswersForEveryCargo(CargoVisitor<?> visitor, Cargo underTest) {
        assertThat(underTest.accept(visitor)).isNotNull();
    }
}
