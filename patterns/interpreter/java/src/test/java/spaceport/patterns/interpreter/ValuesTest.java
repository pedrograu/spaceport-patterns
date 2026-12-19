package spaceport.patterns.interpreter;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.interpreter.TelemetryFixtures.aReading;
import static spaceport.patterns.interpreter.TelemetryFixtures.anyReading;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ValuesTest {

    @Nested
    class FuelValue {

        private final Value underTest = new Fuel();

        @Test
        void readsTheFuelPercent() {
            assertThat(underTest.interpret(aReading().fuelPercent(37).build())).isEqualTo(37);
        }
    }

    @Nested
    class HullValue {

        private final Value underTest = new Hull();

        @Test
        void readsTheHullTemperature() {
            assertThat(underTest.interpret(aReading().hullKelvin(1180).build())).isEqualTo(1180);
        }
    }

    @Nested
    class ConstantValue {

        private final Value underTest = new Constant(20);

        @Test
        void returnsItsNumberWhateverTheReading() {
            assertThat(underTest.interpret(anyReading())).isEqualTo(20);
        }
    }
}
