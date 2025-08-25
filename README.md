# Build and Run Guide

This document explains how to build and run **GPTAndroidService** from source.

---

## 1. Prerequisites
- **Android Studio** (latest stable) with Android SDK 34 installed  
- **Java Development Kit (JDK) 17 or later**  
- Internet access to fetch Gradle dependencies

---

## 2. Configure the OpenAI API Key

The project requires an **OpenAI API key**.  
This key must not be committed to version control. The project is already configured to ignore sensitive files like `local.properties`.

### Option A — Using `local.properties` (recommended for local builds)
1. In the project root, open (or create) the file `local.properties`.  
2. Add your API key:  
   ```
   openai.api.key=YOUR_REAL_KEY
   ```

> ⚠️ This file is personal and should never be pushed to GitHub.

### Option B — Passing the key as a Gradle property
When building from the command line, pass the property:
```bash
./gradlew assembleDebug -Popenai.api.key=YOUR_REAL_KEY
```

This will inject the key into the build without requiring `local.properties`.

---

## 3. Building the APK

### Using Android Studio
1. Open the project folder in Android Studio.  
2. Let Gradle sync.  
3. Use **Run ▶️ app** or **Build → Make Project**.  

### Using the command line
```bash
./gradlew clean assembleDebug
```

The generated APK will be located in:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 4. Accessing the key in code

The key is exposed to your code as a build constant:

```kotlin
val key = BuildConfig.OPENAI_API_KEY
```

---

## 5. Security Notes
- **Never commit your API key**. Rotate it immediately if exposed.  
- Any key placed in an APK can be extracted by third parties.  
- For production, it is strongly recommended to **route requests through a backend server** that holds the key securely and enforces authentication/quotas.  

---

## 6. Troubleshooting
- **Key is null in the app** → Ensure `local.properties` contains the correct entry, or pass the property with `-Popenai.api.key`.  
- **Gradle sync fails** → Verify JDK 17+ is installed and `compileSdk = 34` is available.  
- **Accidentally committed a key** → Remove the commit and rotate the key in your OpenAI dashboard.

---

## License
This project is released under the [MIT License](../LICENSE).
