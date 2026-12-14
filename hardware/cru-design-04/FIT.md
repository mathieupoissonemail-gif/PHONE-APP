# Connector evidence | Leave every cavity unassigned

**Reject the identification of 178883-6 as a verified 64-way header.** [TE's exact page](https://www.te.com/en/product-178883-6.html) calls it an obsolete 040/070 hybrid plug assembly. Its linked [108-5342-3 Rev A, pp 11–12](https://www.te.com/commerce/DocumentDelivery/DDEController?Action=srchrtrv&DocNm=108-5342-3&DocType=Specification%20Or%20Standard&DocLang=Japanese&DocFormat=pdf&PartCntxt=178883-6) identifies base 178883 as a **16-position MK-II plug housing assembly**. Separate 64-position cap families include 174518, 178764, 177609 and 176122. No suffix-specific drawing proving the proposed use was available.

[TE 114-8005 Rev B p1](https://www.te.com/commerce/DocumentDelivery/DDEController?Action=srchrtrv&DocNm=114-8005&DocType=Specification%20Or%20Standard&DocLang=English&DocFormat=pdf&PartCntxt=178883-6) describes mixed .040 signal and .070 power, 2.5 mm centers, 10–26 position plugs, 16–76 position caps, hinge or side locks. Family geometry does not select the key.

## Customer drawings inspected

All are one sheet. Compare interface views, board patterns and note 2. These are counterexamples to choosing a connector by count.

|TE drawing|Named mating plug housing families|
|---|---|
|[176122](https://www.te.com/commerce/DocumentDelivery/DDEController?Action=srchrtrv&DocNm=176122&DocType=Customer%20Drawing&DocLang=English&DocFormat=pdf&PartCntxt=176122-1)|175109, 175110, 175111. [Suffix -1](https://www.te.com/en/product-176122-1.html) obsolete.|
|[177609](https://www.te.com/commerce/DocumentDelivery/DDEController?Action=srchrtrv&DocNm=177609&DocType=Customer%20Drawing&DocLang=English&DocFormat=pdf&PartCntxt=177609-1)|174516, 174515, 174514, 917992, 917989, 917981. Note 5 separates power circuits 1–16 and signal 17–64. Do not transfer those numbers to Toyota.|
|[178764](https://www.te.com/commerce/DocumentDelivery/DDEController?Action=srchrtrv&DocNm=178764&DocType=Customer%20Drawing&DocLang=Japanese&DocFormat=pdf&PartCntxt=178764-1)|Same six families as 177609. No interchangeability inferred from shared names.|

None of those mating lists cites 178883. Require an exact Toyota-to-manufacturer cross-reference including suffix, latch, key slots, contact sizes, finish, terminal retention, tab orientation and wire-side versus mating-face view. No verified drawing or seller cross-reference for 30050-64A emerged from the [marketplace lookup](https://www.alibaba.com/trade/search?SearchText=30050-64A). The reported screenshot remains a lead.

ToyotaPartsDeal describes [90980-11390](https://www.toyotapartsdeal.com/oem/toyota~housing~connector~90980-11390.html), [11391](https://www.toyotapartsdeal.com/oem/toyota~housing~connector~90980-11391.html), [11392](https://www.toyotapartsdeal.com/oem/toyota~housing~connector~90980-11392.html) as “Housing, Connector F” with displayed $10.10, $10.10 and $11.53 respectively (US site, no delivered quote). This does not confirm proposed 26/16/22 counts, terminals or mating caps. [90980-10881](https://www.toyotapartsdeal.com/oem/toyota~housing~connector~90980-10881.html) also lists a housing, currently unavailable. No fourth dashboard junction location, connector identity or route established.

## Vehicle applicability

The [frame lookup](https://partsouq.com/en/catalog/genuine/locate?vin=KZN1309016429) returned generic content. Amayama presented a challenge. No build month or ECU supersession proven for reported KZN130-9016429 / Y-KZN130W-GKPQT, A343F, 89661-3D100. The [August 1993 onward extract](https://valvulita.com/sites/default/files/diagrama_de_la_ecu_del_toyota_1ktze.pdf) matches the [64-position register](../cru-design-01/SIGNALS.md) source hash. Page 8 shows A/T C26 B16 A22 in printed order, ribs up, cavity 1 upper right. Viewing side unknown. Page 4 is M/T.

Pages 9–11 give diagnostic observations against E1 (C14), including B2 PIM 1.3–1.9 V at 760 mmHg, B3 THA 0.5–3.4 V and B4 THW 0.1–0.8 V in specified temperature windows. A9 SP1 and A18 TAC show pulses without timing limits. B11 VA is control-related, B13 THO unresolved. E2 continuity does not authorize a power return. No source impedance, permissible leakage, pulse duty or loading specification established. Require frame-specific EPC, matching complete automatic EWD, repair and connector drawings and matching vendor evidence. No signal authorization.
