# Shannu AI Android project — version 1.2

## Included
- Existing Hindi chat connected to the configured Shannu AI server.
- Android Hindi text-to-speech (voice gender depends on the device's installed Hindi voice engine).
- A 3D female avatar area powered by Three.js in Android WebView.
- The avatar model is loaded online from models.codelove.in. Internet access is required to load the 3D model and Three.js libraries.

## Important limitations
- The avatar has subtle idle/talking movement; true facial lip-sync, blinking, and the separate skeletal animation clips are not implemented in this version.
- The app has not been built or device-tested in this workspace. Use the included GitHub Actions workflow to build a debug APK, then test it on the Android phone.
- The chat backend may return an error if its API service has no available credits or is asleep.

## 3D model license
Female Adult 01 is listed by models.codelove.in as MIT licensed. Keep its license information with distributed builds. Model source: https://models.codelove.in/models/female-adult-01/
