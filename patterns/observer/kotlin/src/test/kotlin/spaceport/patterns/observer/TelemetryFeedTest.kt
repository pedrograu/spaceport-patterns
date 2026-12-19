package spaceport.patterns.observer

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatNoException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class TelemetryFeedTest {

    private val underTest = TelemetryFeed()

    @Nested
    inner class WhenSubscribed {

        @Test
        fun `delivers the reading to the listener`() {
            val received = mutableListOf<TelemetryReading>()
            underTest.subscribe { received += it }
            val reading = anyReading()

            underTest.publish(reading)

            assertThat(received).containsExactly(reading)
        }

        @Test
        fun `delivers to every listener in the order they subscribed`() {
            val calls = mutableListOf<String>()
            underTest.subscribe { calls += "first" }
            underTest.subscribe { calls += "second" }

            underTest.publish(anyReading())

            assertThat(calls).containsExactly("first", "second")
        }
    }

    @Nested
    inner class WhenUnsubscribed {

        @Test
        fun `stops delivering to the listener`() {
            val received = mutableListOf<TelemetryReading>()
            val listener = TelemetryListener { received += it }
            underTest.subscribe(listener)

            underTest.unsubscribe(listener)
            underTest.publish(anyReading())

            assertThat(received).isEmpty()
        }

        @Test
        fun `keeps delivering to the other listeners`() {
            val received = mutableListOf<TelemetryReading>()
            val leaving = TelemetryListener { }
            underTest.subscribe(leaving)
            underTest.subscribe { received += it }

            underTest.unsubscribe(leaving)
            underTest.publish(anyReading())

            assertThat(received).hasSize(1)
        }

        @Test
        fun `lets a listener unsubscribe while handling a reading`() {
            val received = mutableListOf<TelemetryReading>()
            underTest.subscribe(object : TelemetryListener {
                override fun onReading(reading: TelemetryReading) = underTest.unsubscribe(this)
            })
            underTest.subscribe { received += it }

            underTest.publish(anyReading())

            assertThat(received).hasSize(1)
        }

        @Test
        fun `ignores a listener that never subscribed`() {
            val received = mutableListOf<TelemetryReading>()
            underTest.subscribe { received += it }

            underTest.unsubscribe { }
            underTest.publish(anyReading())

            assertThat(received).hasSize(1)
        }
    }

    @Nested
    inner class WithoutListeners {

        @Test
        fun `publishes without failing`() {
            assertThatNoException().isThrownBy { underTest.publish(anyReading()) }
        }
    }
}
