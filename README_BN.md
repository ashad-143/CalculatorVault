# Calculator Vault — Android Studio starter (preview)

এই প্রজেক্টটি Android Studio-তে খোলার জন্য একটি প্রাথমিক Kotlin + Jetpack Compose starter। এটি এখনো production-ready নিরাপদ vault নয় এবং APK build করে পরীক্ষা করা হয়নি।

## বর্তমান preview-তে আছে
- Dark calculator interface
- প্রথমবার ৬–১২ সংখ্যার master PIN তৈরি
- ক্যালকুলেটরে PIN লিখে `=` চাপলে vault navigation খুলবে
- Apps / Media / Documents বিভাগগুলোর প্রাথমিক UI
- PIN preference `EncryptedSharedPreferences` দিয়ে এনক্রিপ্ট করে সংরক্ষণের চেষ্টা

## এখনো তৈরি/পরীক্ষা বাকি
- Media ও Documents-এর জন্য Android Photo Picker / Storage Access Framework import
- প্রতিটি ফাইল AES-GCM দিয়ে আলাদা encrypt/decrypt এবং secure deletion
- প্রতিটি বিভাগে স্বতন্ত্র PIN / Pattern / Password
- Android BiometricPrompt integration
- Apps list/launcher shortcut (অন্য অ্যাপকে এই অ্যাপের ভিতরে install বা sandbox করা যাবে না)
- lockout/rate limiting, recovery flow, backup/export policy, penetration/security testing
- Samsung A54 5G / One UI-তে বাস্তব ডিভাইস পরীক্ষা

## Build করার জন্য
1. কম্পিউটারে Android Studio (JDK 17 সহ) ইনস্টল করুন।
2. Android Studio → Open → এই `CalculatorVault` ফোল্ডারটি নির্বাচন করুন।
3. Gradle sync শেষ হতে দিন।
4. Build → Build Bundle(s) / APK(s) → Build APK(s)।
5. APK ফোনে কপি করে ইনস্টল করার আগে Android Studio-তে কোনো build error থাকলে তা ঠিক করতে হবে।

এই starter-এ এখনো প্রকৃত ফাইল vault/encryption নেই। সংবেদনশীল ছবি বা ডকুমেন্ট রাখার জন্য এই preview ব্যবহার করবেন না।
