package spaceport.patterns.flyweight;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.flyweight.MarkerFixtures.aStarChart;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class StarChartTest {

    private final StarChart underTest = aStarChart();

    @Nested
    class OnSuccess {

        @Test
        void countsEveryPlacedMarker() {
            underTest.place("hazard", 0, 0);
            underTest.place("waypoint", 5, 5);
            underTest.place("hazard", 9, 9);

            assertThat(underTest.markerCount()).isEqualTo(3);
        }

        @Test
        void givesMarkersOfTheSameTypeOneSharedTypeObject() {
            var first = underTest.place("waypoint", 0, 0);
            var second = underTest.place("waypoint", 50, 80);

            assertThat(second.type()).isSameAs(first.type());
        }

        @Test
        void keepsOneTypeObjectPerTypeHoweverManyMarkers() {
            for (int i = 0; i < 1000; i++) {
                underTest.place(i % 2 == 0 ? "hazard" : "refuelling", i, i);
            }

            assertThat(underTest.typeCount()).isEqualTo(2);
        }

        @Test
        void rendersEachMarkerAtItsOwnPosition() {
            underTest.place("refuelling", 3, 4);
            var marker = underTest.place("refuelling", 120, 75);

            assertThat(marker.render()).isEqualTo("[F] Refuelling station (green) at (120, 75)");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsAMarkerOfAnUnknownType() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.place("comet", 0, 0))
                    .withMessage("Unknown marker type: comet");
        }

        @Test
        void placesNothingWhenTheTypeIsUnknown() {
            assertThatIllegalArgumentException().isThrownBy(() -> underTest.place("comet", 0, 0));

            assertThat(underTest.markerCount()).isZero();
        }
    }
}
