# Simple Calculator for Android

A small, native Android calculator built with Java and the Android SDK. It is intended as a starter project for developers learning how an Android app is structured, built, and packaged.

The app supports addition, subtraction, multiplication, division, percent, sign toggle, decimal input, clear, delete, and repeated equals. The current installable APK is [`SimpleCalculator-v1.0.apk`](./SimpleCalculator-v1.0.apk).

## What this project uses

| Component | Configuration |
| --- | --- |
| Language | Java 17 |
| UI | Android Views and XML layouts |
| Build system | Gradle Wrapper 8.9 |
| Android Gradle Plugin | 8.7.3 |
| Compile SDK | Android 15 / API 35 |
| Minimum Android version | Android 6.0 / API 23 |
| Target SDK | API 34 |
| Application ID | `com.example.simplecalculator` |
| Third-party runtime libraries | None |

The app has no network permission, backend, or data storage. Its calculation state exists only while the activity is running.

## Architecture

This is deliberately a small, single-screen app. `MainActivity` owns both the calculator state and its button interaction logic; the XML resource files define the screen and visual styling.

```text
Android launcher
      |
      v
AndroidManifest.xml -- starts --> MainActivity
                                     |
                       loads activity_main.xml
                                     |
                      binds keypad buttons
                                     |
                    onKeyPressed(button label)
                                     |
             calculator state + arithmetic methods
                   /                   \
          expression TextView       display TextView
```

### Main building blocks

- **`AndroidManifest.xml`** declares the application, app label/icon, and exported launcher activity. The activity is locked to portrait orientation.
- **`MainActivity.java`** initializes the screen, connects keypad buttons to the calculator logic, stores the current calculation state, and refreshes the display.
- **`activity_main.xml`** describes the vertical screen: expression preview, result display, and five rows of keypad buttons.
- **`res/values/`** contains app text, colors, theme, and reusable keypad styles.
- **`res/drawable/`** contains the calculator icon and button backgrounds.
- **Gradle files** configure the Android app module, SDK levels, Java compatibility, plugin repositories, and the Gradle wrapper.

### Calculator state and behavior

The calculator uses immediate, two-operand evaluation rather than parsing a full expression. For example, entering `2 + 3 × 4` evaluates `2 + 3` when `×` is pressed, then continues with `5 × 4`. Operations are therefore applied left to right.

`MainActivity` keeps these pieces of state:

- `input`: the number currently shown on screen, held as text so the user can enter a decimal point.
- `storedValue` and `pendingOperator`: the first operand and the operation waiting for its second operand.
- `waitingForOperand`: indicates that a new digit should start the next number.
- `lastOperator` and `lastOperand`: allow pressing equals repeatedly to repeat the previous operation.
- `showingResult` and `hasError`: control result-entry behavior and division-by-zero/overflow recovery.

The interaction path is:

1. A button tap is routed to `onKeyPressed`.
2. Digit, decimal, clear, delete, sign, and percent keys update the current input or state.
3. An operator tap stores the current value; if an operation was already pending, it evaluates that operation first.
4. Equals evaluates the pending operation. Division by zero and non-finite results show `Error`.
5. `updateDisplay` writes the current input to the result `TextView`.

Input is limited to 12 digits (not counting a minus sign or decimal point). Results are formatted with up to 10 fractional digits and a period as the decimal separator. Percent divides the displayed value by 100; it is not contextual percentage arithmetic.

**Implementation note:** keypad actions are currently identified from their displayed button text. If a button label changes, update the matching cases in `onKeyPressed` as well.

## Build prerequisites

Install:

1. **JDK 17**.
2. **Android Studio** (recommended) or the Android SDK command-line tools.
3. Android SDK **Platform 35**.

The Gradle Wrapper downloads Gradle 8.9 automatically on the first build. The Android Gradle Plugin may also download its required build tools and dependencies. Accept the Android SDK licenses when prompted. No separate Gradle installation is needed.

## Build and run

### Android Studio

1. Clone or download this repository.
2. In Android Studio, choose **Open** and select the project root (the folder containing `settings.gradle`).
3. Allow Gradle sync and install any SDK components Android Studio requests.
4. Select an emulator or connect an Android device with USB debugging enabled.
5. Press **Run** to build, install, and launch the app.

### Command line

From the project root:

```sh
# Compile, package, and debug-sign the APK
./gradlew assembleDebug

# Optional: remove previous outputs, then build again
./gradlew clean assembleDebug

# Optional: install to a connected device/emulator
./gradlew installDebug
```

On Windows, run `gradlew.bat` instead of `./gradlew`. For a connected device, `adb install -r app/build/outputs/apk/debug/app-debug.apk` also installs or replaces the app.

The generated debug APK is:

```text
app/build/outputs/apk/debug/app-debug.apk
```

The checked-in convenience copy [`SimpleCalculator-v1.0.apk`](./SimpleCalculator-v1.0.apk) was built from this project. After rebuilding, copy the new APK to that filename if you want to update the convenience copy:

```sh
cp app/build/outputs/apk/debug/app-debug.apk SimpleCalculator-v1.0.apk
```

## Install and share the APK

The debug APK is signed automatically with the machine's local Android debug key and can be sideloaded on Android 6.0 or newer. Transfer it to the phone, open it, and approve the Android prompt to allow installation from that file manager or browser.

You can share the APK through a network drive or attach it to a GitHub Release. Recipients may need to approve the install prompt on their device. A debug APK is suitable for development and direct testing, but **not** for Google Play publication or long-term production distribution.

For production distribution, create and protect a release signing key, configure a `release` signing setup outside source control, and build a signed release APK or Android App Bundle. Never commit a keystore or its passwords to GitHub. Keep the same signing key for future updates; Android will reject an update signed with a different key.

## Extending the project

For a larger app, consider moving calculation state and behavior out of `MainActivity` into a separate calculator/model class, then add focused unit tests for arithmetic and state transitions. A `ViewModel` can preserve UI state across configuration changes. Keep user-visible text in `strings.xml`, add new appearance values to resources, and update the manifest only when adding app-level components or permissions.

## Current limitations

- No automated unit or UI tests are included yet.
- Calculator state is not saved when Android destroys/recreates the activity.
- The calculator evaluates one operation at a time from left to right; it does not support parentheses or standard operator precedence.
- The project currently provides a debug-signed APK, not a production release build.
