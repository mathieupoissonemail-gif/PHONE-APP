# Sophie CRU-06 • compatibility and input trial

**Bench schematic only. No PCB layout, Toyota wiring approval, vehicle firmware or diagnostic decoder.** Keep the vehicle loom continuous when the reader is absent. Do not power from the car. The harness must never put the board in series with a factory signal.

## One core, interchangeable interfaces

Keep protected power, processor, BLE, tilt and profile handling common. Choose by available signals, not by year. Gate each feature independently. Compare the assembly cost of a common base with optional fitted parts against separate plug-in modules before freezing the board.

- Direct signals. A removable adapter maps approved voltage, pulse and status signals to fixed input types. See vehicles.csv for 14 Japanese trim examples. Only four have family terminal evidence. All need individual wiring and electrical checks. Dates identify sample trims only. KZJ71/78 represent the Prado 70 family and HDJ81V represents a Japanese 80 series. No inference for other chassis codes.
- Network. Use a separate keyed, short twisted-pair interface with a compatible CAN controller and transceiver, hardware transmit inhibition, silent monitoring and no additional termination on an already terminated bus. Verify bit rate, accessible segment, sleep current and message definitions. A gateway can hide all useful data. Do not assume CAN FD support. No requests, acknowledgements or fault clearing.
- Legacy serial. Only fit a dedicated K-line receiver if a frame-specific diagram identifies that protocol and useful passive traffic exists. A proprietary blink-code terminal is a separate case. No test-pin bridging, wake-up or protocol initiation. If a request is necessary, mark that reading unavailable.
- Exclude raw pickups, injectors, coils, airbag, braking and other safety-critical circuits. 24 V, differential pickups or other incompatible electrical interfaces require independent design review. A passive harness cannot perform protocol conversion. Keep hybrid high-voltage wiring out of scope.

## How to read the files

J3-pinout.csv is the current bench connector. Only 1 and 3 connect. J1 carries separate power. H1 is a fixture with two independent resistor pairs at the sources. Never put raw vehicle voltage on J3 or tie an ECU sensor return to board ground. Keep spares isolated.

planned-40.csv and families.csv are a future contact budget and paper example only. 16 analog, 8 pulse, 8 status and 8 unassigned for reference, shielding, ID or spacing. No connector release. CAN and legacy serial use separate options. Do not scale before testing aggregate leakage, timing, fault coupling, return paths and connector durability. No blind pin detection. A profile needs exact market, production month, transmission, ECU label, connector view, harness revision, scaling, signal limits and measured loading. Missing or mismatched profiles must suppress readings. Software cannot protect a miswired input.

[KZN130 family extract](https://valvulita.com/sites/default/files/diagrama_de_la_ecu_del_toyota_1ktze.pdf) pp. 4–6 and 8–10. THW, THA and PIM have the same positions. SP1, TAC and W move. These are document references only. [Automatic catalogue example](https://partsouq.com/catalogs/toyota/diagram/hilux-cn7cx/at/1993-08/electrical-s9lr8h/electronic-controled-diesel-ecd-d9lsxt/) lists 89661-3D100. No equivalence implied for the manual.

[OpenDBC Toyota platforms](https://github.com/commaai/opendbc/blob/master/opendbc/car/toyota/values.py) provide research leads for network variants, not guaranteed data at a diagnostic socket. [OBD overview](https://www.csselectronics.com/pages/obd2-explained-simple-intro), [CAN example](https://www.ti.com/product/TCAN1042-Q1), [K-line example](https://www.st.com/en/automotive-analog-and-power/l9637.html). No network parts are fitted.

## Changes from CRU-05

R41/R42 add a 3.6 Mohm bias from V33. R26 reduces gain to 271. THW is listed at 0.1–0.8 V warm. The model now avoids low rail clipping under the tested conditions. Accuracy is unresolved. At 3.3 V nominal subtract 0.37192 V at the ADC then divide by 0.39778 for a nominal bench estimate only. Rail shifts of 0.3 V cause about 85 mV input error, plus up to 250 mV reference shift and 102 mV from 100 nA leakage in this screen. These can overwhelm the signal. Require a measured reference, fault analysis of the new bias path, open-wire detection and calibration against known temperatures before trusting any warning. Bias can make an open circuit look valid.

R21/R22 change to 270k/4k7. A 5 V 1 kHz half-duty pulse now toggles the ideal model. Narrow and fast pulses still fail. Measure thresholds, duty, cable capacitance, noise, offsets, startup and false counts. No pulse ratings have been established.

Power architecture unchanged. Surge, reverse faults, regulator headroom, thermal limits, reset, backfeed and unpowered loading remain open. Require isolated fixture tests and independent review before manufacture. See [prior power review](https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/4cb230e8da63e337a6084ba38940d905e8e39fed/hardware/cru-design-04/DECISION.md).

Run from this directory with KiCad 9 and Python 3, assertions enabled. The optional comparison uses adjacent cru-design-05/nets.xml.
```
kicad-cli sch erc --exit-code-violations -o erc.txt CRU06.kicad_sch
kicad-cli sch export netlist --format kicadxml -o nets.xml CRU06.kicad_sch
python3 verify.py
python3 screen.py
python3 profiles.py
```
