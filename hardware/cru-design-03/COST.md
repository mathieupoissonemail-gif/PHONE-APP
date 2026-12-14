# Channel choice and cost

Keep independent sense branches, one radio, one ADS1115-Q1 per four analog and one LM2903B-Q1 per two pulse channels. Retain the [CRU-02 functional limits](../cru-design-02/INPUTS.md) except U2 now contains both gain stages and replaces U6. No software, bus drive or vehicle outputs. J2 internal DNP. Fit only verified channels.

## Amplifier comparison

|Candidate|Electrical screen|Decision|
|---|---|---|
|[OPA333AQDBVRQ1](https://www.ti.com/lit/ds/symlink/opa333-q1.pdf)|Single, 10 µV max at 5 V room, 0.05 µV/°C max drift, 200 pA hot typical|Prior baseline, independent packages|
|[OPA2333AQDGKRQ1](https://www.ti.com/lit/ds/symlink/opa2333-q1.pdf)|Dual, 1.8–5.5 V, 350 kHz typical. Electrical table 15 µV max over temperature at 5 V, PSRR 6 µV/V, 150 pA hot typical. 85 mV swing allowance at 10 kΩ. Absolute input −0.3 to V+ +0.3 V|Selected for review. 15+2×6=27 µV at 3 V screen. Retain 30 µV allowance. Verify shared package coupling and single-package failure of both channels.|
|[OPA4330AID](https://www.ti.com/lit/ds/symlink/opa4330.pdf)|Quad, 50 µV max, 0.25 µV/°C, 10 µV/V and hot typical 300 pA. 95 µV illustrative total over 100 °C and 2 V, ~65 mV source error|Cheaper model, fails offset target|
|[OPA4388ID](https://www.ti.com/lit/ds/symlink/opa4388.pdf)|Quad, 10.5 µV max at 5.5 V over temperature, 3.5 µV/V, 800 pA max hot at specified 100 kΩ test. ~19.25 µV screen at 3 V. 2.6 mA/channel upper table value at 5.5 V|Possible precision alternative. 24 channels could consume 62.4 mA before ADC and comparators. Requalify stability, power-off differential limit and thermal budget.|

The dual's hot bias has no demonstrated maximum here. At 1 nA the divider adds 1.02 mV source error, inverting input ~0.68 mV per nA analog. At 100 nA divider leakage alone adds 102 mV. 30 µV offset contributes 20.43 mV. A ±250 mV source/RTN displacement remains a ±250 mV error. No accuracy approval without an error budget and hot tests. A two-point RTN calibration cannot fix changing ground or output clipping.

## Protection and gain

Two 510k in series and two 3k shunts, 1.0215 MΩ nominal, 4.90/15.66 µA at 5/16 V. Keep first limiters at branch takeoff. A lead short before them bypasses protection. For ±60 V plus ±0.25 V offset, 1% resistor corners and 100 nA adverse leakage, intact maximum 90.41 mV. One series short or shunt open ≤180.55 mV even unpowered, 119 mV absolute headroom. One series open loses data, one shunt short grounds the node behind the series pair. A rail short could return ~3.6 µA into a grounded source. Both shunts open or broken RTN invalidate bounds. The 100 V supply test is **not** a sense rating. At 100.25 V with one shunt open the pin can approach or exceed 0.3 V. No approval for correlated faults.

Alternative 3.9k shunts with 232× analog and ~78× pulse gain reduce offset multiplier 681→524 but raise worst pin to 234.5 mV and increase RC settling by ~30% without capacitor changes. 5.1k reaches 306 mV and fails. Keep the original pair. R8 1k bounds two-channel steady contribution to V33 at 21.51 mV normal and 181 mV with simultaneous high stress and one short if all available current enters the rail. At 16+8, normal upper screen ~214 mV. Stored charge and leakage still require measurement. No zero-injection claim.

U2 gain 301 and 101, pulse attenuator 10/43. [Model](results.txt) gives 2.425 V high analog corner and 0.709 V comparator saturation ceiling at minimum 3.0 V rail vs 1.0 V common-mode ceiling. Assumed 245 kHz gain bandwidth and stressed capacitors settle to 1/131072 in 21.634 ms. Allow ≥25 ms plus new [ADS1115-Q1](https://www.ti.com/lit/ds/symlink/ads1115-q1.pdf) conversion at 128 SPS, up to 8.69 ms excluding startup and overhead. ±4.096 V range, 125 µV/code. Fit at 0.5/4.5 V, reject clipping and test intermediate points. The simulated 2.345 V result is arithmetic only. [LM2903B-Q1](https://www.ti.com/lit/ds/symlink/lm2903b-q1.pdf) 3 V offsets and timing need validation. Nominal 12 V 1 kHz simulation resolves 10/10 transitions, 25 kHz none. No accepted vehicle bandwidth.

## NZD parts scenarios

Budget assumptions, no stock or quote. Use [prior project allowances](https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/project-docs/docs/Car-Reading-Unit/README.md) for scale. Fixed $72 = radio 8, buck 10, supervisor 4, disconnect IC 9, two MOSFETs 6, power resistors 12, diodes/fuse/shunt 8, magnetics/capacitors/other support 15. Add $7 per ADC, $1.50 per comparator pair, $1.60 per analog and $1.90 per pulse passives. Per package $4 single, $5 dual, $6 economy quad, $12 precision quad. Round packages up across the combined channel count. Assumes mixed channels can share amplifiers. Excludes connector set, assembly, board, enclosure, loom, shipping, GST and test. Fixed protected supply dominates the smaller population.

|Analog + pulse|Singles|Selected dual|Economy quad, rejected|Precision quad|Dual ±30% sensitivity|
|---|---:|---:|---:|---:|---:|
|4 + 2|114.70|105.70|102.70|114.70|73.99–137.41|
|8 + 4|157.40|139.40|127.40|145.40|97.58–181.22|
|16 + 8|242.80|206.80|182.80|218.80|144.76–268.84|

Savings depend on real prices. For four fully occupied channels a precision quad must cost below $10 to beat two duals before assembly. More through-hole power parts may offset placement savings. The 88-reference BOM is one analog plus one pulse only. Larger banks need a larger locking interface, unique nets, removal of unused ties, up to four ADC addresses and eight verified capture inputs. Check shared pullups and capacitance. No assumed fit or vehicle pin assignments.

## Documentary gate

[August 1993 extract, pp 1, 4, 8–11](https://valvulita.com/sites/default/files/diagrama_de_la_ecu_del_toyota_1ktze.pdf) supports A/T 22/16/26 in the [prior register](../cru-design-01/SIGNALS.md). M/T 12-way is separate. Catalog attempts for [90980-11392](https://www.amayama.com/en/part/toyota/9098011392), [11391](https://www.amayama.com/en/part/toyota/9098011391), [11390](https://www.amayama.com/en/part/toyota/9098011390) and [10881](https://www.amayama.com/en/part/toyota/9098010881) returned access blocks. No new fit evidence. Frame month, ECU applicability, viewing face, full Toyota EWD, housing and terminal drawings, seller cross-check, dashboard route and permitted source loading remain open.
