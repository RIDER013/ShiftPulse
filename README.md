# RIDER ShiftPulse

**Factory shift handover and production continuity app by RIDER.**

> Project status: planning and repository foundation. This repository currently contains the product specification and automation scaffolding; Android source implementation has not yet been added.

## 1. Product goal

RIDER ShiftPulse is planned to help factory teams hand over accurate, actionable information between shifts. It brings machine status, production progress, downtime, pending issues and evidence into one structured record so the incoming team can continue work with context.

The core workflow must work offline. Data should remain on the device until an authorized sync mechanism is deliberately added.

## 2. Planned features

### Smart Shift Handover
- Create shift records with date, shift, department, line and responsible staff.
- Record completed work, current status, safety/quality notes and pending tasks.
- Incoming-shift acknowledgement and handover history.
- Carry unresolved issues forward automatically into the next shift draft.
- Show clear ownership, priority and due/update date for each pending item.

### Machine QR Profiles
- Create a profile for each machine or workstation.
- Generate and scan a QR code to open the local machine profile.
- Store machine ID, line, operating instructions, status and maintenance notes.
- Show recent handovers and unresolved issues linked to that machine.
- QR codes must contain only a safe local identifier, not private credentials.

### Production Tracker
- Record planned vs. completed production quantities.
- Capture product/batch, line, shift and relevant notes.
- Display progress and variance in simple summaries.
- Allow authorized corrections with an audit trail.

### Downtime Analyzer
- Record downtime start/end, duration, machine and reason.
- Categorize reasons such as breakdown, changeover, material shortage and planned maintenance.
- Summarize downtime by machine, reason and shift.
- Avoid presenting estimates as verified machine telemetry.

### Voice-to-Log
- Record a voice note and optionally convert speech to text using Android-supported on-device capabilities when available.
- Always allow manual review and editing before saving.
- Preserve the original note only when the user chooses to keep it.
- Clearly indicate when speech recognition requires an external service or network.

### Pending Issue Carry Forward
- Carry open issues to the next shift.
- Assign priority, owner, status and target update date.
- Keep comments and status history.
- Prevent an issue from being marked resolved without a recorded resolution note.

### Shift Comparison
- Compare production, downtime and pending issue summaries across shifts.
- Provide trends and clear date/shift filters.
- Label missing data rather than treating it as zero.

### Photo Evidence
- Attach user-selected photos to machine events, handovers and issues.
- Add timestamp and optional caption.
- Store files locally with controlled access.
- Ask before sharing or exporting images.

### Roles and reports
- Planned roles: Operator, Supervisor and Admin.
- Role-based permissions for editing, approval and configuration.
- Export shift handover and production summaries to PDF/CSV.
- Reports must show the selected date range and data source.

## 3. Main workflow

1. Supervisor or authorized user creates the shift.
2. Team records machine status, production and downtime events.
3. Open issues are assigned and tracked.
4. Outgoing team reviews and submits the handover.
5. Incoming team acknowledges the handover.
6. Unresolved issues appear in the next shift's pending list.
7. Supervisor reviews comparisons and exports reports when needed.

## 4. Technical direction

- Platform: Native Android
- Language: Kotlin
- UI: Jetpack Compose + Material 3
- Local database: Room (SQLite)
- Preferences: DataStore
- Architecture: feature-oriented, repository pattern, ViewModel and Kotlin Coroutines/Flow
- Offline-first: all core shift, issue and production records available locally
- Optional future sync: only after backend, authentication, conflict handling and privacy rules are designed
- Minimum Android version: planned API 24 (Android 7.0) or newer
- Compile/target SDK: select and pin a currently supported SDK when implementation begins

## 5. Suggested project structure

```
app/
  src/main/
    java/com/rider/shiftpulse/
      core/
      data/
      domain/
      feature/
        dashboard/
        shifts/
        machines/
        production/
        downtime/
        issues/
        voice/
        reports/
        settings/
      ui/
    res/
.github/
  workflows/
    android-ci.yml
    autofix.yml
  dependabot.yml
README.md
```

The final application ID, role model and module layout must be confirmed during implementation.

## 6. Build and automation

- `.github/workflows/android-ci.yml`: runs Android unit tests and lint when a Gradle project and wrapper are present.
- `.github/workflows/autofix.yml`: runs configured Kotlin formatting tasks (Spotless and/or ktlint) on pull requests or manual dispatch. It does not invent or overwrite source files.
- `.github/dependabot.yml`: weekly checks for Gradle and GitHub Actions dependency updates.
- Workflows use GitHub's built-in token only where needed. No API key or personal secret is committed.

### Secrets and future integrations

The offline core does not need secrets. If cloud sync, notifications or speech services are approved later, add only the required values through GitHub **Settings → Secrets and variables → Actions**. Keep secret values out of source code, README, commits, screenshots and issue reports.

## 7. Quality, safety and data requirements

- Keep core shift handover usable without internet.
- Record who created or changed a handover when account/role features are enabled.
- Validate numeric production and downtime entries.
- Preserve issue history and prevent silent overwrites.
- Handle duplicate syncs and future offline/online conflicts safely.
- Restrict photo/file access to authorized users.
- Provide backup/export and restore validation.
- Test Room migrations, shift rollover, carry-forward and report totals.

## 8. Current implementation checklist

- [ ] Create native Android Gradle project and wrapper.
- [ ] Confirm application ID and SDK levels.
- [ ] Design Room schema and migrations.
- [ ] Implement shift creation and handover workflow.
- [ ] Implement machine profiles and QR flow.
- [ ] Add production and downtime tracking.
- [ ] Add pending issue carry-forward and status history.
- [ ] Add voice notes and photo evidence.
- [ ] Add role permissions and PDF/CSV reports.
- [ ] Add tests and verify on emulators.
- [ ] Prepare signed release and marketplace documentation.

---

**RIDER** · Every shift informed. Every issue carried forward.
