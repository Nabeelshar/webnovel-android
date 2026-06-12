<div align="center">

# 📖 Webnovel

### A high-fidelity Android clone of the Webnovel mobile reading experience

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-6750A4?style=for-the-badge&logo=materialdesign&logoColor=white)](https://m3.material.io/)
[![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](LICENSE)

**Discover stories · Read immersively · Unlock premium chapters · Engage with the community**

[Features](#-features) · [Screenshots](#-screenshots) · [Tech Stack](#-tech-stack) · [Getting Started](#-getting-started)

</div>

---

## ✨ About

**Webnovel** is a polished, production-quality Android UI clone inspired by the [Webnovel](https://www.webnovel.com/) mobile app. Built entirely with **Jetpack Compose** and **Material 3**, it recreates the full reader journey — from discovery and library management to an immersive chapter reader with paragraph-level comments and a premium coin paywall.

This project demonstrates modern Android UI patterns: edge-to-edge layouts, animated navigation, gamified check-ins, author dashboards, and a feature-rich reading engine with customizable themes and fonts.

> ⚠️ **Disclaimer:** This is an educational UI clone for demonstration purposes. It is not affiliated with or endorsed by Webnovel / Cloudary.

---

## 🚀 Features

| Module | Highlights |
|--------|------------|
| **📚 Library** | Personal bookshelf with sync banner, update badges, and unread counters |
| **🧭 Discovery** | Featured spotlight carousel, Male/Female genre filters, trending ranking charts |
| **📕 Book Profile** | Ratings, page views, synopsis, reviews, and chapter index with lock states |
| **📖 Immersive Reader** | Day / Sepia / Mint / Night themes, font family & size controls, tap-to-reveal HUD |
| **💬 Paragraph Comments** | Per-paragraph comment drawer with hot comments and like counts |
| **🔒 Premium Paywall** | Coin & voucher wallet, chapter unlock flow, auto-unlock toggle |
| **✍️ Author Portal** | Draft management, analytics dashboard (views, collections, income) |
| **👤 User Profile** | VIP tier, celestial check-in quest, weekly missions, wallet recharge |

---

## 📸 Screenshots

<table>
  <tr>
    <td align="center"><b>My Library</b><br/><img src="docs/screenshots/01-library.png" width="220"/></td>
    <td align="center"><b>Featured Discovery</b><br/><img src="docs/screenshots/02-featured-discovery.png" width="220"/></td>
    <td align="center"><b>Book Profile</b><br/><img src="docs/screenshots/03-book-profile.png" width="220"/></td>
  </tr>
  <tr>
    <td align="center"><b>Chapter Index</b><br/><img src="docs/screenshots/04-chapter-index.png" width="220"/></td>
    <td align="center"><b>Immersive Reader</b><br/><img src="docs/screenshots/05-immersive-reader.png" width="220"/></td>
    <td align="center"><b>Premium Paywall</b><br/><img src="docs/screenshots/06-premium-paywall.png" width="220"/></td>
  </tr>
  <tr>
    <td align="center"><b>Author Portal</b><br/><img src="docs/screenshots/07-author-portal.png" width="220"/></td>
    <td align="center" colspan="2"><b>User Profile</b><br/><img src="docs/screenshots/08-user-profile.png" width="220"/></td>
  </tr>
</table>

---

## 🛠 Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose + Material 3
- **Architecture:** Single-activity, composable navigation with sealed-class screen routing
- **Networking:** Retrofit + OkHttp + Moshi (ready for API integration)
- **Persistence:** Room (configured)
- **Testing:** Roborazzi screenshot tests, Robolectric, JUnit
- **Build:** Gradle Kotlin DSL, Secrets Gradle Plugin

---

## 🏁 Getting Started

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (latest stable)
- Android SDK 24+ (target SDK 36)
- JDK 11+

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/Nabeelshar/webnovel-android.git
   cd webnovel-android
   ```

2. **Open in Android Studio**
   - Select **File → Open** and choose the project directory
   - Allow Gradle sync to complete

3. **Configure environment** *(optional — for Gemini API integration)*
   ```bash
   cp .env.example .env
   # Edit .env and set your GEMINI_API_KEY
   ```

4. **Run on device or emulator**
   - Select a device and press **Run** ▶️
   - For local debug builds, the project uses a bundled debug keystore

---

## 📁 Project Structure

```
app/src/main/java/com/example/
├── MainActivity.kt              # Entry point
├── model/
│   └── WebnovelModels.kt        # Books, chapters, comments, mock data
└── ui/
    ├── components/
    │   └── ReaderComponents.kt  # Immersive reader engine & paywall
    ├── screens/
    │   ├── MainAppContainer.kt  # Screen navigation
    │   ├── MainBottomTabShell.kt# Tab shell (Library, Featured, Create, Profile)
    │   └── BookProfileScreen.kt # Book detail & chapter list
    └── theme/                   # Colors, typography, theme
```

---

## 🏷 Keywords

`android` · `kotlin` · `jetpack-compose` · `material3` · `webnovel` · `ebook-reader` · `mobile-app` · `reading-app` · `light-novel` · `fiction-reader` · `ui-clone` · `material-design` · `compose-ui` · `android-development` · `novel-reader`

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

<div align="center">

**Built with ❤️ using Jetpack Compose**

⭐ Star this repo if you find it useful!

</div>
