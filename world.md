# The world

Every example in this repository happens in the same place. Reusing one world means each pattern is the only new thing you have to learn.

## Orbital Freight Co.

A cargo company that moves goods between Earth, the Moon, Mars and Europa. Its headquarters and busiest hub is **Tycho Spaceport**, built inside Tycho crater on the Moon.

## Places

| Name | Role |
|---|---|
| Earth | Main source of manufactured goods; heavy gravity makes launches expensive |
| Luna | Home of Tycho Spaceport; the hub most routes pass through |
| Mars | Mining colony and the Mars shipyard |
| Europa | Research outpost under the ice and the Europa shipyard |
| Asteroid belt | Short cut between Mars and the outer system; fast but risky |

## Ships

| Type | Description |
|---|---|
| `Hauler` | Large, slow, crewed. Carries bulk cargo. |
| `Courier` | Small, fast, crewed. Carries urgent or valuable shipments. |
| `Tug` | Short-range. Tows haulers and helps with docking. |
| `Probe` | Uncrewed and far away. Talks to Tycho with a long signal delay. |

The shipyards build their own hauler designs: the **Dust Runner** at Mars, sealed against dust storms, and the **Ice Breaker** at Europa, with a hull heated against the ice. Ship modules also come in variants for each world, such as dust-filtered on Mars and radiation-shielded on Europa.

When an example needs a named ship, it uses the courier **Swift**. Other named ships:

| Name | Description |
|---|---|
| **Lantern** | An old probe far out beyond Europa. Its decades-old firmware sends raw text frames such as `FUEL=40;TEMP=-63`, with temperatures in degrees Celsius. |
| **Lookout** | An uncrewed probe with deep-space comms. |
| **Ore Mule** | A hauler that carries ore from the belt. |
| **Lunar Freight** | A squadron of ships based at Tycho. Squadrons can contain ships and smaller squadrons. |

## Ship modules

Every ship is assembled from modules:

- **Engine**: moves the ship; burns fuel.
- **Life support**: keeps the crew alive; probes have none.
- **Cargo bay**: holds shipments; has a capacity in tonnes.
- **Comms**: sends telemetry and receives commands.
- **Solar panels**: deploy and retract to supply power.
- **Thrusters**: short manoeuvring burns, measured in seconds.

Engines are chemical or ion; comms are short-range or deep-space.

## Recurring things

| Term | Meaning |
|---|---|
| Shipment | Cargo booked from one place to another, with a weight and a price |
| Route | The path a ship takes, with a distance, a fuel cost and a risk level |
| Telemetry | Readings a ship sends home: fuel, hull temperature, position |
| Mission control | The room at Tycho that watches ships and sends commands |
| Mission clock | The single time reference every system at Tycho agrees on |
| Launch control, docking control | Systems at Tycho that handle departures and arrivals |
| Launch subsystems | The fuel system, docking clamps, comms and flight computer that a launch uses |
| Pre-flight checklist | The checks every ship passes before launch control clears it |
| Cargo slot, priority | A hauler's bay has numbered slots, some empty; a courier's bay orders shipments by priority, 1 being the most urgent |
| Manifest | The list of shipments on board, printed by mission control |
| Alert | A problem raised on a ship, with a severity: minor, moderate, serious or emergency |
| Onboard computer, crew, mission control, director | Who handles alerts, from minor up to emergencies |
| Alert rule | A condition on telemetry written by operators as text, such as `fuel < 20 or hull > 1000` |
| Beacon, transmitter | Ships send position and distress beacons by radio (to all ships in range) or by laser (a tight beam to one station) |
| Star chart, markers | Navigation's chart of routes, dotted with hazard buoys, waypoints and refuelling stations |
| Docking pads, tugs | Tycho's landing pads and the small tugs that guide ships onto them, assigned by docking control |
| Flight recorder | Keeps snapshots of the navigation computer's course so a bad correction can be undone |
| Cargo kinds | Bulk, hazardous (with a hazard class and a permit) and perishable (with a temperature log) |
| Customs, insurance | Tycho departments that inspect cargo and quote cover for it |
| Standard configurations | The shipyard's catalogue of ship templates, such as the standard courier |
| Credits | The currency for prices (`cr`) |

## Rules for examples

- Use the names above, spelled the same way in every language.
- Keep each example small enough to read in about two minutes.
- Prefer believable behaviour over realism: the physics is simplified on purpose.
- If a pattern needs something new, add it here first, then use it.
