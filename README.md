📖 System Overview

The FLOSS Weather App provides high-fidelity, real-time meteorological data for global geopolitical entities. Engineered with a strict adherence to Android's Separation of Concerns (SoC) guidelines, the system guarantees an uninterrupted user experience and data consistency, even during volatile OS-level lifecycle events such as configuration changes (screen rotations).

This repository serves as a masterclass implementation focusing on clean architecture, definitive finite state management, and memory leak prevention.

✨ Core Engineering Features

Real-Time Forecasting Telemetry: Accurate acquisition of temperature, wind speed, and dynamic parsing of WMO (World Meteorological Organization) weather condition codes.

Robust State Management: Driven by a generic finite state machine (Resource<T>), the UI deterministically handles LOADING, SUCCESS, and ERROR states, eliminating null-pointer exceptions and UI freezes.

Lifecycle Survivability: Deep integration of Android Architecture Components (ViewModel and LiveData) to cache state in memory, preventing redundant and expensive network I/O during Activity recreation.

Sequential Asynchronous Networking: Elegantly chains Open-Meteo's Geocoding API with its Forecast API. This design pattern resolves the API's geospatial coordinate limitations, allowing seamless, human-readable text input without blocking the UI thread.

🏗️ Architectural Topology (MVVM)

The application utilizes a pristine Model-View-ViewModel (MVVM) pattern to strictly decouple visual rendering from data acquisition and business logic.

Presentation Layer (MainActivity): Acts as a purely passive, reactive view. It strictly observes the ViewModel via immutable LiveData streams and mutates the DOM based on state emissions.

Logic Layer (WeatherViewModel): The state holder. It survives Activity destruction, delegates requests to the Repository, and exposes the execution state to the View.

Data Layer (WeatherRepository): The Single Source of Truth (SSOT). It abstracts remote REST API consumption, managing asynchronous Retrofit call queues and explicit thread orchestration.

app/src/main/java/com/example/wetter_app/
├── api/             # Retrofit Interfaces declaring @GET endpoints
├── model/           # DTOs (Data Transfer Objects) optimized for Gson reflection
├── repository/      # Network orchestration & Geocoding sequential logic
├── ui/              # UI Controller (MainActivity)
├── util/            # Generic Resource<T> wrapper for deterministic UI states
└── viewmodel/       # WeatherViewModel & ViewModelProvider.Factory for Dependency Injection


🛠️ Technology Stack & Compliance

Language Specification: Java (JDK-17)

Minimum SDK: API 24 (Android 7.0 - Nougat)

Target / Compile SDK: API 34 (Android 14)

REST Client: Retrofit 2.9.0 & Gson Converter

Reactive Framework: AndroidX Lifecycle 2.6.2 (viewmodel, livedata)

Build System: Gradle (Kotlin DSL)

🚀 Deployment Protocol

Clone this repository to your local development environment:

git clone [https://github.com/yanndzuga/wetter_app.git](https://github.com/yanndzuga/wetter_app.git)


Open the cloned directory using Android Studio (Flamingo or newer recommended).

Allow the Gradle build system to resolve and download project dependencies.

Verify that the host machine or targeted emulator possesses an active internet connection.

Execute the build configuration (Shift + F10) to compile and deploy the APK to your hardware or virtual device.

🔌 API Documentation

This application relies on the free, non-authenticated Open-Meteo API.
To bypass the upstream limitation requiring precise geospatial coordinates, the WeatherRepository autonomously executes a background 2-step resolution process:

Geocoding Endpoint: https://geocoding-api.open-meteo.com/v1/search (Translates user string inputs into Latitude/Longitude matrices).

Forecast Endpoint: https://api.open-meteo.com/v1/forecast (Acquires the meteorological telemetry utilizing the resolved coordinates).

⚖️ License & Open Source

This software is released into the public domain under the MIT License.
Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files, to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software.
