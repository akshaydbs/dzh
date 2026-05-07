# Preserve AIDL interfaces for Cross-App Communication
-keep interface com.example.dzh.IChallengeService { *; }
-keep class com.example.dzh.IChallengeService$Stub { *; }
-keep class com.example.dzh.IChallengeService$Stub$Proxy { *; }

# Preserve Service and Activity
-keep class com.example.dzh.ChallengeService { *; }
-keep class com.example.dzh.MainActivity { *; }

# Allow TMRW's MainActivity to be referenced if needed
-dontwarn com.example.tmrw.**
