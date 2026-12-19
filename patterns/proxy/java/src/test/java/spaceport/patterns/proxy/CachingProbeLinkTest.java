package spaceport.patterns.proxy;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.proxy.ProbeFixtures.aProbeStatus;
import static spaceport.patterns.proxy.ProbeFixtures.aRemoteProbe;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CachingProbeLinkTest {

    private final ProbeStatus first = aProbeStatus().fuelPercent(82).build();
    private final ProbeStatus later = aProbeStatus().fuelPercent(81).build();
    private final RemoteProbe probe = aRemoteProbe(first);
    private final AtomicLong now = new AtomicLong();
    private final CachingProbeLink underTest = new CachingProbeLink(probe, now::get, 60);

    @Nested
    class OnTheFirstRequest {

        @Test
        void asksTheProbe() {
            underTest.status();

            assertThat(probe.roundTrips()).isEqualTo(1);
        }

        @Test
        void returnsTheProbeStatus() {
            assertThat(underTest.status()).isEqualTo(first);
        }
    }

    @Nested
    class WithinTheWindow {

        @Test
        void doesNotAskTheProbeAgain() {
            underTest.status();
            now.set(59);

            underTest.status();

            assertThat(probe.roundTrips()).isEqualTo(1);
        }

        @Test
        void returnsTheCachedStatusEvenIfTheProbeChanged() {
            underTest.status();
            probe.updateReadings(later);
            now.set(59);

            assertThat(underTest.status()).isEqualTo(first);
        }
    }

    @Nested
    class AfterTheWindow {

        @Test
        void asksTheProbeAgain() {
            underTest.status();
            now.set(60);

            underTest.status();

            assertThat(probe.roundTrips()).isEqualTo(2);
        }

        @Test
        void returnsTheNewStatus() {
            underTest.status();
            probe.updateReadings(later);
            now.set(60);

            assertThat(underTest.status()).isEqualTo(later);
        }

        @Test
        void startsANewWindowFromTheSecondRequest() {
            underTest.status();
            now.set(60);
            underTest.status();
            now.set(119);

            underTest.status();

            assertThat(probe.roundTrips()).isEqualTo(2);
        }
    }
}
