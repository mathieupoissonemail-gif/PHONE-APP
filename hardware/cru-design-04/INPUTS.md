# Two synthetic channels only

## Fault separation

Replace the shared OPA2333 with separate [OPA333AQDBVRQ1](https://www.ti.com/lit/ds/symlink/opa333-q1.pdf) devices as in CRU-02. U2 handles analog and U6 handles pulse. C12 and C18 are their local 100 nF bypasses. TI DBV top view pins 1–5 are OUT, V−, IN+, IN−, V+. Active production in TI ordering table. A feedback failure affects one amplifier loop. A supply short can still take down both, and a stuck plausible signal can evade detection. Neither redundancy nor galvanic isolation is provided.

R10/R11 and R17/R18 are electrically **at the branch origin**, ahead of any long lead. J1.3/.4 are logical source boundaries. If J1 becomes an enclosure connector, move the resistor pairs upstream into separately insulated takeoff assemblies and revise the harness drawing. No exposed pre-resistor stub is acceptable. Require pulse-rated parts, insulation, strain relief and remeasurement of cable capacitance and leakage. Preserve OEM pass-through conductors. No connection to E2 or other sensor return.

## Loading and loss of power

At 1.0215 MΩ nominal, 5 V and 16 V draw 4.90 and 15.66 µA. Source resistances 1/10 kΩ introduce 0.098/0.97% loading. A hypothetical 0.1% budget permits only ~1.02 kΩ nominal source resistance. Toyota allowed current and source impedance remain unknown. A grounded node after one series short still sees ≥504.9 kΩ, up to 32.19 µA at 16.25 V. A V33 short back to a 0 V source through that path can source 7.13 µA at 3.6 V. No permissible backfeed has been established.

At ±60.25 V, 1% resistors and 100 nA adverse leakage, |IN+| ≤90.41 mV intact or 180.55 mV with one shunt open or one series short. Compare TI absolute limits −0.3 to V+ +0.3 V at zero rail. This static check excludes internal conduction, stored charge and fast pulses. One series open or shunt short loses the reading. Two open shunts, broken RTN, bridging ahead of resistance or 100 V on signal wires defeat the assumptions.

[Results](results.txt) deliberately steer all available positive current into R8 at 1010 Ω, ignoring beneficial shunts. Two channels give 21.5 mV normal. A hypothetical 16+8 bank gives 214 mV normal, 230 mV with one pulse-side series short, 1.507 V at simultaneous 60.25 V with one short, 2.893 V with one short per channel. These are hypothetical DC contributions, not predictions of actual pin injection. An open R8 removes this bound. Residual bias could prevent clean reset. Do not scale without measured off-state currents, discharge time and fault isolation.

## Accuracy and timing

TI electrical table gives 10 µV offset at 5 V, 0.05 µV/°C drift and 6 µV/V PSRR. Budget 30 µV (10 + 5 + 12 rounded up), or 20.43 mV referred to source nominally. Hot typical bias 200 pA gives 0.204 mV divider error but supplies no maximum. Contamination or leakage of 100 nA adds 102 mV. ±250 mV RTN displacement adds directly. Inverting bias of 1 nA adds about 0.68 mV. With 85 mV output swing allowance at 10 kΩ, adverse offset and 100 nA, the model requires ~0.575 V to clear the low end. Reject the prior 0.5 V calibration anchor under this stress.

Use synthetic 1 V and 4.5 V anchors, check 2.345 V independently and sweep temperature and return offset. The arithmetic check uses illustrative gain and offset, 125 µV/code, no evidence of ADC linearity. Reject clipped samples and any range below the characterized floor. Changing ground offset cannot be calibrated away. Allow ≥25 ms settling and a new ADS1115-Q1 conversion (128 SPS, ~8.7 ms slow case), verify multiplexing and startup separately.

Pulse simulation uses 1 µs updates, 10 nF, nominal 350 kHz or assumed 245 kHz GBW, gain 101 and 10/43 attenuation, ideal comparator with feedback. Nominal 12 V at 1 kHz gives 10/10 transitions, 25 kHz gives none. Even at 1 kHz a 5 V square wave or 12 V at 5% duty with reduced GBW gives none. The 5 V steady level (~172 mV) misses the nominal high threshold. Delays, slew, clipping, line capacitance and saturation recovery require hardware characterization. The vehicle extract specifies neither levels nor minimum widths. No actual vehicle pulse or calibration range is accepted.
