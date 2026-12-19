package spaceport.patterns.flyweight;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class MarkerTypesTest {

    private final MarkerTypes underTest = new MarkerTypes();

    @Nested
    class OnSuccess {

        @Test
        void returnsTheSameInstanceForTheSameKey() {
            var first = underTest.get("hazard");
            var second = underTest.get("hazard");

            assertThat(second).isSameAs(first);
        }

        @Test
        void returnsDistinctInstancesForDifferentKeys() {
            var hazard = underTest.get("hazard");
            var waypoint = underTest.get("waypoint");

            assertThat(waypoint).isNotSameAs(hazard);
        }

        @Test
        void createsEachTypeOnlyOnce() {
            underTest.get("hazard");
            underTest.get("hazard");
            underTest.get("refuelling");

            assertThat(underTest.count()).isEqualTo(2);
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsAnUnknownKey() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.get("comet"))
                    .withMessage("Unknown marker type: comet");
        }

        @Test
        void doesNotCountARejectedKey() {
            assertThatIllegalArgumentException().isThrownBy(() -> underTest.get("comet"));

            assertThat(underTest.count()).isZero();
        }
    }
}
