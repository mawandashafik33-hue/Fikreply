# Auto Reply Android app

A minimal Android Studio project that can send a preset reply through an inline reply action exposed by supported message notifications.

## Included
- Master enable/disable switch (off by default)
- Editable reply text
- Button to open Android notification-listener access settings
- Supported package allowlist: WhatsApp, WhatsApp Business, Telegram, Messenger and Google Messages
- 60-second per-sender cooldown

## Build the APK
1. Install Android Studio and its Android SDK (API 35) on a computer.
2. Open this folder in Android Studio.
3. Allow Gradle sync to finish. Use JDK 17.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Android Studio will show the generated debug APK location, normally `app/build/outputs/apk/debug/app-debug.apk`.

## First run
1. Install the APK on your Android phone.
2. Open **Auto Reply**.
3. Tap **Grant notification access**, find Auto Reply, and grant access in Android Settings.
4. Set the reply text, save, and only then enable automatic replies.

## Important limitations
- Android notification access is powerful: it can expose message previews and sender names. Grant it only to software you trust.
- The app does not read full chat history. It uses the text exposed in notifications.
- Replies are possible only when the messaging app exposes a compatible `RemoteInput` reply action in that notification.
- Group chats, hidden previews, bundled notifications, and app/version differences may prevent replies or make sender identification imperfect.
- The cooldown is held in memory and resets if Android recreates the service.
- This is a starter project, not a verified release build. Test with a consenting contact before relying on it.

## Build from an Android phone using GitHub Actions

This project includes `.github/workflows/build-apk.yml` so GitHub can compile the APK in the cloud.

1. In your phone browser, sign in to GitHub and create a **new private repository**.
2. Upload the contents of this project ZIP to the repository (upload the files inside `AutoReplyApp`, not the outer folder).
3. Open the repository's **Actions** tab. If prompted, enable GitHub Actions.
4. The workflow starts automatically after you push files to `main` or `master`. You can also select **Build Auto Reply APK** and tap **Run workflow**.
5. Open the completed workflow run, scroll to **Artifacts**, and download `AutoReply-debug-apk`.
6. Extract the downloaded artifact ZIP to get `app-debug.apk`, then open it on your Android phone to install. Android may ask you to allow installs from that browser or file manager.

The generated APK is a debug build, not a Play Store release. Review Android's installation warning and only grant notification access if you trust the app. Test replies with a consenting contact.
