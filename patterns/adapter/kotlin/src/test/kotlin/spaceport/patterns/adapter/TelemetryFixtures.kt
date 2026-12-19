package spaceport.patterns.adapter

fun anyReading() = TelemetryReading(ship = "any-ship", fuelPercent = 50, hullKelvin = 500)

fun aLegacyProbe(frame: String) = LegacyProbe(name = "any-probe", frame = frame)

fun aSource(reading: TelemetryReading) = TelemetrySource { reading }
