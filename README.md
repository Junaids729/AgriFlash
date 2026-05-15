Raitha-Varta (AgriFLASH) 🌾
Raitha-Varta is an AI-powered "Flash-Card Advisor" designed to bridge the information gap between agricultural scientists and small-scale farmers. By leveraging Generative AI, the application transforms dense, complex "Crop Advisories" (long PDFs) into short, actionable 1-minute tips tailored for localized soil and weather conditions.

🚀 Features
AI-Summarized Flash-Cards: Distills multi-page research into concise, 2-sentence actionable instructions.

Localized Content: Full support for the Kannada language to ensure better accessibility for local communities.

Offline First: Powered by Room DB, ensuring farmers can access tips even in remote fields without internet connectivity.

High-Contrast UI: Built with Jetpack Compose, optimized for visibility under direct sunlight.

Expert Assistance: A simulated "Expert Ask" feature for future integration of image-based disease diagnosis.


🛠️ Tech Stack
Language: Kotlin

UI Framework: Jetpack Compose

Architecture: MVVM (Model-View-ViewModel)

Database: Room Persistence Library

Image Loading: Glide

Backend: FastAPI

Intelligence: Generative AI (LLM integration)


📱 Screenshots & User Flow
Home Screen: Displays the "Daily Tip" card instantly upon startup.

AI Assistant: Interface where users can paste expert advisory text for automated summarization.

My Farm: Personalized dashboard for managing specific crop categories like Paddy, Areca nut, and Coconut.


🔧 Installation & Setup
Clone the Repository:

Bash
git clone https://github.com/your-username/Raitha-Varta.git
Open in Android Studio: Ensure you are using the latest version (Ladybug or newer).

Sync Gradle: Wait for all dependencies (Compose, Room, Glide) to download.

Backend Setup: Ensure your FastAPI backend is running and the base URL is updated in the Constants.kt file.

Run: Deploy to an emulator or physical Android device.

