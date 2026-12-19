package spaceport.patterns.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.adapter.TelemetryFixtures.aLegacyProbe;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class LegacyProbeAdapterTest {

    @Nested
    class WithAWellFormedFrame {

        @Test
        void takesTheShipNameFromTheProbe() {
            var underTest = new LegacyProbeAdapter(new LegacyProbe("Lantern", "FUEL=40;TEMP=-63"));

            assertThat(underTest.reading().ship()).isEqualTo("Lantern");
        }

        @Test
        void readsTheFuelPercentage() {
            var underTest = new LegacyProbeAdapter(aLegacyProbe("FUEL=40;TEMP=-63"));

            assertThat(underTest.reading().fuelPercent()).isEqualTo(40);
        }

        @Test
        void convertsTheTemperatureFromCelsiusToKelvin() {
            var underTest = new LegacyProbeAdapter(aLegacyProbe("FUEL=40;TEMP=-63"));

            assertThat(underTest.reading().hullKelvin()).isEqualTo(210);
        }

        @Test
        void acceptsTheFieldsInAnyOrder() {
            var underTest = new LegacyProbeAdapter(aLegacyProbe("TEMP=-63;FUEL=40"));

            assertThat(underTest.reading()).isEqualTo(new TelemetryReading("any-probe", 40, 210));
        }

        @Test
        void ignoresFieldsItDoesNotKnow() {
            var underTest = new LegacyProbeAdapter(aLegacyProbe("FUEL=40;SIG=3;TEMP=-63"));

            assertThat(underTest.reading()).isEqualTo(new TelemetryReading("any-probe", 40, 210));
        }
    }

    @Nested
    class WithAMalformedFrame {

        @Test
        void rejectsAFrameWithoutFuel() {
            var underTest = new LegacyProbeAdapter(aLegacyProbe("TEMP=-63"));

            assertThatIllegalArgumentException()
                    .isThrownBy(underTest::reading)
                    .withMessage("Frame from any-probe has no FUEL: TEMP=-63");
        }

        @Test
        void rejectsAFrameWithoutTemperature() {
            var underTest = new LegacyProbeAdapter(aLegacyProbe("FUEL=40"));

            assertThatIllegalArgumentException()
                    .isThrownBy(underTest::reading)
                    .withMessage("Frame from any-probe has no TEMP: FUEL=40");
        }

        @Test
        void rejectsANonNumericValue() {
            var underTest = new LegacyProbeAdapter(aLegacyProbe("FUEL=forty;TEMP=-63"));

            assertThatIllegalArgumentException()
                    .isThrownBy(underTest::reading)
                    .withMessage("Frame from any-probe has a non-numeric FUEL: FUEL=forty;TEMP=-63");
        }

        @Test
        void rejectsAFieldWithoutAnEqualsSign() {
            var underTest = new LegacyProbeAdapter(aLegacyProbe("FUEL40;TEMP=-63"));

            assertThatIllegalArgumentException()
                    .isThrownBy(underTest::reading)
                    .withMessage("Frame from any-probe has a malformed field 'FUEL40': FUEL40;TEMP=-63");
        }

        @Test
        void rejectsATrailingSeparator() {
            var underTest = new LegacyProbeAdapter(aLegacyProbe("FUEL=40;TEMP=-63;"));

            assertThatIllegalArgumentException()
                    .isThrownBy(underTest::reading)
                    .withMessage("Frame from any-probe has a malformed field '': FUEL=40;TEMP=-63;");
        }
    }
}
