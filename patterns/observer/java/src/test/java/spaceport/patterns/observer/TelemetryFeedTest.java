package spaceport.patterns.observer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static spaceport.patterns.observer.TelemetryFixtures.anyReading;

import java.util.ArrayList;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class TelemetryFeedTest {

    private final TelemetryFeed underTest = new TelemetryFeed();

    @Nested
    class WhenSubscribed {

        @Test
        void deliversTheReadingToTheListener() {
            var received = new ArrayList<TelemetryReading>();
            underTest.subscribe(received::add);
            var reading = anyReading();

            underTest.publish(reading);

            assertThat(received).containsExactly(reading);
        }

        @Test
        void deliversToEveryListenerInTheOrderTheySubscribed() {
            var calls = new ArrayList<String>();
            underTest.subscribe(reading -> calls.add("first"));
            underTest.subscribe(reading -> calls.add("second"));

            underTest.publish(anyReading());

            assertThat(calls).containsExactly("first", "second");
        }
    }

    @Nested
    class WhenUnsubscribed {

        @Test
        void stopsDeliveringToTheListener() {
            var received = new ArrayList<TelemetryReading>();
            TelemetryListener listener = received::add;
            underTest.subscribe(listener);

            underTest.unsubscribe(listener);
            underTest.publish(anyReading());

            assertThat(received).isEmpty();
        }

        @Test
        void keepsDeliveringToTheOtherListeners() {
            var received = new ArrayList<TelemetryReading>();
            TelemetryListener leaving = reading -> {
            };
            underTest.subscribe(leaving);
            underTest.subscribe(received::add);

            underTest.unsubscribe(leaving);
            underTest.publish(anyReading());

            assertThat(received).hasSize(1);
        }

        @Test
        void letsAListenerUnsubscribeWhileHandlingAReading() {
            var received = new ArrayList<TelemetryReading>();
            underTest.subscribe(new TelemetryListener() {
                @Override
                public void onReading(TelemetryReading reading) {
                    underTest.unsubscribe(this);
                }
            });
            underTest.subscribe(received::add);

            underTest.publish(anyReading());

            assertThat(received).hasSize(1);
        }

        @Test
        void ignoresAListenerThatNeverSubscribed() {
            var received = new ArrayList<TelemetryReading>();
            underTest.subscribe(received::add);

            underTest.unsubscribe(reading -> {
            });
            underTest.publish(anyReading());

            assertThat(received).hasSize(1);
        }
    }

    @Nested
    class WithoutListeners {

        @Test
        void publishesWithoutFailing() {
            assertThatNoException().isThrownBy(() -> underTest.publish(anyReading()));
        }
    }
}
