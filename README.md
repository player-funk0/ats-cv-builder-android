# ATS CV Builder

Create professional, Applicant Tracking System (ATS) optimized resumes securely and offline. ATS CV Builder provides smart keyword matchers, actionable checklists, industry-specific templates, and instant PDF exporting—all entirely on your device without requiring an internet connection.

## Features

*   **ATS Optimization Engine**: Analyzes your resume against target job descriptions to ensure maximum compatibility with automated recruiter screening systems.
*   **Smart Checklists**: Evaluates essential resume metrics including contact information presence, standard ATS section headings, action verb density, word count, and skills density.
*   **Industry-Specific Templates**: Choose from carefully crafted templates tailored for different sectors (Technology, Business, Creative, Healthcare, Academic).
*   **Instant PDF Export**: Generate pixel-perfect, beautifully formatted A4 PDF documents directly on your device.
*   **100% Offline & Private**: All data processing, ATS analysis, and PDF generation happen locally on your device. No data is sent to external servers.

## Technologies & Implementation Details

This application is built entirely using modern Android development practices, ensuring high performance, maintainability, and user privacy. Below is a detailed breakdown of the technologies used and how they are implemented:

### 1. Kotlin & Coroutines
*   **Key Features**: Statically typed, null-safe language with native support for asynchronous programming via Coroutines and Flow.
*   **Implementation**: Kotlin serves as the primary language for the entire codebase. Coroutines (`viewModelScope.launch`) are used to execute non-blocking database queries and background calculations, ensuring the main UI thread remains responsive. `StateFlow` is utilized to expose reactive data streams from the ViewModel to the Compose UI.

### 2. Jetpack Compose (Material Design 3)
*   **Key Features**: Modern, declarative UI toolkit for Android that simplifies UI development, deeply integrated with the Material 3 design system.
*   **Implementation**: The app employs a single-activity architecture where the entire UI is constructed using composable functions. State hoisting is used extensively to pass data down to stateless composables (like `ResumeBuilderApp`). Compose's dynamic layout system creates responsive forms, interactive ATS score rings, and real-time previews.

### 3. Room Database
*   **Key Features**: An abstraction layer over SQLite that provides compile-time verification of SQL queries and seamless integration with Kotlin Coroutines.
*   **Implementation**: Room is used for all local data persistence, allowing the app to function 100% offline. `ResumeEntity` data classes define the schema, while Data Access Objects (DAOs) provide asynchronous CRUD operations. Complex nested data (like lists of work experience or education) are serialized into JSON arrays and stored efficiently within the database rows.

### 4. MVVM Architecture (Model-View-ViewModel)
*   **Key Features**: Architectural pattern that separates business logic and state management (ViewModel) from UI rendering (View) and data access (Model).
*   **Implementation**: `ResumeViewModel` acts as the central state holder. It manages `StateFlows` for the currently active resume and the pasted job description. The ViewModel automatically recalculates ATS scores (using a `combine` flow operator) whenever the resume or job description changes, ensuring the UI always reflects the latest state without tight coupling.

### 5. Android WebView & PrintManager (PDF Generation)
*   **Key Features**: Native Android APIs for rendering HTML content and generating standard PDF documents directly on the device.
*   **Implementation**: Instead of relying on external cloud APIs to generate PDFs, the `PdfExporter` class dynamically constructs a raw HTML document using the user's `ResumeEntity` data. This HTML string is loaded into an invisible `WebView`. To guarantee privacy, `javaScriptEnabled` is set to false and network loads are blocked. Once rendering is complete, Android's `PrintDocumentAdapter` translates the visual output into a strictly formatted, exportable PDF file.

### 6. Custom ATS Analysis Engine (Regex & NLP)
*   **Key Features**: High-performance, offline text analysis utilizing Regular Expressions, exact keyword matching, and string manipulation.
*   **Implementation**: The `AtsOptimizer` acts as a localized parsing engine. It normalizes resume text and uses regex patterns to verify contact information (emails, phone numbers). It checks against dictionaries of hundreds of strong action verbs and industry-standard skills to calculate a dynamic ATS compatibility score. It also extracts required keywords from a provided job description and cross-references them against the resume to identify missing terms.

## Getting Started

1.  Clone the repository.
2.  Open the project in Android Studio.
3.  Sync Gradle dependencies.
4.  Run the app on an Android emulator or physical device (Minimum SDK: 24).

## Usage

1.  **Create**: Start a new resume by providing a title and selecting your target industry.
2.  **Build**: Fill in your personal information, professional summary, work experience, education, projects, skills, certifications, and languages.
3.  **Optimize**: Navigate to the optimization tab and paste a target job description. The app will instantly analyze your resume, providing an ATS compatibility score and actionable feedback.
4.  **Export**: Once optimized, tap the export button to instantly generate a professional PDF saved directly to your device's Downloads folder.
