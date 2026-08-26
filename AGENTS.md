# Release Workflow

When changing the Android app version, complete the full release flow:

1. Update `versionName` and increment `versionCode` in `app/build.gradle.kts`.
2. Update the current version references in the release documentation.
3. Build and verify the local release APK with `./scripts/build-apk.sh release`.
4. Commit the version bump, push `master`, and create an annotated tag named `v<version>`.
5. Create the matching GitHub Release and attach `app/build/outputs/apk/release/app-release.apk`.

The local APK build and the GitHub Release are both required for every version bump. Keep unrelated existing worktree changes out of the release commit.
