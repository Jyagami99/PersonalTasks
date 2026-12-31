# Firestore security and migration

The new client stores tasks under `users/{authenticatedUid}/tasks/{taskId}`.

## Deploying rules

Review `firestore.rules`, configure Firebase CLI to use this file in
`firebase.json`, and deploy with:

```bash
firebase deploy --only firestore:rules
```

Adding this file to GitHub does not deploy it. Validate using the Firebase
Emulator Suite before production deployment.

## Existing data

Previous releases stored tasks in the global `tasks` collection and did not
record an owner UID. The new client intentionally does not read that collection.
Do not copy legacy records to every user. Export and migrate only after an
independent, trustworthy mapping from each record to its rightful owner exists.
Back up the Firebase project before migration.

The legacy collection is denied to mobile clients by the supplied rules.
