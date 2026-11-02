# Local release keystore

`windy-release.jks` is a throwaway key generated for this workspace so `./gradlew :app:assembleRelease` can produce an installable APK.

| | |
|---|---|
| File | `keystore/windy-release.jks` |
| Alias | `windy` |
| Store password | `windy-local` |
| Key password | `windy-local` |

Do not use this key for a public release. Generate your own keystore and point `app/build.gradle.kts` `signingConfigs.windy` at it before distributing Windy outside this project.
