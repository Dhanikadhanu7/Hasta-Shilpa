# Hasta-Shilpa

## Project overview

**Hasta-Shilpa** is an Android application for **bamboo and cane artisans** who build modern furniture and eco-friendly handcrafted products. It provides a design-focused experience: a visual catalog, marketplace-style listings, blueprint viewing, material tracking, and labor-aware cost estimation—offline-first around local catalog data.

## Features

- **Design catalog** — Browse bamboo/cane furniture, baskets, and eco handcrafted items from a local dataset.
- **Marketplace-style listings** — View items with pricing and artisan-oriented presentation.
- **Blueprint viewer** — Zoomable blueprint imagery and access to measurement-oriented assets.
- **Cost calculator** — Material cost, labor (hours × wage), and margin-based suggested pricing.
- **Favorites** — Save designs for quick access (with signed-in user support).
- **Navigation** — Single-activity flow with bottom navigation and deep links between home, marketplace, calculator, favorites, and settings.
- **Authentication** — Firebase Auth integration for sign-in and registration.

---

## Application Modules

- Splash Screen
- Login & Registration
- Home Dashboard
- Design Catalog
- Marketplace Listings
- Product Detail / Blueprint Viewer
- Cost Calculator
- Favorites Section
- Settings Screen

---
## Technologies used

| Area | Technology |
|------|-------------|
| Language | Kotlin |
| UI | Android Views, ViewBinding, Material Design 3 |
| Architecture | ViewModel, LiveData, Navigation Component |
| Local data | Room, JSON assets |
| Images | Glide |
| Networking (where applicable) | Retrofit, OkHttp |
| Async | Kotlin Coroutines |
| Backend services | Firebase (Auth, BOM) |
| Build | Gradle (Kotlin DSL), Android Gradle Plugin, KSP |

## Project objective

Deliver a **professional, evaluation-ready** tool that showcases a **Bamboo & Cane Artisan Design Marketplace**: consistent data from catalog to detail screens, clear pricing logic, and a calm, craft-oriented user experience—without relying on unrelated generic decor or placeholder content.

## Developer information

- **Project name:** Hasta-Shilpa  
- **Package namespace:** `com.example.hastashilpa`  
- **Platform:** Android (minSdk as defined in `app/build.gradle.kts`)  
- **IDE:** Android Studio  

For build instructions:

1. Open the project in Android Studio.  
2. Sync Gradle.  
3. Run the `app` configuration on a device or emulator.  

Ensure `local.properties` contains a valid `sdk.dir` (Android Studio generates this automatically; it is not committed to version control).

---
## Project Structure

HastaShilpa/
 ├── app/
 ├── docs/
 ├── screenshots/
 ├── gradle/
 ├── README.md
 ├── build.gradle.kts
 └── settings.gradle.kts

---

## Screenshots

### Splash Screen
![Splash Screen](screenshots/splash_screen.png)

### Login Screen
![Login Screen](screenshots/login_screen.png)

### Register Screen
![Register Screen](screenshots/register_screen.png)

### Home Screen
![Home Screen](screenshots/home_screen.png)

### Marketplace Screen
![Marketplace Screen](screenshots/marketplace_screen.png)

### Cost Calculator Screen
![Cost Calculator Screen](screenshots/cost_calculator_screen.png)

### Favorites Screen
![Favorites Screen](screenshots/favorites_screen.png)

### Settings Screen
![Settings Screen](screenshots/setting_screen.png)

## Documentation

Project documents are available in the `docs/` folder:

- Requirements Document
- Flowchart
- Architecture Diagram

Future Enhancements

Kannada language support
AI-based product recommendations
Online marketplace integration
Cloud synchronization
Product ordering and booking system
Enhanced artisan profile management
Product sharing and social integration