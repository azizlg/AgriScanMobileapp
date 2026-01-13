# 🌱 AgriScan Mobile App

> **AI-Powered Agricultural Intelligence at Your Fingertips**

AgriScan is a cutting-edge mobile application that revolutionizes farming through artificial intelligence, providing farmers with real-time plant disease detection, comprehensive crop knowledge, and intelligent weather-based spraying recommendations.

[![Android](https://img.shields.io/badge/Android-7.0%2B-green.svg)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-purple.svg)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Latest-blue.svg)](https://developer.android.com/jetpack/compose)
[![Supabase](https://img.shields.io/badge/Supabase-Powered-green.svg)](https://supabase.com/)

---

## ✨ Key Features

### 🔬 AI-Powered Plant Disease Detection
- **Real-time Image Analysis**: Capture or upload plant photos for instant diagnosis
- **High Accuracy Detection**: Powered by advanced machine learning models
- **Comprehensive Disease Library**: Identifies diseases across multiple crop types
- **Actionable Insights**: Get detailed treatment recommendations and prevention strategies
- **Historical Tracking**: View past scans and monitor disease patterns

### 📚 Intelligent Crop Library
- **30+ Crop Knowledge Base**: Detailed information on trees, field crops, and vegetables
- **Multilingual Support**: Full Arabic and English localization
- **Interactive AI Chatbot**: Ask questions and get expert agricultural advice
- **Complete Cultivation Guides**: 
  - Growth stages and timelines
  - Optimal planting and harvest seasons
  - Temperature and soil requirements
  - NPK nutrition recommendations
  - Water management strategies
  - Pest and disease prevention
- **Variety Information**: Explore different crop varieties and their characteristics

### 🌤️ Smart Weather & Spraying Assistant
- **Location-Based Weather**: Real-time weather data for your current location
- **Intelligent Spraying Recommendations**: AI-powered analysis determines optimal spraying conditions
- **Dynamic Condition Assessment**: 
  - Temperature monitoring
  - Wind speed analysis
  - Humidity tracking
  - Weather pattern evaluation
- **Actionable Advice**: Get specific timing recommendations for pesticide/fertilizer application

### 🧮 Fertilizer Calculator
- **Precise NPK Calculations**: Calculate exact nutrient requirements
- **Crop-Specific Recommendations**: Tailored fertilizer advice for each crop type
- **AI-Powered Insights**: Get expert tips from Groq's LLM integration
- **Soil Condition Analysis**: Factor in soil type and current crop conditions
- **Cost-Effective Planning**: Optimize fertilizer usage and reduce waste

### 🎨 Modern User Experience
- **Beautiful Material Design 3**: Clean, intuitive interface with glassmorphism effects
- **Dark Mode Support**: Easy on the eyes in any lighting condition
- **Smooth Animations**: Polished micro-interactions and transitions
- **Responsive Design**: Optimized for all Android screen sizes
- **Offline Capability**: Access crop library and past scans without internet

### 🔐 Secure Authentication
- **Supabase Integration**: Enterprise-grade authentication
- **Seamless Login**: Quick and secure email/password authentication
- **Profile Management**: Track your scans and manage your account
- **Points System**: Earn points for scans and unlock premium features

---

## 🛠️ Technology Stack

### Core Technologies
| Technology | Purpose |
|------------|---------|
| **Kotlin** | Primary programming language |
| **Jetpack Compose** | Modern declarative UI framework |
| **Material Design 3** | Beautiful, consistent UI components |
| **MVVM Architecture** | Clean separation of concerns |
| **Coroutines & Flow** | Asynchronous programming and reactive streams |

### Backend & AI
| Service | Purpose |
|---------|---------|
| **Supabase** | Authentication, database, and storage |
| **Groq LLM** | AI-powered agricultural advice and chat |
| **OpenWeather API** | Real-time weather data |
| **TensorFlow Lite** | On-device plant disease detection |

### Libraries & Dependencies
- **Ktor Client**: Network requests and API communication
- **Coil**: Efficient image loading and caching
- **Accompanist**: Compose utilities and permissions handling
- **Kotlinx Serialization**: JSON parsing and serialization

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17 or higher
- Android SDK 24+ (Android 7.0+)
- Gradle 8.2+

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/azizlg/AgriScanMobileapp.git
   cd AgriScanMobileapp
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned directory

3. **Configure API Keys**
   
   Update the Groq API key in the following files:
   - `app/src/main/java/com/agriscan/app/data/groq/GroqRepository.kt`
   - `app/src/main/java/com/agriscan/app/ui/library/CropDetailScreen.kt`
   - `app/src/main/java/com/agriscan/app/ui/library/CropLibraryScreen.kt`
   
   Replace `"YOUR_GROQ_API_KEY_HERE"` with your actual API key from [Groq Console](https://console.groq.com)

4. **Sync and Build**
   ```bash
   ./gradlew build
   ```

5. **Run the app**
   - Connect an Android device or start an emulator
   - Click the "Run" button in Android Studio

---

## 📱 Key Screens

### Authentication
- **Login Screen**: Secure authentication with email/password
- **Registration Redirect**: Seamless web sign-up integration

### Dashboard
- **Weather Widget**: Real-time location-based weather and spraying conditions
- **Quick Actions**: Access all features with beautiful cards
- **Scan History**: View and manage previous plant scans

### Leaf Scan
- **Camera Integration**: Capture plant images directly
- **Gallery Selection**: Upload existing photos
- **AI Analysis**: Real-time disease detection results
- **Treatment Guide**: Detailed recommendations and prevention tips

### Crop Library
- **Browse & Search**: Explore 30+ crops with intuitive filters
- **Category Filters**: Trees, field crops, vegetables
- **Detailed Information**: Comprehensive cultivation guides
- **AI Chatbot**: Interactive assistant for agricultural questions

### Tools
- **Fertilizer Calculator**: Precise NPK calculations
- **Weather Assistant**: Optimal spraying time recommendations
- **Profile Management**: Account settings and scan history

---

## 🗂️ Project Structure

```
app/src/main/java/com/agriscan/app/
├── data/
│   ├── auth/              # Authentication logic
│   ├── crops/             # Crop knowledge repository
│   ├── groq/              # AI integration (Groq LLM)
│   ├── models/            # Data models
│   └── weather/           # Weather API integration
├── ui/
│   ├── dashboard/         # Main dashboard screen
│   ├── fertilitycalc/     # Fertilizer calculator
│   ├── history/           # Scan history
│   ├── library/           # Crop library & details
│   ├── login/             # Authentication screens
│   ├── profile/           # User profile
│   ├── scan/              # Leaf scanning & results
│   └── theme/             # Material Design theming
└── utils/                 # Helper utilities
```

---

## 🔧 Build Commands

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

### Run Tests
```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest
```

### Clean Build
```bash
./gradlew clean build
```

---

## 🎨 Design System

### Color Palette
- **Primary**: `#22C55E` (AgriScan Green)
- **Secondary**: `#10B981` (Emerald)
- **Accent**: `#F59E0B` (Amber)
- **Error**: `#EF4444` (Red)
- **Background**: `#F8FAFC` (Light Gray)

### Typography
- **Font Family**: Roboto (Material Design default)
- **Headings**: Bold, varying sizes
- **Body**: Regular weight, 16sp

### Components
- Glassmorphism cards with subtle transparency
- Smooth animations and transitions
- Material Design 3 buttons and inputs
- Custom gradient backgrounds

---

## 🌍 Localization

AgriScan supports multiple languages:
- 🇬🇧 **English**: Full UI and content
- 🇸🇦 **Arabic**: Complete RTL support with localized content

All crop names, disease information, and UI elements are available in both languages.

---

## 🔒 Security Best Practices

- API keys should be stored in `local.properties` or use BuildConfig secrets
- Supabase Row Level Security (RLS) enabled
- User authentication required for all API calls
- Image uploads sanitized and validated
- Sensitive data encrypted in transit (HTTPS)

---

## 🤝 Contributing

We welcome contributions! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📄 License

Copyright © 2025 AgriScan. All rights reserved.

---

## 🙏 Acknowledgments

- **Groq AI**: For powering our intelligent agricultural assistant
- **Supabase**: For robust backend infrastructure
- **Material Design**: For beautiful UI components
- **OpenWeather**: For accurate weather data

---

## 📞 Support

For questions, issues, or feature requests:
- 📧 Email: support@agriscan.com
- 🌐 Website: [https://xagriscan.netlify.app](https://xagriscan.netlify.app)
- 🐛 Issues: [GitHub Issues](https://github.com/azizlg/AgriScanMobileapp/issues)

---

<div align="center">
  <p>Made with ❤️ for farmers worldwide</p>
  <p><strong>Empowering Agriculture Through AI</strong></p>
</div>
