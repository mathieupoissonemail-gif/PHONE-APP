# Sophie Classic • CRU-07

**Design review only. Do not fabricate, power from a vehicle or attach to a loom.** This is a schematic and host-side data prototype. No PCB routing or ESP32 firmware. Start with CRU07.kicad_pro in KiCad 9. See baseline.md for inherited limits.

## Expansion contract

J1 power and J3 measurement contacts stay unchanged. J3.1 and J3.3 require the original two source resistor pairs at the simulated takeoffs. Keep 38 contacts unused. No approved Toyota connections. Leave J2 off, since its bus is shared with the ADC and tilt sensor.

J4 provides two internal receive lanes. The base variant omits J4, R43–46, U10 and C33. Use no internal pulls on IO5/6 until configured. The module option fits all seven only after review. DNP crosses in section 12 mean do not populate. Returns share board RTN. There is no galvanic isolation or module supply. Never connect vehicle wires or a raw sensor, CAN pair, OBD or 5 V serial cable to J4.

| J4 | Future role | Receiver |
|---|---|---|
| 1 | A • independent sensor module | R43 / R45, U10 channel 1, IO5 |
| 2 | A logic return | RTN |
| 3 | B • separate acquisition module | R44 / R46, U10 channel 2, IO6 |
| 4 | B logic return | RTN |

The first proposed A module digitises an independent temperature probe and pressure sender. Each needs its own protected front end, calibration and sensor fault detection. A thermocouple requires dedicated cold-junction compensation. B could later carry decoded summaries from a hardware-silent network receiver. A separate BLE OBD adapter should pair with the phone and retain its own source identity. Neither module nor adapter is implemented here.

## Electrical decisions still open

Use short internal 3.3 V push-pull logic with idle low and inverted UART reception. Nominal trial 38400 baud, 8N1. Each 2.2k series and 22k pulldown gives 3.0 V at a 3.3 V high. Confirm worst-case logic margins, edge times, idle state, wrong mating, startup, short circuits, supply sequencing and off-state leakage on a simulator. Require protected module power and a defined isolated vehicle boundary before fitting the option. No hot-plug. U10 limits reverse signalling in normal operation. It cannot guarantee fault containment. A shared supply or return fault can affect both channels.

[TI SN74LVC2G17-Q1](https://www.ti.com/lit/ds/symlink/sn74lvc2g17-q1.pdf) figure 4-1 and pin names were used. The retrieved table appears to swap description text for ground and 2A. Resolve with TI before footprint release. Check DCK land pattern, C33 decoupling placement, connector keying and ESP32 module variant. Repeat power budget and full platform gates including leakage, bias error and narrow pulses. CRU-06 power and accuracy issues remain open.

## Bench software

receiver.py accepts complete synthetic packets only. V1 big-endian fields are version u8, profile u16, module u8, channel u8, per-channel sequence u32, signed milli-units i32 and CRC32 u32 over the first 13 bytes. IDs and ranges in test_receiver.py are examples. One malformed packet invalidates its lane. Expiry uses local monotonic receipt time. A stalled source sending old samples with fresh counters cannot be detected yet. Sequence restart requires a new trusted session.

Before embedded use add framing and resynchronisation, source sampling time, validity flags, authenticated identity, signed configuration, bounded queues and restart handling. CRC detects accidental corruption only. Do not use these readings for alerts. At 17 bytes and 10 bits per byte, 8 channels at 10 Hz consume 13600 bits/s before framing. Verify latency and throughput with both lanes active and BLE traffic.

Run python3 verify.py, python3 screen.py and python3 -m unittest -v here. The baseline net check runs when the adjacent CRU-06 export is available. ERC is a schematic consistency check only.
