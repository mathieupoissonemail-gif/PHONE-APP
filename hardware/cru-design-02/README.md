# CRU-02 · corrective schematic for independent review

**Hold approval.** No vehicle pins assigned. No connection, purchase, fabrication, firmware or app work. The design removes direct sense-to-rail clamps, adds independent attenuation and precision gain, restores comparator headroom and introduces a monitored supply. Review the two example channels before expansion.

- [Exact CRU-01 parent](https://github.com/mathieupoissonemail-gif/PHONE-APP/commit/6d8f428e506b47caef8a57947253e756e2f73c57)
- [Design and evidence cc351a604967324b0e048ed6badac06aaef58486](https://github.com/mathieupoissonemail-gif/PHONE-APP/commit/cc351a604967324b0e048ed6badac06aaef58486). This index alone follows the evidence commit.
- [PDF](CRU02.pdf) · [KiCad schematic](CRU02.kicad_sch) · [candidate BOM](BOM.csv) · [reproduction, cost and expansion](CHECKS.md)
- [Input limits and calibration](INPUTS.md) · [supply coordination and brownout](POWER.md)
- [ERC](erc.txt) · [XML](nets.xml) · [results](results.txt) · [pin checks](verify.py) · [models](model.py)

KiCad 9.0.2 reported zero errors and warnings. Fresh and stored netlists matched 30 nets and 164 connected pins. Four deliberate mutations detected. Repeated scripts reproduced the saved results. These checks cover connectivity and modeled behavior only.

## Decisions still open

1. Modeled sense voltage stays within ±181 mV at ±60 V plus ground displacement under either selected single resistor fault. Check hot leakage, power sequencing, low-end clipping and ground offsets. Residual rail injection remains possible.
2. Verify protection at the branch takeoff, exact Toyota documentation, source impedance, permissible loading and connector fit independently.
3. Long surge survival and fuse clearing are unproven. The severe challenge exceeds candidate ratings. Resolve before proceeding.
4. A sustained radio load change can reset the module or breach 3.0 V. Validate regulator stability, effective capacitance, startup, reset timing and temperature margins. No bench tests performed.

Await supervisor review. No merge or release.
