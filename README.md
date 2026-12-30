# Dhamma

A Burmese Dhamma audio player for Android.

Open this repository in Android Studio, allow Gradle sync, then run the app.

The app reads app/src/main/assets/sayadaws_catalog.json. It scrapes the directory page with Jsoup on Dispatchers.IO, stores discovered Sayadaw titles and .htm URLs in SharedPreferences, and fetches .mp3 links only after a Sayadaw is selected. Cached Sayadaw listings remain available offline.

Build with Android Studio or Gradle 8.9 and JDK 17 using: gradle assembleDebug

Audio links and page contents are provided by dhammadownload.com. The app links to original hosted audio and does not rehost it.
