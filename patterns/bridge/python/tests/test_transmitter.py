import pytest

from bridge.transmitter import LaserTransmitter, RadioTransmitter


class TestRadio:
    def test_broadcasts_to_all_ships_in_range(self):
        channel = []
        under_test = RadioTransmitter(channel.append)

        under_test.send("POSITION Swift: near Mars")

        assert channel == ["[radio, all ships in range] POSITION Swift: near Mars"]


class TestLaser:
    def test_aims_the_message_at_its_target(self):
        channel = []
        under_test = LaserTransmitter("Tycho", channel.append)

        under_test.send("MAYDAY Swift: hull breach")

        assert channel == ["[laser to Tycho] MAYDAY Swift: hull breach"]

    def test_rejects_a_blank_target(self):
        with pytest.raises(ValueError, match="^A laser transmitter needs a target$"):
            LaserTransmitter(" ", print)


TRANSMITTERS = pytest.mark.parametrize(
    "transmitter",
    [RadioTransmitter, lambda channel: LaserTransmitter("Tycho", channel)],
    ids=["RadioTransmitter", "LaserTransmitter"],
)


class TestContract:
    @TRANSMITTERS
    def test_puts_one_line_on_the_channel_per_message(self, transmitter):
        channel = []
        under_test = transmitter(channel.append)

        under_test.send("POSITION Swift: near Mars")
        under_test.send("MAYDAY Swift: hull breach")

        assert len(channel) == 2

    @TRANSMITTERS
    def test_delivers_the_text_unchanged(self, transmitter):
        channel = []
        under_test = transmitter(channel.append)

        under_test.send("MAYDAY Swift: hull breach")

        assert channel[0].endswith("] MAYDAY Swift: hull breach")
