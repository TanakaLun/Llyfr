# Dual UI execution plan

- [x] Inspect workspace, current settings/navigation and COUI 2.1.0 sources and migration guide.
- [x] Pin Central Android artifacts; introduce shared semantic theme and component interfaces.
- [x] Migrate settings, navigation, notes, editors, overlays, viewer and licenses; design COUI About from example.
- [x] Persist stable style ids and independent material choices; support legacy backup defaults and atomic UI import.
- [x] Keep navigation and Scaffold content/slots stable across native container changes; add regression coverage.
- [ ] GitHub Actions: Kotlin compilation, unit compatibility tests, lint and Debug APK.
- [ ] GitHub Actions emulator: repeated switching with draft/query/filter/scroll/effect retention.
- [ ] Review resolved dependencies and final residual direct-library scan.

Local Gradle builds are disabled at the user's request. All subsequent compilation runs on the
`feat/dual-ui-stacks` GitHub Actions branch. CI iterations have found and corrected nullable
Miuix Backdrop adapter issues and a missing dialog layout import. Passing compilation alone
will not be described as successful visual or interaction verification.
