import pytest

from observer.telemetry_feed import TelemetryFeed


@pytest.fixture
def under_test() -> TelemetryFeed:
    return TelemetryFeed()


class TestWhenSubscribed:
    def test_delivers_the_reading_to_the_listener(self, under_test, any_reading):
        received = []
        under_test.subscribe(received.append)

        under_test.publish(any_reading)

        assert received == [any_reading]

    def test_delivers_to_every_listener_in_the_order_they_subscribed(self, under_test, any_reading):
        calls = []
        under_test.subscribe(lambda reading: calls.append("first"))
        under_test.subscribe(lambda reading: calls.append("second"))

        under_test.publish(any_reading)

        assert calls == ["first", "second"]


class TestWhenUnsubscribed:
    def test_stops_delivering_to_the_listener(self, under_test, any_reading):
        received = []
        under_test.subscribe(received.append)

        under_test.unsubscribe(received.append)
        under_test.publish(any_reading)

        assert received == []

    def test_keeps_delivering_to_the_other_listeners(self, under_test, any_reading):
        received = []

        def leaving(reading):
            pass

        under_test.subscribe(leaving)
        under_test.subscribe(received.append)

        under_test.unsubscribe(leaving)
        under_test.publish(any_reading)

        assert len(received) == 1

    def test_lets_a_listener_unsubscribe_while_handling_a_reading(self, under_test, any_reading):
        received = []

        def leaving(reading):
            under_test.unsubscribe(leaving)

        under_test.subscribe(leaving)
        under_test.subscribe(received.append)

        under_test.publish(any_reading)

        assert len(received) == 1

    def test_ignores_a_listener_that_never_subscribed(self, under_test, any_reading):
        received = []
        under_test.subscribe(received.append)

        under_test.unsubscribe(lambda reading: None)
        under_test.publish(any_reading)

        assert len(received) == 1


class TestWithoutListeners:
    def test_publishes_without_failing(self, under_test, any_reading):
        under_test.publish(any_reading)
