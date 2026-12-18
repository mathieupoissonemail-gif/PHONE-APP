# Sophie vehicle platform

**Engineering plan v1 · Design review only · 0 vehicles cleared**

The first product decision is whether Sophie can observe a 1993 Hilux Surf without disturbing it. The second is how much of that work carries over to the next car. Every supported feature needs evidence for both questions.

[Verification register](tests.csv) · [17 research configurations](vehicles.csv) · [Profile template](profile.json) · [CRU-06 baseline](baseline.md)

## 1. What we promise

1. The factory vehicle must remain functional if the reader loses power, crashes, is removed from its branch or develops a single credible fault. Include the harness itself in the hazard analysis. A failed pass-through contact can still stop the car.
2. An unavailable reading is safer than a convincing wrong one. No warnings from stale, clipped, uncalibrated or mismatched data. Factory instruments and warnings remain authoritative.
3. Qualify one measurement at a time. Publish the exact model, market, build interval, ECU, transmission, adapter revision and supported features. Never promise whole-brand coverage.
4. Keep the first release passive. No commands, diagnostic initiation, terminal bridging, actuator wiring, fault clearing or network wake-up. Exclude restraints, brakes, steering, high-voltage systems, raw crank pickups and other safety-critical circuits.

## 2. Architecture decision

**Share the app, data format and test process first.** Share a physical processor board only where it saves installed cost and passes electrical and mechanical tests. Keep the phone usable with one qualified source. A suitable BLE adapter could make a second box unnecessary.

| Route | When to choose it | What must change |
|---|---|---|
| Independent sensors | No safe vehicle signal available | Isolated supply for initial trials. Static tilt only after mounting calibration. No engine diagnosis claim. |
| Classic 12 V | Accessible low-energy voltage or conditioned pulses | Protected high-impedance branches in a vehicle harness. Dedicated power return. No factory current through Sophie. |
| Passive network | Useful broadcast frames on an accessible segment | Keyed CAN module, transmit inhibited in hardware, silent controller and correct bus loading. Separate CAN FD hardware when required. |
| Diagnostic adapter | Useful data requires polling | Future separate review. Verify BLE protocol, sleep current and actual traffic. Read requests transmit data and fall outside this passive release. |
| Special cases | Legacy serial, J1850, raw resistive senders, differential signals, 24 V or J1939 | Separate feasibility review for each physical layer and power domain. Never excite a live factory sender. No 24 V use of the 12 V prototype. |

A harness can rearrange pins when signal type, reference, impedance, timing and failure limits agree. A new calibration needs a profile. A change in voltage range, grounding, protocol or fault energy needs hardware review. An inaccessible signal stays unavailable.

**Connector decision still open.** The project record describes direct ECU and diagnostic pass-through plugs. The later brief prefers a common 40-contact board interface. Use the latter as the bench baseline. Compare both for contact failures, strain, cost and reversibility before locking the design. Keep the diagnostic socket free and preserve its grease. A 40-way ribbon header has no vehicle approval. Count returns, pairing, keying and shielding before allocating spare contacts.

## 3. Baseline and first experiment

CRU-06 local revision 45463ce. One analog channel, one pulse channel, 38 unused contacts, an onboard tilt sensor and no network decoder. The proposed 16 analog, 8 pulse and 8 status channels are a budget only. No routed board or production firmware exists.

- The owner’s installed label reads Toyota 89661-3D100, Denso 175800-1312, 1KZ-TE automatic, 12 V, 26/16/22 contacts. Verify chassis, production month and both mating views. A numeric match does not establish allowable loading.
- The [KZN130 reference](https://valvulita.com/sites/default/files/diagrama_de_la_ecu_del_toyota_1ktze.pdf) shows THW at B4 for both gearboxes, but SP1 moves from A9 on automatic to A11 on manual. These are document references only.
- Warm THW spans 0.1–0.8 V in that reference. CRU-06 models adequate output swing. The assumed 250 mV ground shift, 102 mV leakage error and 85 mV rail error can sum to 437 mV before other errors. That is 62% of the warm span. **Block temperature warnings.** Compare measured bias compensation against a protected differential measurement on an isolated simulator. Neither design may load a factory reference outside its approved limit.
- The pulse model counts 10 of 10 transitions at 5 V, 1 kHz, 50% duty. It misses all ten at 5% duty with reduced bandwidth. Keep the latter as a regression case. Select thresholds and bandwidth only after the actual waveform envelope is known.
- First work package runs on paper and in simulation. Resolve the supply fault analysis and signal budget in parallel. No customer vehicle or component order is needed.

## 4. Gates and owners

Each gate needs the preceding gate and its own evidence. A failed or unknown requirement stops that scope. Record the person signing, exact revisions, method, raw traces, instrument calibration, uncertainty and worst result. Separate the designer and reviewer for electrical decisions. Approval to proceed is a separate recorded decision.

| Gate | Accountable role | Required decision |
|---|---|---|
| G0 · Evidence | Systems lead | Freeze the reference variant, first two measurements, exclusions and test limits. Obtain frame-specific documentation. |
| G1 · Design | Electrical lead and independent reviewer | Close credible power, harness and input faults. Review layout constraints and approve only an isolated test fixture build. |
| G2 · Bench | Test lead | Qualify two channels on simulators. Repeat with full intended population before releasing any scaled version. |
| G3 · Software | Firmware and app leads | Prove profile rejection, data quality, warning suppression, recovery, privacy and export on recorded and synthetic cases. |
| G4 · Vehicle | Automotive engineer and owner | Separate written permission before connection. Start stationary under supervision. Stop and restore original configuration on any anomaly. No road testing under this plan. |
| G5 · Pilot | Quality and compliance leads | Review environmental, regulatory, field and production evidence for one named variant. Separately approve a limited pilot. |

## 5. Signal and product rules

Every sample carries vehicle alias, source, board and harness revision, profile hash, signal ID, raw value, calibrated value, unit, sequence, monotonic timestamp, clock quality and validity reason. Reject unknown versions, mismatched units, replayed packets and values outside the approved envelope. Invalidate after the per-signal deadline. Empty history is never a clean bill of health.

Pair locally with authenticated BLE and owner confirmation. Require signed profiles and firmware, rollback protection and known-good recovery. Store data locally by default. Let the owner export and erase a vehicle. No location collection by default. Separate simulated, manual and observed entries. Keep test data out of trend models.

Start with a gauge, a signal-loss notice and a dated service log. Add advisory alerts only after absolute error, persistence, hysteresis and recovery have passed replay tests. Compare trends only within matched operating conditions and profile versions. A repair or calibration change starts a new baseline. Never infer a failed component from one trend.

## 6. Expand by evidence

1. KZN130W automatic first, then KZN130G automatic. Repeat connector, electrical and vehicle checks for each. Use the manual variant as a deliberate wrong-harness challenge.
2. Choose one different 1KZ-TE vehicle with the best documentation, then one different engine. Record what changed in harness, calibration, electronics, labour and supported signals.
3. Evaluate a modern Toyota independently. Confirm useful passive frames at the intended access point before funding a network module. If none, defer to the separately reviewed adapter route.
4. Before adding a manufacturer, choose a representative vehicle with wiring evidence, willing owner and measurable benefit. Track exact variants screened, bench passed, vehicle verified and released separately. The 17 rows include 14 Japanese trim examples and three network leads. None is approved.

Compare total NZD cost at 1, 10 and 100 units including harness, terminals, assembly, enclosure, programming, testing, scrap, freight, GST and warranty. Get dated quotes and record lead times and substitutes. Requalify affected checks after any supplier, connector, harness, layout, firmware, calibration or enclosure change. Track serial and lot numbers, retain a golden fixture, test every assembled unit and define a field withdrawal process.

## 7. Release boundary

The register contains proposed engineering targets. Establish actual limits from manufacturer data and hazard analysis before testing. Missing limits block approval. Use the applicable editions of ISO 16750, ISO 7637-2, ISO 10605, CISPR 25 and ISO 11452 as planning references with an automotive lab. Establish applicable NZ radio, EMC, vehicle modification and product obligations before sale. No compliance claim follows from this plan.

Run `python3 check.py` to audit register completeness. It cannot authorise a test or release. The evidence register begins entirely open.
