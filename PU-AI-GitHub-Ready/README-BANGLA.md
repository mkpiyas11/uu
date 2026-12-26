# PU AI — GitHub APK Build Project

## GitHub দিয়ে APK বানানোর নিয়ম
1. ZIP-টি Extract করতে হবে; GitHub repository-তে Android source files এবং `.github/workflows/android-apk.yml` থাকতে হবে।
2. GitHub-এ নতুন Public বা Private repository তৈরি করুন।
3. Extract করা project-এর সব ফাইল repository-র root-এ upload করে Commit করুন।
4. Actions tab → **Build PU AI APK** → Run workflow (অথবা push হলেই build শুরু হবে)।
5. Build শেষ হলে workflow run-এর Artifacts থেকে `PU-AI-debug-apk` ডাউনলোড করুন।

**গুরুত্বপূর্ণ:** GitHub-এর সাধারণ repository upload-এ ZIP ফাইলকে সরাসরি Android source হিসেবে build করা যায় না। ZIP আগে extract করে source files repository-তে রাখতে হবে। ZIP-এ workflow আছে, কিন্তু GitHub Actions চালাতে সেটি repository-র `.github/workflows/` path-এ থাকা আবশ্যক।

## এই starter-এ যা আছে
- PU AI Home screen: LIVE, CODING, Model Manager, API Configuration
- LIVE screen-এ Bangla Speech Recognition launch করার বাটন
- Coding screen এবং NO MODEL AVAILABLE state
- GGUF file picker
- API Configuration UI (backend URL, masked API key field, Voice ID)
- GitHub Actions APK build workflow

## যেগুলো এখনো সম্পূর্ণ ইন্টিগ্রেটেড নয়
- LIVE-এ AI-র সঙ্গে পূর্ণ দ্বিমুখী realtime voice conversation নেই; speech recognition শুধু ফোনের speech service খুলে।
- ElevenLabs API-তে কোনো request পাঠানো হয় না; API screen UI placeholder মাত্র।
- API key সংরক্ষণ বা ব্যবহার করা হয় না। Key APK-তে hardcode করবেন না; backend server-side secret হিসেবে রাখতে হবে।
- GGUF model import selection আছে, কিন্তু llama.cpp Android NDK/JNI inference runtime নেই; তাই offline model উত্তর তৈরি করবে না।
- Model download manager, actual model download source, chat history persistence, and voice cloning/reference upload integration নেই।

এই প্রজেক্টটি buildable starter, সম্পূর্ণ কার্যকর AI অ্যাপ নয়। GitHub build environment, dependency availability, and Android SDK changes অনুযায়ী build failure হতে পারে; workflow success না দেখা পর্যন্ত APK build সফল হয়েছে বলা যাবে না।
