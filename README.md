# RIDER Water Manager

**Smart Water Supply Tracking, Community Reports and Area Management by RIDER.**

> Project status: planning and repository foundation. This README defines the intended product scope. Android source implementation, backend services and admin dashboard have not yet been added.

## 1. Product vision

RIDER Water Manager is planned as a water-supply information and community coordination platform for households, housing societies, villages, local water operators and municipal teams.

It brings area-wise water schedules, supply updates, actual supply history, community confirmations, water-problem reports and complaint tracking into one application.

The app must clearly distinguish:
- **Official update:** entered or confirmed by an authorized water operator or administrator.
- **Community report:** submitted by a resident and not yet officially verified.
- **Community-confirmed event:** supported by multiple eligible local confirmations, but not automatically an official authority statement.
- **Prediction / estimate:** calculated from historical records and always labelled as an estimate.

The app must never present an estimate or an unverified report as confirmed live municipal information.

## 2. Planned user roles

- **Resident:** view schedules, receive area alerts, confirm supply events and submit reports.
- **Community Reporter:** submit detailed reports and optional photo/video evidence.
- **Water Operator:** publish authorized supply updates and respond to assigned issues where access is granted.
- **Society / Area Manager:** manage a permitted society or locality, publish local notices and review reports.
- **Admin:** manage areas, users, roles, schedules, moderation, complaints and platform settings.

Role permissions must be enforced by the backend, not only hidden in the UI.

## 3. Planned features

### 3.1 Smart Water Schedule
- Show daily, weekly and date-specific water-supply schedules.
- Organize schedules by country/state/city where configured, ward, village, locality, society and supply zone.
- Show expected start time, expected end time and expected duration.
- Support recurring schedules, one-time changes and special announcements.
- Show the source, last-updated time and verification status for each schedule.
- Keep the latest available schedule cached for offline viewing.

### 3.2 Smart Notifications and Alerts
- Remind residents before their expected supply window.
- Notify users when an authorized operator publishes a start, delay, cancellation, restoration or schedule-change update.
- Notify users when a relevant community report is submitted or its status changes, subject to notification preferences.
- Support area-specific subscriptions and quiet hours.
- Avoid claiming that a notification proves water is physically flowing; it communicates the recorded update.
- Use Firebase Cloud Messaging or an equivalent push service for remote notifications. Local reminders can use Android scheduling APIs.

### 3.3 Supply Status and Live Community Confirmation
- Display statuses such as Scheduled, Expected, Reported Started, Officially Confirmed Started, Delayed, Interrupted, Completed and Cancelled.
- Allow eligible residents to confirm whether supply has started or stopped in their locality.
- Record confirmation time and the selected area; request precise location only when necessary and with permission.
- Show confirmation counts and freshness without exposing private resident details.
- Apply duplicate limits, rate limits, moderation and suspicious-report handling.
- Keep operator-confirmed status visually distinct from community confirmations.

### 3.4 Water Duration and Actual Supply Tracking
- Record actual start and stop times from authorized updates or clearly labelled community observations.
- Calculate observed duration and compare it with the planned duration.
- Show the difference between scheduled and observed supply.
- Indicate incomplete records when start or stop confirmation is missing.
- Do not infer actual flow duration solely from a scheduled time.

### 3.5 Water Supply History
- Browse daily, weekly and monthly supply history.
- Filter by area, supply zone, date range and status.
- Compare scheduled timing with reported or officially confirmed timing.
- Show delay frequency, observed duration and missing-data indicators.
- Export selected history to PDF or CSV for permitted users.

### 3.6 No-Water, Delay and Cancellation Updates
- Submit a no-supply or delayed-supply report.
- Allow authorized operators or admins to publish a reason and next expected update.
- Store reason categories such as maintenance, pipeline repair, electricity interruption, low reservoir level, scheduled work or unknown.
- Mark a reason as Official only when supplied or confirmed by an authorized source.
- Show an unknown or pending reason rather than inventing an explanation.
- Notify affected area subscribers when the status changes.

### 3.7 Water Problem and Quality Reports
Residents can submit reports for:
- No water supply.
- Low water pressure.
- Dirty, discoloured or unusual-smelling water.
- Suspected contamination or other water-quality concerns.
- Pipeline leakage or overflow.
- Damaged valves, taps or public water points.
- Unexpected supply timing or repeated interruptions.
- Other water-related issues.

Report fields may include area, category, description, time observed, optional photo/video evidence and contact preference. Water-quality reports are observations, not laboratory diagnoses; urgent public-health concerns should be escalated to the relevant authority.

### 3.8 Complaint Tracking and Resolution
- Generate a unique complaint / report tracking ID.
- Support statuses: Submitted, Received, Under Review, Assigned, In Progress, Update Required, Resolved, Rejected and Reopened.
- Record status changes, responsible role, comments and timestamps.
- Allow residents to add follow-up information.
- Require a resolution note before a report is marked resolved.
- Show expected update dates only when provided by an authorized operator.
- Keep an auditable history and protect reporter contact details.

### 3.9 Community Verification and Moderation
- Allow multiple residents to confirm or dispute a local supply observation.
- Detect likely duplicate reports for the same area and time window.
- Apply account-level rate limits and abuse reporting.
- Provide moderation queues for suspicious, conflicting or sensitive reports.
- Display confidence or confirmation counts only when the method is documented.
- Never treat popularity alone as official verification.

### 3.10 Area and Supply-Zone Management
- Support configurable area hierarchy: city/town, ward, village, locality, society and supply zone.
- Allow authorized admins to create and maintain area records.
- Associate schedules, announcements, reports and operators with the correct zone.
- Support users who subscribe to more than one area, where permitted.
- Prevent users from editing areas or official schedules without authorization.

### 3.11 Admin and Operator Dashboard
A planned responsive web dashboard will support:
- Area, ward, village, society and supply-zone management.
- Schedule creation, recurring schedules and emergency changes.
- Official supply status and reason announcements.
- Report review, assignment, moderation and resolution.
- User and role management.
- Area-wise supply and complaint summaries.
- Audit history and downloadable reports.
- Notification publishing and delivery-status monitoring where supported.

### 3.12 Maps and Location
- Optional map view for configured supply zones and reported public issues.
- Use coarse area selection by default.
- Request device location only for a clear user-facing purpose and with consent.
- Do not expose a reporter's exact home location publicly.
- Allow manual area selection when location permission is denied.

### 3.13 Languages and Accessibility
- Planned languages: Marathi, Hindi and English.
- Keep dates, times, units and status labels consistent across languages.
- Support readable text sizes, screen readers, clear contrast and accessible controls.
- Allow users to change language independently of device language.

### 3.14 User Account, Privacy and Preferences
- Support account creation and sign-in when cloud features are enabled.
- Allow notification preferences and area subscriptions.
- Provide account and report privacy controls.
- Collect only the information needed for the selected feature.
- Protect personal data and uploaded evidence with access controls.
- Define retention and deletion policies before public launch.
- Never place API keys, passwords or private tokens in source code.

### 3.15 Backup, Export and Analytics
- Export permitted supply history and complaint records to PDF/CSV.
- Provide area-wise summaries for authorized operators and admins.
- Show the selected date range, source and verification status in reports.
- Provide safe backup and restore procedures for locally stored data.
- Label missing or estimated data instead of treating it as verified.

## 4. Main resident workflow

1. Resident selects or joins their locality, society or supply zone.
2. App displays the latest available schedule and its source/update time.
3. Resident configures reminders and area notifications.
4. When supply is expected, the app shows the current recorded status.
5. Residents may submit a clearly labelled community confirmation.
6. Authorized operators can publish official start, delay, interruption or completion updates.
7. Residents can report water problems with details and optional evidence.
8. The system issues a tracking ID and displays the report status.
9. Residents receive relevant status updates and can review area history.

## 5. Main operator workflow

1. Authorized operator signs in to the admin dashboard.
2. Operator selects an assigned supply zone.
3. Operator publishes or updates the schedule with source and effective date.
4. Operator posts an official status or reason when verified.
5. Operator reviews incoming community reports and assigns them where appropriate.
6. Operator updates progress and adds a resolution note.
7. Dashboard summarizes supply history and unresolved reports for the permitted area.

## 6. Technical architecture

### Android application
- Platform: Native Android.
- Language: Kotlin.
- UI: Jetpack Compose + Material 3.
- Architecture: feature-oriented MVVM, repositories and use cases.
- Async/state: Kotlin Coroutines and Flow.
- Local database: Room (SQLite).
- Preferences: DataStore.
- Background work: WorkManager for deferrable sync and local maintenance.
- Notifications: Android notification channels and local scheduling; remote push through Firebase Cloud Messaging or an equivalent provider.
- Media: Android Photo Picker / system document picker for user-selected evidence.
- Minimum Android version: planned API 24 (Android 7.0) or newer.
- Compile/target SDK: pin a currently supported SDK when implementation begins.

### Backend and services
Cloud services are required for cross-device accounts, shared area schedules, remote notifications, operator updates and complaint synchronization. The final provider is not yet selected.

Possible backend direction:
- Firebase Authentication or an equivalent identity provider.
- Firestore / Cloud Functions or Supabase (PostgreSQL, Auth and Edge Functions).
- Firebase Cloud Messaging or equivalent push delivery.
- Object storage for user-submitted evidence, with access rules and retention limits.
- Server-side authorization, audit logs, validation, rate limits and abuse protection.

The product must not depend on a paid AI API for its core workflows. Provider selection must consider operating cost, privacy, data residency, scale and marketplace buyer setup requirements.

### Admin dashboard
- Planned responsive web app: React + TypeScript.
- UI: accessible component system.
- Data access: authenticated backend APIs with role-based authorization.
- Dashboard must not expose admin credentials or service-role keys in client code.

### Offline behaviour
- Cached schedules and previously loaded history remain viewable offline.
- Users may draft reports offline and submit them when connectivity returns.
- Pending actions must show Pending Sync until the server confirms receipt.
- Conflict handling must preserve timestamps and audit history.
- Remote status and notification delivery require network access; the app must not imply offline data is live.

## 7. Suggested project structure

```
app/
  src/main/
    java/com/rider/watermanager/
      core/
        database/
        network/
        notifications/
        permissions/
        location/
        ui/
      data/
        local/
        remote/
        repository/
      domain/
        model/
        repository/
        usecase/
      feature/
        dashboard/
        areas/
        schedule/
        supplystatus/
        confirmations/
        history/
        reports/
        complaints/
        notifications/
        profile/
        settings/
      navigation/
    res/
backend/
  functions/
  rules/
admin-dashboard/
  src/
    features/
      auth/
      areas/
      schedules/
      supply/
      reports/
      users/
.github/
  workflows/
    android-ci.yml
    autofix.yml
  dependabot.yml
README.md
```

The final package/application ID, backend provider, data model, role matrix and module boundaries must be confirmed during implementation.

## 8. Core data entities (planned)

- User: account identity, preferred language and settings.
- Area: area hierarchy and public display metadata.
- SupplyZone: defined service zone and assigned operator.
- Schedule: planned date/time, duration, recurrence and source.
- SupplyEvent: actual or reported start/stop, status, source and verification.
- CommunityConfirmation: user confirmation, area, time and moderation state.
- WaterReport: category, description, area, evidence references and timestamps.
- ComplaintStatusEvent: status transition, actor, note and time.
- Announcement: official or community notice with audience and expiry.
- NotificationPreference: subscribed areas, categories and quiet hours.
- AuditEvent: security-relevant changes to schedules, roles and official records.

## 9. Security, privacy and data integrity requirements

- Enforce authorization on the server for every protected operation.
- Residents must not be able to publish official supply updates.
- Keep community observations separate from operator-confirmed information.
- Validate timestamps, area membership, report size and uploaded file types.
- Apply rate limits, spam controls and duplicate detection.
- Protect evidence files with scoped access and expiring links where appropriate.
- Minimize location collection and never publish exact household coordinates.
- Maintain audit history for official schedules, status updates and complaint changes.
- Provide clear consent, retention and deletion rules.
- Do not expose backend service keys in the Android app or web dashboard.
- Make notification text privacy-conscious, especially on lock screens.

## 10. Build, automation and release

- `.github/workflows/android-ci.yml`: intended to run Android unit tests and lint when a Gradle project and wrapper are present.
- `.github/workflows/autofix.yml`: runs configured Kotlin formatting tasks (Spotless and/or ktlint) when available.
- `.github/dependabot.yml`: weekly dependency update checks for Gradle and GitHub Actions.
- Keep secrets in repository/environment secret storage, never in commits.
- Document buyer setup, backend configuration, notification setup, admin creation and deployment steps before marketplace release.

## 11. Implementation checklist

- [ ] Confirm product scope, app identity, application ID and SDK levels.
- [ ] Finalize area hierarchy and role-permission matrix.
- [ ] Design database schema and migration strategy.
- [ ] Implement Android navigation, theme, language and accessibility foundation.
- [ ] Implement area selection and subscriptions.
- [ ] Implement schedule view and local reminders.
- [ ] Implement backend authentication and secure authorization.
- [ ] Implement operator schedule and official status publishing.
- [ ] Implement community supply confirmations and moderation.
- [ ] Implement supply history and planned-versus-observed comparisons.
- [ ] Implement water problem reports and evidence upload.
- [ ] Implement complaint tracking, status history and resolution notes.
- [ ] Implement remote notifications and preference controls.
- [ ] Implement admin dashboard and area management.
- [ ] Implement PDF/CSV exports and audit reports.
- [ ] Add offline drafts, pending sync and conflict handling.
- [ ] Add automated tests for permissions, schedule changes, reports and sync.
- [ ] Verify on supported Android emulator/device versions.
- [ ] Prepare privacy policy, backend deployment guide and marketplace documentation.
- [ ] Prepare signed release and complete buyer handover package.

---

**RIDER** · Know Your Water. Track Every Update.
