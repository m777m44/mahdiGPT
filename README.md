# mahdi gpt v3.0 🚀

**مساعد ذكي متخصص في بناء المشاريع الضخمة وتطبيقات APK من الصفر إلى الاحتراف**

## ✨ المميزات

### 🤖 AI Assistant
- **Multi-model support**: GPT-4, Claude, Gemini, DeepSeek
- **Chat interface** مع quick actions
- **Voice input** (العربية ar-SA)
- **Code generation** لجميع اللغات

### 🏗️ Project Builder
- **Templates**: 10+ قوالب جاهزة
- **Features**: 18+ ميزة قابلة للتحديد
- **Clean Architecture** + MVVM
- **Kotlin 2.0** + Coroutines + Flow
- **Jetpack Compose** + Material 3
- **Hilt DI** + Room + Retrofit

### 🔨 Build System
- **Gradle 8.9** + AGP 8.5.2
- **Debug/Release** builds
- **APK + AAB** output
- **ProGuard/R8** optimization
- **Signing & Alignment**
- **GitHub Actions CI/CD**

### 🛠️ Developer Tools
- **Code Editor** مع syntax highlighting
- **Terminal** مدمج (Gradle, Git, adb)
- **Snippets Library** (100+ قالب)
- **Project Templates**
- **Quick Actions**

### 🎨 UI/UX
- **Material 3** + Material You
- **Dark/Light Mode** تلقائي
- **Animations** سلسة
- **RTL Support** كامل
- **Accessibility** (a11y)

## 📱 لقطات الشاشة

| محادثة | مشروع | بناء | محرر |
|--------|--------|------|------|
| 💬 | 🚀 | 🔨 | 📝 |

## 🚀 البدء السريع

### المتطلبات
- Android Studio Koala (2024.1+) أو أحدث
- JDK 17
- Android SDK 34
- Kotlin 2.0

### البناء محلياً
```bash
# Clone
git clone https://github.com/m777m44/mahdiGPT.git
cd mahdiGPT

# Build Debug
./gradlew assembleDebug

# Build Release
./gradlew assembleRelease

# Build AAB
./gradlew bundleRelease
```

### GitHub Actions
```yaml
# Trigger build manually
gh workflow run android-build.yml -f build_type=release

# Or push a tag
git tag v3.0.0
git push origin v3.0.0
```

## 📂 هيكل المشروع

```
mahdiGPT/
├── app/
│   ├── src/main/
│   │   ├── java/com/mahdi/gpt/
│   │   │   ├── App.kt                    # Hilt Application
│   │   │   ├── ui/
│   │   │   │   ├── MainActivity.kt       # Compose UI (7 tabs)
│   │   │   │   ├── viewmodel/
│   │   │   │   │   └── MainViewModel.kt  # State management
│   │   │   │   └── theme/
│   │   │   │       └── Theme.kt          # Material 3 themes
│   │   │   ├── service/
│   │   │   │   └── BuildService.kt       # Foreground build
│   │   │   └── receiver/
│   │   │       └── BootReceiver.kt       # Boot complete
│   │   ├── res/
│   │   │   ├── values/
│   │   │   │   ├── strings.xml
│   │   │   │   ├── colors.xml
│   │   │   │   ├── themes.xml
│   │   │   │   └── preloaded_fonts.xml
│   │   │   ├── xml/
│   │   │   │   ├── network_security_config.xml
│   │   │   │   ├── data_extraction_rules.xml
│   │   │   │   ├── backup_rules.xml
│   │   │   │   └── file_paths.xml
│   │   │   └── drawable/
│   │   │       └── splash_background.xml
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── .github/workflows/
│   └── android-build.yml
├── gradle/
│   └── libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## 🛠️ التقنيات المستخدمة

| الفئة | التقنيات |
|--------|----------|
| **Language** | Kotlin 2.0, Java 17 |
| **UI** | Jetpack Compose, Material 3, XML |
| **Architecture** | Clean Architecture, MVVM, Hilt DI |
| **Async** | Coroutines, Flow, StateFlow |
| **Database** | Room, DataStore |
| **Network** | Retrofit, OkHttp, Gson |
| **Images** | Coil |
| **Animations** | Lottie |
| **Logging** | Timber |
| **DI** | Hilt |
| **Background** | WorkManager |
| **Testing** | JUnit5, MockK, Espresso |
| **CI/CD** | GitHub Actions |
| **Build** | Gradle 8.9, AGP 8.5.2, R8 |

## 📦 المخرجات

| النوع | المسار | الوصف |
|------|--------|--------|
| **Debug APK** | `app/build/outputs/apk/debug/` | للتطوير والاختبار |
| **Release APK** | `app/build/outputs/apk/release/` | للإنتاج (موقع) |
| **Release AAB** | `app/build/outputs/bundle/release/` | لـ Play Store |

## 🔗 الروابط

- **Repository**: https://github.com/m777m44/mahdiGPT
- **Actions**: https://github.com/m777m44/mahdiGPT/actions
- **Releases**: https://github.com/m777m44/mahdiGPT/releases
- **Issues**: https://github.com/m777m44/mahdiGPT/issues

## 📄 الترخيص

MIT License - راجع [LICENSE](LICENSE) للتفاصيل.

---

**مطور بـ ❤️ بواسطة mahdi gpt**