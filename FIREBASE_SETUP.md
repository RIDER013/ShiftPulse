# RIDER Water Manager — Firebase setup

Firebase is optional. The app keeps resident submissions in Room when no Firebase client configuration is supplied.

## Android client configuration
1. Create a Firebase project and register Android package `com.rider.watermanager`.
2. Enable **Authentication → Anonymous** for resident submission sessions.
3. Enable **Authentication → Email/Password** for administrator accounts.
4. Create a Cloud Firestore database.
5. Copy the Firebase Android client values into GitHub Actions repository secrets:
   - `RIDER_FIREBASE_API_KEY`
   - `RIDER_FIREBASE_APP_ID`
   - `RIDER_FIREBASE_PROJECT_ID`
   - `RIDER_FIREBASE_SENDER_ID`
6. For local builds, provide the same values as Gradle properties in your local `~/.gradle/gradle.properties`. Do not commit them. The app initializes Firebase from these values when all four are present.

Firebase Android client keys are identifiers, not admin credentials. Never place service-account JSON or private admin credentials in the APK or repository.

## Administrator authorization
The app must only expose admin operations to accounts whose Firebase ID token has the custom claim `admin: true`. Assign this claim from a trusted server using the Firebase Admin SDK. Never let the Android client assign its own admin claim.

## Firestore rules
Deploy the repository's `firestore.rules` file before enabling cloud writes. Review it against the final app data model and your deployment needs. The rules restrict complaint access to its owner or admins, and administrative changes to admins.

## Notifications
Enable Firebase Cloud Messaging and send messages to the app's registration tokens from a trusted server. Android 13+ requires the user to grant notification permission before notifications can be displayed. Do not send private resident data in notification payloads.

## Offline behavior
Resident complaints and community reports are first stored in the local Room database and a durable sync queue. Admin complaint-status changes, community-report verification/confirmations, and supply schedule publishing are also queued locally. WorkManager attempts delivery when network connectivity is available and Firebase is configured. Failed deliveries remain queued for retry.

For queued administrator operations, keep the administrator signed in until the pending sync count reaches zero. The app does not store administrator passwords for background retries. If the administrator signs out first, protected admin operations will remain pending until an authorized administrator signs in again and sync is retried.

The first app launch registers the current FCM token in `deviceTokens`. Actual push delivery still requires a trusted server or Cloud Function to send messages to those tokens; the Android app does not send privileged FCM messages itself.
