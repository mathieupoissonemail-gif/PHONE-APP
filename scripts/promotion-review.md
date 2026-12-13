# Development promotion proposal for supervisor review

No writer is enabled. A successful verification grants no publication authority.
Keep the reviewed signer and both protected archives in release-policy.json.
Advance installed only after owner-confirmed device acceptance and independent
verification of archive tag, code, version, APK digest and signer. Changing
recovery requires separate approval. Gradle versionName determines the draft ref.

## Manual gate after separate authorization

1. Record approval for one exact repository, draft head SHA, workflow path,
   successful run ID and attempt, archive tag, APK digest, code, policy revision,
   ordered optional tags and proposed delivery manifest SHA-256. Bind approval
   to the current development release ID, manifest asset ID and byte digest,
   predecessor tag, code, commit and APK digest. Expire on any change.
2. Require a single authorized writer with exclusive access throughout.
   Suspend competing repair jobs and API writers under separate authorization.
   If exclusivity cannot be established, stop. GitHub release asset replacement
   has no atomic compare-and-swap. A workflow concurrency group alone cannot
   exclude outside writers. Deleting then uploading can leave a missing pointer.
3. With separate staging approval, preserve archived APK and original manifest.
   Stage only reviewed patches and delivery-manifest.json on the exact archive.
   From the reviewed checkout run
   `python3 -B scripts/delivery.py TAG NEW_DIRECTORY --public` with the approved
   ordered --recent arguments. Require success and the approved digest. This
   checks the public manifest and reconstructs the downloaded target from each
   patch. Never rebuild or substitute another attempt.
4. Immediately before replacement, read the authenticated release, asset bytes,
   current draft head and run again. Compare every approved field, public and API
   predecessor bytes, and require strictly higher code than predecessor and
   installed with no version regression. Stop on stale data, missing assets,
   mismatches or uncertainty. Preserve predecessor bytes for incident recovery.
5. Only the authorized operator may replace development-channel/build-manifest.json
   with the verified delivery-manifest.json bytes. Read back via authenticated
   API and fresh public URL, compare exact bytes and digest, and record asset ID,
   run and timestamp before releasing exclusivity. On timeout, missing asset or
   disagreement freeze writes, report indeterminate state and request supervised
   recovery. Never blindly retry, restore over a newer pointer or touch stable.
