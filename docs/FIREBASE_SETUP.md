# Firebase wiring — Grama-Urja

This guide mirrors what examiners expect to see in an internship report: clear Firebase steps, JSON paths, and operational safeguards.

## 1. Create the Firebase project

1. Visit [Firebase console](https://console.firebase.google.com/) → **Add project**.
2. Enable Google Analytics only if you need broader dashboards (optional for VTU demo).

## 2. Register the Android app

1. Package name **must** match `applicationId`: `com.gramaurja.app`.
2. Download `google-services.json` and replace `app/google-services.json`.
3. In Android Studio run **Sync Project with Gradle Files**.

## 3. Enable Authentication

1. Firebase console → **Authentication** → **Sign-in method**.
2. Enable **Email/Password**.

## 4. Realtime Database schema

Default paths used in code (`FirebasePaths`):

```
zones/{zoneId}/name                 # string display label
users/{uid}/                        # profile fields (see below)
powerStatus/{zoneId}/               # live snapshot
powerHistory/{zoneId}/{pushId}/     # immutable audit rows
```

### `users/{uid}` fields

| Field | Type | Purpose |
| --- | --- | --- |
| `name` | string | Crowdsourcer display name |
| `phone` | string | Contact |
| `village` | string | Village label |
| `zoneId` | string | Transformer / feeder id typed by user |
| `zoneName` | string | Friendly label (defaults to id until admin maps it) |
| `admin` | bool | Grants admin UI (`false` by default) |
| `fcmToken` | string | Latest device token for direct pushes (optional) |

### `powerStatus/{zoneId}` fields

| Field | Type |
| --- | --- |
| `status` | `"ON"`, `"OFF"`, or `"UNKNOWN"` |
| `timestamp` | Unix millis |
| `updatedBy` | string |
| `updatedByUid` | string |
| `zoneName` | string (snapshot copy for dashboards) |

### `powerHistory/{zoneId}/{pushId}` fields

Same keys as `powerStatus` rows — generated via multi-path `updateChildren`.

## 5. Security rules (starter template)

**⚠️ Harden before production.** Below is a readable baseline for demos:

```json
{
  "rules": {
    "zones": {
      ".read": "auth != null",
      "$zoneId": {
        ".write": "auth != null && root.child('users').child(auth.uid).child('admin').val() == true"
      }
    },
    "users": {
      "$uid": {
        ".read": "auth != null && (auth.uid == $uid || root.child('users').child(auth.uid).child('admin').val() == true)",
        ".write": "auth != null && auth.uid == $uid"
      }
    },
    "powerStatus": {
      "$zoneId": {
        ".read": "auth != null",
        ".write": "auth != null && root.child('users').child(auth.uid).child('zoneId').val() == $zoneId"
      }
    },
    "powerHistory": {
      "$zoneId": {
        ".read": "auth != null",
        "$entryId": {
          ".write": "auth != null && (
            root.child('users').child(auth.uid).child('zoneId').val() == $zoneId ||
            root.child('users').child(auth.uid).child('admin').val() == true
          )"
        }
      }
    }
  }
}
```

Admins need manual `admin: true` under their user record.

## 6. Indexes

If you switch ordering from `orderByKey()` to `orderByChild("timestamp")`, create the composite index Firebase suggests in the console.

## 7. Cloud Messaging topics

Each handset calls:

```
FirebaseMessaging.subscribeToTopic("zone_<sanitizedZoneId>")
```

Sanitisation happens in `TopicIds.zoneTopic`.

Deploy `functions/index.js` (see repo) so writes to `/powerStatus/{zoneId}` broadcast `topic: zone_<...>` notifications with Kannada/English payloads.

## 8. Console checklist before demo day

- [ ] Authentication provider enabled.
- [ ] Realtime Database URL matches JSON (`firebase_url` entry inside `google-services.json`).
- [ ] FCM enabled (no extra Gradle steps beyond BOM).
- [ ] Sample nodes imported (`docs/sample_rtdb.json`).
- [ ] At least one account flagged `admin: true`.

That is everything required for a reproducible Firebase storyline in your report appendices.
