# AI-Chat-E2EE

An Android-based messaging application built with **Java, Kotlin, XML,
and Supabase**. The project explores private one-to-one communication,
message encryption and key management, user profiles, and AI-assisted
summaries of unread messages.

> **Project status:** Active academic/development project. Review and
> test the implementation before using it with real or sensitive
> conversations. The project name describes its security goal; it should
> not be treated as an independent security audit or proof that every
> part of the application is end-to-end encrypted.

## Features

-   **Authentication:** User sign-in through Supabase Auth.
-   **One-to-one messaging:** Conversation and message handling.
-   **User profiles:** Profile-related screens and repository
    components.
-   **Recent conversations:** Recent-chat data and UI components.
-   **Encryption and key-management components:** Message-encryption,
    identity-key, secure-key, key-exchange, key-fingerprint, and
    conversation-key components are included in the Android source.
-   **AI unread-message summaries:** An Android repository invokes a
    Supabase Edge Function named `summarize-unread`.
-   **Android UI:** Java/Kotlin application code with XML layouts.

Feature availability and completeness can depend on the current Supabase
schema, policies, Android build configuration, and deployment state.

## Technology stack

  Area                              Technology
  --------------------------------- -------------------------
  Android application               Java, Kotlin
  User interface                    Android XML layouts
  Build system                      Gradle (Kotlin DSL)
  Backend and authentication        Supabase
  Server-side AI summary endpoint   Supabase Edge Functions
  AI summarization provider         Google Gemini API

## Project structure

``` text
AI-Chat-E2EE/
├── app/
│   ├── src/main/
│   │   ├── java/com/ai/chat/e2ee/
│   │   │   ├── Activities and adapters
│   │   │   ├── Conversation and message models
│   │   │   ├── Repositories
│   │   │   ├── Encryption and key-management components
│   │   │   └── AiSummaryRepository.kt
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   └── drawable/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── supabase/
│   └── functions/
│       └── summarize-unread/
│           ├── index.ts
│           ├── deno.json
│           └── .npmrc
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── package.json
└── README.md
```

## Requirements

-   Android Studio
-   A compatible JDK and Android SDK for the Gradle/Android Gradle
    Plugin versions configured in this repository
-   A Supabase project
-   Supabase CLI and Deno for local Edge Function development/deployment
-   A Google Gemini API key for the AI summarization function

## Getting started

### 1. Clone the repository

``` bash
git clone https://github.com/Sachinnp25/AI-Chat-E2EE.git
cd AI-Chat-E2EE
```

### 2. Open the Android project

1.  Open the project folder in Android Studio.
2.  Allow Gradle to sync.
3.  Install the Android SDK components requested by Android Studio.
4.  Configure the app's Supabase project settings using the project's
    expected configuration mechanism.
5.  Run the app on an emulator or Android device.

**Configuration note:** Do not commit `local.properties`, signing files,
private API keys, or other secrets. Use only the Supabase client key
intended for use in a mobile client; never place a Supabase service-role
key in the Android app.

### 3. Configure the Supabase Edge Function

The AI summary endpoint is located at:

``` text
supabase/functions/summarize-unread/index.ts
```

The function expects a POST request containing an `unreadMessages` array
and returns a summary. Configure the Gemini API key as a Supabase
Function secret rather than hard-coding it in source code:

``` bash
supabase secrets set GEMINI_API_KEY=your_gemini_api_key
```

Link the local project to your Supabase project (use your own project
reference):

``` bash
supabase link --project-ref YOUR_SUPABASE_PROJECT_REF
```

Deploy the function:

``` bash
supabase functions deploy summarize-unread
```

For local development, consult the Supabase Edge Functions documentation
and the configuration in `supabase/`.

## AI summarization and privacy

The unread-message summarizer sends message text to the Supabase Edge
Function, which uses the Gemini API to generate a summary. The app's
consent flow should be used before submitting decrypted message text for
summarization.

**Important privacy boundary:** Message text processed by an external AI
provider is outside the end-to-end encrypted communication boundary. Do
not send sensitive conversations unless the user understands and
consents to this processing. Keep the Gemini API key on the server as a
Supabase Function secret.

## Security notes

-   Never commit API keys, Supabase service-role keys, passwords,
    signing keys, or local configuration files.
-   Keep server-only credentials in Supabase secrets.
-   Review Supabase Row Level Security (RLS) policies and database
    permissions before deployment.
-   Test authentication, authorization, key exchange, encryption, and
    message handling independently.
-   Do not assume that including encryption-related classes alone
    guarantees end-to-end encryption. A security review and
    multi-device/key-verification testing are needed before making
    production security claims.

## Development

Build and run the Android app from Android Studio, or use the Gradle
wrapper from the project root:

``` powershell
.\gradlew.bat assembleDebug
```

To inspect the repository state:

``` bash
git status
```

## Contributing

1.  Create a branch for your change.
2.  Make and test the change.
3.  Check that no secrets or generated build files are staged.
4.  Commit with a clear message and open a pull request.

## License

No license is specified in this repository yet. Unless a license is
added, the source is not automatically granted an open-source reuse
license.
