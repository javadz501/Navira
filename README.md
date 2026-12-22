<div align="center">

<img src="app/src/main/res/drawable-nodpi/navira_logo.webp" width="144" alt="Navira app logo">

# Navira Maps

**A privacy-conscious, open-data navigation app for Android.**

Explore maps, discover places, plan journeys and navigate with live traffic or offline data — without requiring a Google account, Google Play Services or a Google Maps SDK.

[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)

[Features](#features) · [Privacy](#privacy-and-network-transparency) · [Screenshots](#screenshots) · [Install](#installation) · [Build](#building-from-source) · [Documentation](#documentation)

</div>

---

## Overview

Navira is an Android maps and navigation application that combines an OpenStreetMap-based map with rich place discovery, route planning, turn-by-turn guidance and optional online services.

The application is designed to work on both standard Android devices and de-Googled systems. Its map renderer and core location functionality do not depend on Google Play Services. You can use open map data and downloaded regions without contacting Google; selected online features can use Google's public web endpoints when enabled.

Navira does not require an account or an application API key. Saved places, lists, search history and preferences are stored locally on the device. The app does not operate a Navira account backend or add its own analytics and telemetry.

## Features

### Maps and exploration

- OpenStreetMap-based vector maps rendered with MapLibre.
- Multiple map appearances, including Navira, Bright, Positron, Fiord, Black and satellite imagery.
- Buildings, house numbers, road shields, exit numbers, place names and points of interest.
- Optional 3D buildings, map tilt, rotation, compass, scale bar and location indicator.
- Configurable map layers for traffic, transit lines, terrain, buildings and place markers.
- Place markers from Navira's open datasets, Google, or both.
- Driving mode for a simplified map interface while on the road.
- Map links and geographic intents from other Android apps can open directly in Navira.

### Place discovery and search

- Search for places, businesses, categories, streets and addresses.
- Search suggestions, recent searches, saved places and category shortcuts.
- Search results displayed as map markers and detail cards.
- Filters for opening status, rating, price and wheelchair accessibility.
- Place pages with addresses, phone numbers, websites, opening hours, ratings, reviews, photos and other available details.
- Popular times, menus, owner updates and related places where the source provides them.
- Actions for directions, calling, opening a website, saving, sharing, ordering or reserving where available.
- Street View available inside the app.
- Gas-station search with available fuel-price information.

### Route planning and navigation

- Routes for driving, walking, cycling and public transit.
- Alternative routes with estimated time, distance and traffic information.
- Route options for tolls, highways, ferries and selected road hazards.
- Multi-stop journeys, reorderable stops, departure times and arrival-time planning.
- Turn-by-turn guidance with road names, lane guidance, road shields and exit numbers.
- Spoken directions, speed and speed-limit display, arrival estimates and automatic rerouting.
- Faster-route suggestions when traffic conditions change.
- Navigation notifications, picture-in-picture and Android Auto integration where supported by the device and host.
- Route and navigation behavior can use open routing services and downloaded routing data when Google services are disabled or unavailable.

### Public transit

- Transit journeys with departure and arrival times, transfers, walking legs and service information.
- Transit lines displayed using their agency colors.
- Stop pages with departure boards, countdowns and route stop lists.
- Guided transit journeys with leg-by-leg instructions and notifications.
- Open transit data and the Transitous ecosystem provide coverage where available.

### Offline maps and routing

- Download a visible map area or a larger supported region.
- Keep map tiles, place data, addresses and routing data on the device.
- Search downloaded regions without a network connection.
- Plan driving, walking and cycling routes offline where routing data is available.
- Continue turn-by-turn navigation with downloaded data and on-device voice guidance.
- Manage, update, move or delete downloaded regions and inspect their storage usage.

Offline coverage depends on the region downloaded and the availability of source data for that area.

### Voice and road awareness

- On-device neural text-to-speech for spoken navigation.
- Downloadable voice models and configurable voice speed and volume.
- Voice search using supported on-device recognition engines or a compatible Android voice-input app.
- Mapped speed cameras, traffic lights, stop signs, railway crossings and speed humps.
- Community-mapped license-plate reader locations and optional route avoidance.
- Configurable visual, vibration and spoken road alerts.

### Saved places and personal organization

- Save places into named lists with custom colors, icons and notes.
- Set Home and Work locations.
- Save routes and create home-screen shortcuts for trips.
- Export and import saved data, including supported GPX, KML and GeoJSON files.
- Import supported Google Maps saved-list and My Maps links.
- Save a parking location and find your way back to it.
- Keep recent searches and saved data locally on the device.

### Personalization and accessibility

- Light and dark themes, with optional Android wallpaper-based colors.
- App language and navigation-instruction language settings.
- Metric and imperial units, plus 12-hour and 24-hour clock formats.
- Configurable map labels, place categories, navigation layout, alerts and voice behavior.
- D-pad and keyboard navigation for supported interfaces and devices.

## Privacy and network transparency

Navira is designed to make the source and purpose of network requests understandable. Not every feature uses the same data source, and online integrations are optional.

| Activity | Main data source | Google request |
| --- | --- | --- |
| Browse the base map | OpenFreeMap and OpenStreetMap | No |
| Display open-data places | Overture Maps, AllThePlaces and OpenStreetMap data | No |
| Search online or request autocomplete | Google's public web endpoints | Yes, when Google features are enabled |
| Open a place's live details, reviews or photos | Google place data | Yes, when enabled |
| Drop a pin or resolve an OSM address | OpenStreetMap / Nominatim | No |
| Driving directions and live traffic | Google routing and traffic, with open routing data for navigation instructions | Yes, when enabled |
| Walking and cycling directions | Open routing services, with limited Google comparison behavior | May make a comparison request |
| Downloaded maps and offline routing | Data stored on the device | No |
| Saved places, lists, routes and preferences | Local app storage | No |
| On-device speech and voice guidance | Local voice model / Android speech engine | No speech-service upload by Navira |

### Google-free mode

The **Use Navira without Google** setting disables requests to Google hosts for normal map, search, place and routing features. In this mode, Navira uses open data and supported open routing services for map browsing, search and navigation. One exception is resolving shortened Google Maps links: that may contact Google unless **Open shared Google Maps links** is disabled. Downloaded regions provide the strongest offline experience.

Some online features are consequently unavailable in Google-free mode, including Google's live place details, reviews, photos, traffic information and Street View. Open-data coverage and offline downloads determine what remains available.

### What online services can receive

When Google-backed features are used, Google may receive the relevant search text, requested place or route endpoints, network address and other request metadata. Navigation rerouting and optional traffic refreshes can also send the current route position. Navira does not send a continuous GPS history as a background tracking feed.

Your saved places, lists, routes, settings and local search history remain on the device. Review the detailed request-by-request explanation in [PRIVACY.md](PRIVACY.md) before enabling online features.

## Screenshots

| Map | Search | Place details | Directions |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/01-map.png" width="180" alt="Navira map screen"> | <img src="docs/screenshots/02-search.png" width="180" alt="Navira search screen"> | <img src="docs/screenshots/03-place.png" width="180" alt="Navira place details"> | <img src="docs/screenshots/04-directions.png" width="180" alt="Navira route planning"> |

| Turn-by-turn navigation | Public transit | Transit departure board | Light map theme |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/05-navigation.png" width="180" alt="Navira navigation screen"> | <img src="docs/screenshots/06-transit.png" width="180" alt="Navira transit screen"> | <img src="docs/screenshots/07-bus-stop.png" width="180" alt="Navira departure board"> | <img src="docs/screenshots/08-map-light.png" width="180" alt="Navira light map theme"> |

## Installation

Use the APK assets attached to the repository's [Releases](../../releases) page when a release is available.

Choose the APK that matches your device architecture when releases provide separate ABI builds. Verify the APK signature before installation if a release publishes its signing fingerprint.

Navira targets Android 15 (API 35) and supports Android 8.0 (API 26) and newer, subject to device compatibility and available system features.

## Building from source

The project uses Gradle and the Android Gradle Plugin. The Android application is implemented with Kotlin and Java, Jetpack Compose and MapLibre.

For the current toolchain, required external runtime components, signing configuration and exact build commands, follow [docs/BUILDING.md](docs/BUILDING.md).

Typical local development commands:

```bash
./gradlew :core:test
./gradlew :app:assembleDebug
```

A release build requires the configured release-signing environment. Do not commit keystores, signing passwords, API credentials or local machine configuration to the repository.

## Documentation

| Document | Description |
| --- | --- |
| [FEATURES.md](FEATURES.md) | Detailed feature inventory |
| [PRIVACY.md](PRIVACY.md) | Network behavior, data handling and privacy details |
| [SPEC.md](SPEC.md) | Technical architecture and implementation reference |
| [docs/FAQ.md](docs/FAQ.md) | Frequently asked questions |
| [docs/BUILDING.md](docs/BUILDING.md) | Build environment and source-build instructions |
| [docs/book/](docs/book/README.md) | Explanations of the application's subsystems |
| [ROADMAP.md](ROADMAP.md) | Planned and ongoing work |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Contribution guidelines |
| [SECURITY.md](SECURITY.md) | Security vulnerability reporting |

## Map data and attribution

Navira uses data and services from several independent projects. The principal sources include:

- [OpenStreetMap](https://www.openstreetmap.org/copyright) for map data, under the Open Database License.
- [OpenFreeMap](https://openfreemap.org) for vector map tiles.
- [Overture Maps](https://overturemaps.org) and [AllThePlaces](https://www.alltheplaces.xyz) for open place data.
- [OpenAddresses](https://openaddresses.io) and Microsoft Building Footprints for address and building overlays.
- [Transitous](https://transitous.org) and public GTFS feeds for transit information.
- [DeFlock](https://deflock.org) and OpenStreetMap for community-mapped camera data.
- [Esri World Imagery](https://www.arcgis.com) for satellite imagery.
- Government and other public datasets for supported regional information such as fuel prices.

Data availability, update frequency and license terms vary by source and region. Preserve the relevant attribution and license notices when redistributing the application or its data.

## License

Navira is distributed under the [GNU General Public License v3.0](LICENSE).

The application also includes third-party components and assets under their respective licenses. Their notices are retained in the repository; consult the relevant license files before redistributing bundled components.

---

<div align="center">

**Navira — maps, places and navigation with control over your data.**

</div>
