package spaceport.patterns.command

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class CommandContractTest {

    @ParameterizedTest
    @MethodSource("commands")
    fun `changes the ship when executed`(command: (ShipSystems) -> Command) {
        val ship = aShipWithSystemsOff()
        val before = ship.snapshot()
        val underTest = command(ship)

        underTest.execute()

        assertThat(ship.snapshot()).isNotEqualTo(before)
    }

    @ParameterizedTest
    @MethodSource("commands")
    fun `undo restores a ship with systems off`(command: (ShipSystems) -> Command) {
        val ship = aShipWithSystemsOff()
        val before = ship.snapshot()
        val underTest = command(ship)

        underTest.execute()
        underTest.undo()

        assertThat(ship.snapshot()).isEqualTo(before)
    }

    @ParameterizedTest
    @MethodSource("commands")
    fun `undo restores a ship with systems on`(command: (ShipSystems) -> Command) {
        val ship = aShipWithSystemsOn()
        val before = ship.snapshot()
        val underTest = command(ship)

        underTest.execute()
        underTest.undo()

        assertThat(ship.snapshot()).isEqualTo(before)
    }

    @ParameterizedTest
    @MethodSource("commands")
    fun `has a description`(command: (ShipSystems) -> Command) {
        val underTest = command(aShipWithSystemsOff())

        assertThat(underTest.description).isNotBlank()
    }

    companion object {

        @JvmStatic
        fun commands(): Stream<Named<(ShipSystems) -> Command>> = Stream.of(
            Named.of("DeploySolarPanels") { ship -> DeploySolarPanels(ship.panels) },
            Named.of("OpenCargoBay") { ship -> OpenCargoBay(ship.bay) },
            Named.of("FireThrusters") { ship -> FireThrusters(ship.thrusters, seconds = 10) },
            Named.of("MacroCommand") { ship ->
                MacroCommand("Prepare for docking", OpenCargoBay(ship.bay), FireThrusters(ship.thrusters, seconds = 5))
            },
        )
    }
}
