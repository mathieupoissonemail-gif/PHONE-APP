# R32 Batch A local test evidence

Implementation `c415b2a49a17c890acc5133104509d558b445cef` on baseline `c0c7bce7d0382cd905b8108ea848e1525df6158d`.

- `git diff HEAD^ HEAD --check` passed at the implementation commit.
- `python3 -B scripts/test_delivery.py -v` passed. The captured output follows.

The fixtures exercise real SPD1 generation and Java reconstruction with synthetic input. Network responses and signed APK retrieval are simulated. Transfer choices are tested outside Android. No Android build, device installation, live candidate verification or promotion was performed.

~~~text
test_direct_pins_without_recent_listing_and_public_replay (__main__.Delivery.test_direct_pins_without_recent_listing_and_public_replay) ... patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
Delta reconstruction and rejection checks passed
Delta reconstruction and rejection checks passed
Delta reconstruction and rejection checks passed
Delta reconstruction and rejection checks passed
ok
test_missing_predecessor (__main__.Delivery.test_missing_predecessor) ... ok
test_missing_recovery (__main__.Delivery.test_missing_recovery) ... patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
ok
test_older_rerun (__main__.Delivery.test_older_rerun) ... ok
test_transfer_choices (__main__.Delivery.test_transfer_choices) ... ok
test_wrong_identity (__main__.Delivery.test_wrong_identity) ... patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
ok

----------------------------------------------------------------------
Ran 6 tests in 11.704s

OK
Predecessor source-run-49101911046-1 manifest SHA256 9376d261abf462689f221218b47543c5ce3680e42c5d5829421a8f35431c5d37
Predecessor source-run-49101911046-1 manifest SHA256 9376d261abf462689f221218b47543c5ce3680e42c5d5829421a8f35431c5d37
~~~

## I32 corrections

Implementation 1bc645cc89f8eb48315ceb92d472e10f40f6b0f7. Local execution of patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
Delta reconstruction and rejection checks passed
Delta reconstruction and rejection checks passed
Delta reconstruction and rejection checks passed
Delta reconstruction and rejection checks passed
patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
patch bytes: 51 sha256: 959f4e2116def1b95d9a1dee1732b788f8db05e26c7df687d5255906f8907850
Delta reconstruction and rejection checks passed
Predecessor source-run-409-1 manifest SHA256 9376d261abf462689f221218b47543c5ce3680e42c5d5829421a8f35431c5d37
Predecessor source-run-409-1 manifest SHA256 9376d261abf462689f221218b47543c5ce3680e42c5d5829421a8f35431c5d37 passed all 10 tests in 11.723 seconds. The original six still pass. Added cases cover a future Gradle version and advanced installed floor, a simulated concurrent predecessor change, production APK checks with simulated SDK output and synthetic bytes, and Android consent wiring by source inspection. Real Java SPD1 reconstruction and transfer choice tests ran locally. No Android UI execution, signed artifact validation, live promotion or build.

Workflow YAML parsing and bash -n passed. Extracted branch and code checks accepted draft-v1.0.32 at 140902 and rejected 140901 and a mismatched draft-v1.0.31. Git whitespace checks passed. See scripts/promotion-review.md for the proposed exclusive manual gate and remaining non-atomic replacement risk.
