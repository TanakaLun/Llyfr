# Dual UI execution plan

- [x] Inspect workspace, current settings/navigation and COUI 2.1.0 sources and migration guide.
- [x] Pin Central Android artifacts; introduce shared semantic theme and component interfaces.
- [x] Migrate settings, navigation, notes, editors, overlays, viewer and licenses; design COUI About from example.
- [x] Persist stable style ids and independent material choices; support legacy backup defaults and atomic UI import.
- [x] Keep navigation and Scaffold content/slots stable across native container changes; add regression coverage.
- [x] GitHub Actions: Kotlin compilation, unit compatibility tests, lint and Debug APK.
- [x] GitHub Actions emulator: repeated switching with draft/query/filter/scroll/effect retention.
- [x] Review resolved dependencies and final residual direct-library scan.

Local Gradle builds are disabled at the user's request. All subsequent compilation runs on the
`feat/dual-ui-stacks` GitHub Actions branch. CI iterations have found and corrected nullable
Miuix Backdrop adapter issues and a missing dialog layout import. Passing compilation alone
will not be described as successful visual or interaction verification.

## Validation result

Code revision: `637e840`. GitHub Actions run:
https://github.com/TanakaLun/Llyfr/actions/runs/48488330681

- Debug Kotlin compilation, Debug APK assembly and Android lint passed.
- Three unit tests passed: stable preference identifiers and fallback, legacy backup defaults,
  and independent material settings round-trip.
- Lint reported no errors, 61 warnings and one hint.
- API 35 Pixel 6 emulator: two instrumentation tests passed, zero failures or skips.
  The real settings dropdown switched COUI → Miuix → COUI while keeping the settings page and
  Activity instance; snapshot state and SharedPreferences agreed after each selection. Activity
  recreation retained the choice. A separate nested-Scaffold regression switched six times and
  retained draft/query/filter/list position with one load and no disposal during switching.
- All four requested COUI Android artifacts resolved to 2.1.0. Compose UI/runtime resolved to
  1.13.1; no unresolved runtime dependencies were reported.
- Final business-page scan found no direct native component/theme/material dependencies.
  Style-specific back icons, retained navigation engine and existing paging utilities are intentional.

## Remaining manual verification

No local device/emulator was used. Automated Activity recreation is not a process-restart test.
The full visual and interaction matrix still needs device review: dark/dynamic/custom colors,
material sampling and power-save fallback, wide-screen layouts, rich-text editing and saving,
search/filter/selection flows, all dialogs and time pickers, back gestures, and end-to-end backup
import refresh. The passing state tests cover shared container retention, not every editor's
internal rich-text selection or every screen's appearance.

## Warning cleanup follow-up

- [x] Read the previous lint and compiler logs and keep dependency versions unchanged.
- [x] Fix Compose API conventions, obsolete SDK checks, SharedPreferences KTX usage,
  plural resources in all four locales, backup extraction rules, resource cleanup,
  themed launcher icon and modifier inspector metadata.
- [x] Migrate native and checklist text inputs to TextFieldState; retain state outside
  native UI branches and cover external model updates, callback count and selection.
- [x] Verify Kotlin compilation, unit tests, lint, APK and emulator regressions on Actions.

Dependency update notices are retained deliberately: this change does not upgrade unrelated
libraries or conceal warnings using a lint baseline or global suppression.

Initial warning cleanup validation revision: `15659bd`. GitHub Actions run:
https://github.com/TanakaLun/Llyfr/actions/runs/48492676763

- Debug Kotlin compilation, three compatibility unit tests, Android lint and Debug APK passed.
- Build logs contain no Kotlin compiler warnings. Lint now reports zero errors, ten warnings,
  and zero hints (previously 61 warnings and one hint). All ten remaining warnings are dependency
  update notices: Lifecycle (two), SQLite (one), Miuix (five), and Coil (two). Versions remain unchanged.
- The first emulator run passed the settings dropdown and repeated container-switch tests, but
  exposed selection collapse when the outgoing native text field lost focus. Revision `f0c17fd`
  captures selection/focus before native replacement and restores them after attachment.
  Follow-up Actions: https://github.com/TanakaLun/Llyfr/actions/runs/48494258768

Final warning cleanup validation revision: `f0c17fd`. Both Actions jobs passed:
https://github.com/TanakaLun/Llyfr/actions/runs/48494258768

- Kotlin compilation, three unit tests, lint and Debug APK passed again; no Kotlin compiler
  warnings in either build or Android test compilation. Lint remains at ten dependency update
  notices, zero errors and zero hints.
- API 35 Pixel 6 emulator: all three instrumentation tests passed, zero failures or skips.
  External draft updates do not echo callbacks, a user edit emits once, and native UI replacement
  retains the selected text range. Real settings switching and the six-switch nested-container
  draft/query/filter/scroll/effect regression also passed.
- The emulator host logged a native memory-unmap warning during startup; the test task completed
  successfully. This is separate from Kotlin and lint diagnostics.
- Local Gradle was not run. The manual visual/device matrix above remains unverified.
