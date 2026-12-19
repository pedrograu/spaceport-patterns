package spaceport.patterns.adapter

private const val CELSIUS_TO_KELVIN = 273

class LegacyProbeAdapter(private val probe: LegacyProbe) : TelemetrySource {

    override fun reading(): TelemetryReading {
        val frame = probe.transmit()
        val fields = frame.split(";").associate { field ->
            val parts = field.split("=", limit = 2)
            if (parts.size != 2) throw malformed("has a malformed field '$field'", frame)
            parts[0] to parts[1]
        }

        fun number(key: String): Int {
            val value = fields[key] ?: throw malformed("has no $key", frame)
            return value.toIntOrNull() ?: throw malformed("has a non-numeric $key", frame)
        }

        return TelemetryReading(probe.name, number("FUEL"), number("TEMP") + CELSIUS_TO_KELVIN)
    }

    private fun malformed(problem: String, frame: String) =
        IllegalArgumentException("Frame from ${probe.name} $problem: $frame")
}

fun LegacyProbe.asTelemetrySource(): TelemetrySource = LegacyProbeAdapter(this)
