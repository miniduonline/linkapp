LinkBridge - Phone එකෙන් Laptop එකට link යවන app idea

මේ package එකේ තියෙන්නේ:
1. Android Studio project එක (LinkBridge)
2. Laptop එකට links receive කරන්න Python script එක (desktop/receiver.py)

Use flow:
- Laptop එකේ Python තියෙනවා නම්: python3 desktop/receiver.py
- ඒක run වෙද්දි IP address එක show වෙයි
- Phone app එක open කරලා ඒ IP address එක save කරන්න
- Browser / YouTube / any app එකෙන් Share -> LinkBridge තෝරන්න
- Link එක laptop browser එකේ දිස්වෙයි

Note:
- මෙය Bluetooth වෙනුවට same Wi-Fi HTTP method එක භාවිතා කරයි
- මේ environment එකේ Android SDK/Gradle build tools නැති නිසා මම installable APK build කරලා verify කරන්න බැරි වුණා
- Android Studio එකෙන් project එක open කර Build APK කරගන්න පුළුවන්
