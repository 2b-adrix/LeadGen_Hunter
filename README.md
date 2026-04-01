# <p align="center">🎯 LeadGen Hunter: Technical Documentation</p>
<p align="center"><b>Ultra-Elite Business Intelligence Ecosystem for Lead Acquisition</b></p>

---

## 📑 Table of Contents
1. [Executive Summary](#-executive-summary)
2. [Technical Architecture](#-technical-architecture)
3. [The Intelligence Core](#-the-intelligence-core)
   - [Dual-Engine Discovery](#dual-engine-discovery)
   - [The Hunter Scraper](#the-hunter-scraper)
   - [Priority Algorithm](#priority-algorithm)
4. [User Experience & Design](#-user-experience--design)
5. [Technical Stack](#-technical-stack)
6. [Installation & Deployment](#-installation--deployment)
7. [Operational Workflow](#-operational-workflow)
8. [Database Schema](#-database-schema)
9. [Project Structure](#-project-structure)
10. [Troubleshooting & Support](#-troubleshooting--support)

---

## 💎 Executive Summary
**LeadGen Hunter** is a high-performance Android ecosystem designed for agencies and independent consultants to identify, analyze, and acquire high-value B2B leads. By focusing on the education sector, the app uncovers "digital gaps"—institutions with poor web presence, outdated technologies, or weak reputation—and transforms them into actionable business opportunities.

---

## 🏗 Technical Architecture
The application follows **Clean Architecture** principles combined with **MVVM (Model-View-ViewModel)** patterns for the presentation layer, ensuring high testability and strict separation of concerns.

- **Presentation Layer**: 100% Jetpack Compose. State is managed via `StateFlow` in ViewModels, observing domain-level models.
- **Domain Layer**: Contains pure business logic, Use Cases, and Repository interfaces. This layer is platform-independent and defines the "Hunter" contracts.
- **Data Layer**: Implements repository interfaces, manages Retrofit network calls (Google/Overpass), and handles local persistence via Room.

---

## 🧠 The Intelligence Core

### Dual-Engine Discovery
Our hybrid search engine ensures 100% uptime through a sophisticated multi-tier strategy:
*   **Tier 1: Google Places Intelligence**: High-fidelity data including institutional ratings, photos, and verified addresses.
*   **Tier 2: Overpass Community Fallback**: A sophisticated fallback system that queries 4 global OpenStreetMap mirrors (`lz4`, `z`, `kumi`, and `primary`). This allows the app to function **completely free of cost** without a Google API key.

### The Hunter Scraper
Leveraging **Jsoup**, the app performs a deep-packet audit of discovered institution websites:
*   **CMS Detection**: Identifies if the target is using WordPress, Wix, Squarespace, or legacy HTML.
*   **Communication Mining**: Crawls DOM nodes to extract hidden email addresses and contact points.
*   **Social Footprint**: Maps LinkedIn, Instagram, and Facebook profiles to the lead profile.

### Priority Algorithm
Leads are automatically ranked using a proprietary scoring system:
- **`Score 80+` (Opportunity Red)**: No digital presence. Critical need for web development.
- **`Score 50-79` (Gold)**: Existing but outdated presence; low ratings; missing contact info.
- **`Score <50` (Muted)**: Established digital footprint; lower priority.

---

## 🎨 User Experience & Design
*   **Obsidian Theme**: A custom-designed dark theme (`#0D0D0F`) optimized for high-contrast "Gold" accents (`#D4AF37`).
*   **Tactile Intelligence**: Integrated Haptic Feedback provides a premium hardware feel during lead selection and data exports.
*   **Fluid Animations**: Uses `AnimateVisibility` and `animateFloatAsState` for buttery-smooth transitions between discovery and analysis modes.
*   **Premium Branding**: Custom-drawn Hexagon Shield vector assets for a professional corporate identity.

---

## 🛠 Technical Stack
*   **Language**: Kotlin 2.0+
*   **UI Framework**: Jetpack Compose (BOM)
*   **DI**: Hilt (Dagger)
*   **Networking**: Retrofit 2 + OkHttp 4 (with 60s optimized timeouts and mirror-switching logic)
*   **Database**: Room persistence with SQL optimization.
*   **Scraping**: Jsoup 1.15+
*   **Image Loading**: Coil with optimized caching.
*   **Export Engine**: Apache POI (optimized for Excel .xlsx generation).

---

## 🚀 Installation & Deployment

### Initial Setup
1. Clone the repository into Android Studio.
2. Synchronize Gradle (JDK 17+ required).

### API Configuration
*   **Google Pro Setup**: Obtain a Places API key from the Google Cloud Console and input it into the app's **Settings**.
*   **Community Setup**: No key required. The app will automatically switch to the **Overpass Free Engine**.

---

## 🔄 Operational Workflow
1.  **Deployment**: Launch a search by region or institution name in the Command Center.
2.  **Extraction**: The engine gathers raw data and initiates the Jsoup scraper for deep enrichment.
3.  **Analysis**: Review the **Pipeline Health Chart** for a visual distribution of lead status.
4.  **Selection**: Use multi-select mode to pick high-priority targets.
5.  **Export**: Export selected intel to **Excel (.xlsx)** or **CSV** for immediate outreach.

---

## 🗄 Database Schema
| Table | Description |
| :--- | :--- |
| `leads` | Primary storage for lead intel, scoring, and scraping results. |
| `preferences` | Secure storage for API keys and search history via Jetpack DataStore. |

---

## 📁 Project Structure

```text
com.leadgen.hunter
├── data
│   ├── local      # Room DB, Entity mappers, and DataStore
│   ├── remote     # Retrofit Services (Google & Overpass Mirrors)
│   └── repository # Implementation of the Search & Scrape logic
├── domain
│   ├── model      # Domain entities (Lead, LeadStatus)
│   ├── repository # Abstract repository contracts
│   └── usecase    # Business use cases (SearchLeads, GetLeads)
└── presentation
    ├── components # Premium UI components (Logo, StatusBadges)
    ├── dashboard  # Main Command Center UI
    ├── splash     # Golden Shield entry animation
    └── theme      # Obsidian & Gold Design System
```

---

## 🛡 Troubleshooting & Support
*   **Network Errors**: If the "Hunter" fails to connect, the system will cycle through 4 global mirrors. Ensure internet connectivity if a `SocketTimeout` occurs.
*   **Scraping Failures**: Some websites block automated scrapers. The app will gracefully degrade to basic OSM/Google data.

---

<p align="center"><b>LeadGen Hunter — Precision Intel. Elite Results.</b></p>
