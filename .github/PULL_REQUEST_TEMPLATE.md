## Summary

<!-- Briefly describe what this PR changes and why. -->

## Related Issue

<!-- Link the related issue, e.g. Closes #123 -->

## Type of Change

- [ ] Bug fix (non-breaking change that fixes an issue)
- [ ] New feature (non-breaking change that adds functionality)
- [ ] Breaking change (fix or feature that alters existing public API or behavior)
- [ ] Documentation / sample update
- [ ] Refactoring / test / CI improvement

## Verification

<!-- List the commands you ran locally (e.g. desktopTest, testDebugUnitTest, checkKotlinAbi, validateDebugScreenshotTest). -->

- [ ] `git diff --check origin/main...HEAD`
- [ ] `./gradlew :pickers:desktopTest :pickers:testDebugUnitTest --no-daemon`
- [ ] `./gradlew :sample:compileDebugKotlinAndroid :sample:compileKotlinDesktop --no-daemon`
- [ ] `./gradlew :pickers:checkKotlinAbi --no-daemon`
- [ ] `./gradlew :screenshot-tests:validateDebugScreenshotTest --no-daemon` (required if UI rendering changed)

## Checklist

- [ ] New public declarations in `:pickers` follow Kotlin explicit API mode (`public` + explicit return types)
- [ ] Public configuration/model types are `@Immutable` classes (no new public `data class`)
- [ ] Updated `pickers/api/` via `:pickers:updateKotlinAbi` if public API changed
- [ ] Added or updated unit / Robolectric / screenshot tests covering this change
- [ ] Updated KDoc, `README.md`, `README_KO.md`, and `CHANGELOG.md` if user-facing behavior or API changed

## Screenshots / Recordings

<!-- If this PR changes visual appearance or sample UI, attach before/after screenshots or recordings. -->
