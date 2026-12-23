# Mood states (decision 0011)

Five declared states and a skip. The same codes are used by the on-device selection, the stored daily answer, the mood histogram, the content tags (`unitContexts[].tagKey` of the `state` facet) and the digest's `mood.stateCode`.

| Code | Arabic label | English label |
| --- | --- | --- |
| `content` | مرتاح | Content |
| `grateful` | شاكر | Grateful |
| `sad` | حزين | Sad |
| `anxious` | قلق | Anxious |
| `overwhelmed` | مضغوط | Overwhelmed |

There is no `other`. Skipping stores nothing. The digest schema types `stateCode` as a generic `code`, so this list is enforced by the content build tool and the app, not by the schema; a sixth state is a decision and a migration, never an extra string.
