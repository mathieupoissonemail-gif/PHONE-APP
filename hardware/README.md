# Sophie Classic • engineering review

**CRU-07 is the current bench design. G0 remains open.** No vehicle connection, procurement, manufacture or app integration is approved.

[Current project handover](https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/project-docs/docs/Current-Handover.md) · [Engineering plan](cru-plan/README.md) · [Qualification register](cru-plan/tests.csv) · [Vehicle research](cru-plan/vehicles.csv)

| Revision | Review material |
|---|---|
| [07 • current](cru-design-07/README.md) | [Schematic](cru-design-07/CRU07.pdf), [parts](cru-design-07/BOM.csv), [current connector](cru-design-07/J3-pinout.csv), [simulation](cru-design-07/simulation.txt), [receiver](cru-design-07/receiver.py) |
| [06](cru-design-06/README.md) | Input range changes and proposed future channel allocation |
| [05](cru-design-05/README.md) | Removable signal harness and static inclination |
| [04](cru-design-04/README.md) | Supply and fault review. Blockers still apply. |
| Earlier | [01](cru-design-01/) · [02](cru-design-02/) · [03](cru-design-03/) |

Use KiCad 9 and Python 3. Run `bash hardware/check-cru.sh` from the repository root. It works on temporary copies, compares fresh netlists with committed exports, runs simulations and tests, and reports open qualification items. [Recorded output](review-07.txt). Successful script execution gives no physical approval.

The 40-contact header has two test paths. The optional dual receiver is unpopulated. The proposed contact map is a capacity study. The independent sensor and network modules remain concepts. The [brochure and demo](https://github.com/mathieupoissonemail-gif/PHONE-APP/tree/codex/cru-com/com) use simulated data. Historical brochures are retained for traceability.
