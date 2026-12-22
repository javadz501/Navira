<div align="center">

<img src="app/src/main/res/drawable-nodpi/navira_logo.webp" width="144" alt="Navira app logo">

# Navira Maps

**Open-data maps and configurable navigation for Android — with or without Google services.**

Explore places, plan multi-stop journeys and navigate with turn-by-turn guidance. Navira combines open map and place data with optional online integrations; its core map and location stack does not require Google Play Services, a Google account or the Google Maps SDK.

[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)

[Features](#features) · [Comparison](#how-navira-compares) · [Privacy](#privacy-and-network-transparency) · [Screenshots](#screenshots) · [Install](#installation) · [Build](#building-from-source) · [Documentation](#documentation)

</div>

---

## Overview

Navira is an Android maps and navigation application that combines an OpenStreetMap-based map with rich place discovery, route planning, turn-by-turn guidance and optional online services.

The application is designed for both standard Android devices and de-Googled systems. Map rendering and location fixes use the Android platform rather than Google Play Services. Open map data, downloaded regions and the **Use Navira without Google** mode let you browse and navigate without sending requests to Google. If you enable the relevant integrations, Google public web endpoints can provide place details, reviews, photos, Street View, driving routes and live traffic. Navira does not use the Google Maps SDK.

Navira does not require an account or an application API key. Saved places, lists, search history and preferences are stored locally on the device. The app does not operate a Navira account backend or add its own analytics and telemetry.

## How Navira compares

Navira is not intended to be a universal replacement for every mapping app. Its defining approach is to combine open geographic data, downloadable offline resources and configurable online services, while keeping Google-dependent features optional.

| Area | **Navira** | **Google Maps** | **CoMaps** | **Neshan (نشان)** |
| --- | --- | --- | --- | --- |
| Primary focus | Configurable Android navigation: open data, optional Google-backed discovery/routing, and offline regions | Broad mainstream maps, business discovery, reviews, Street View and traffic-aware navigation | Community-led, privacy-first, offline-focused maps and navigation | Navigation and local mapping with a strong focus on Iranian roads and driving needs |
| Map and place data | OpenStreetMap-based map; Navira place datasets from Overture Maps, AllThePlaces and OSM; optional Google place layer | Google's global map and place ecosystem | Primarily OpenStreetMap, with community contributions and open knowledge sources | OpenStreetMap-based maps with Neshan's own services and regional coverage |
| Google dependency | No Google Play Services or Google Maps SDK required; Google web requests are optional and can be disabled | Google service ecosystem | No Google account or Google service dependency for its core offline use | Separate service and platform model; this comparison does not assume a Google Play Services requirement |
| Offline capability | Downloadable map, place, address and routing data; offline search and driving, walking and cycling routes where regional data is available | Downloaded areas support offline driving when the complete route is covered; live traffic and some travel modes are unavailable offline | Offline-first map browsing, search and voice navigation for driving, walking and cycling | Offers downloadable offline maps; availability of live traffic depends on connectivity |
| Live traffic and routing | Google-backed driving route and traffic when enabled; open routers provide routes in Google-free mode, without Google's live traffic | Major strength: real-time traffic, incidents and alternate-route recommendations | Not positioned around Google's live traffic ecosystem | Major strength in Iran: traffic-aware routing and local road conditions |
| Place discovery | Open-data place markers plus optional Google listings, reviews, photos, popular times and Street View | Particularly strong business listings, reviews, photos and Street View | Open-data points of interest; simpler place-detail ecosystem | Strong local place search and Iranian points of interest |
| Voice and navigation | On-device neural Piper voice option, spoken street names, lane/exit guidance, rerouting and configurable road alerts | Mature turn-by-turn guidance, lane guidance and traffic alerts; availability varies by region and language | Voice announcements for driving, cycling and walking | Persian voice guidance that speaks street names; localized driving alerts |
| Road awareness | Mapped speed cameras, speed humps, traffic lights, stop signs, crossings and community-mapped plate-camera locations; configurable alerts and selected avoidance | Traffic and incident information with broad coverage | Open map-based navigation and community data | Localized alerts for speed cameras, police checkpoints and speed bumps |
| Transit | Public-transport planning and live/open transit data where supported; Transitous fallback when Google is disabled | Broad transit coverage in supported cities | Transit layer and directions in supported areas | Combined bus and metro routing in supported areas |
| Personal data model | No Navira account or Navira-operated backend; saved data stays on-device. Optional third-party requests are documented and configurable | Integrated Google account features and Google's navigation-data ecosystem | Designed not to identify, track or collect personal information | Uses its own service ecosystem; consult its current privacy disclosures for details |

### Where Navira is different

- **A real Google-free operating mode.** Disable Google-backed search, place lookups, routing and related features, then use open data and supported open routing services. The trade-off is explicit: Google-free driving routes do not include Google's live traffic, and Google-only place details, reviews, photos and Street View are unavailable.
- **Offline data beyond a cached basemap.** A downloaded region can include map tiles, place records, addresses and routing data. Where the required regional data is installed, Navira can search and route offline for driving, walking and cycling, with spoken guidance.
- **A local neural navigation voice.** Navira can use its downloadable Piper voice on the device instead of relying on a remote speech service for spoken directions. Other compatible Android text-to-speech voices can also be selected.
- **Open data and optional commercial enrichment in one interface.** Open place data can populate the map by default; Google place information can be enabled selectively rather than being the only source for map markers.
- **Detailed road-awareness controls.** Navira combines mapped speed cameras, speed humps, traffic lights, stop signs, railway crossings and community-mapped plate-camera locations with configurable visual, vibration and spoken alerts. Coverage depends on the underlying regional data.
- **A documented, local-first data model.** Navira has no Navira account backend, analytics or advertising SDK. Its privacy documentation identifies which third-party services receive requests when their features are enabled.

### Where the alternatives may be better

- **Google Maps** remains the stronger general-purpose choice for the breadth and freshness of business listings, reviews, photos, Street View, traffic coverage and Google's wider place ecosystem. Its offline maps are useful, but offline driving is limited to the downloaded area and loses live traffic and alternate routes.
- **CoMaps** is the clearer choice when the priority is privacy by default and a fully community-led, offline-first experience. Its project states that it does not identify users, track them or collect personal information. Navira offers more optional online enrichment and configurable Google integration, which is a different privacy trade-off—not a claim that Navira collects less data than CoMaps.
- **Neshan** has a strong Iran-specific proposition: Persian spoken navigation, local traffic-aware routing, and alerts for speed cameras, police checkpoints and speed bumps. Those are important strengths for driving in Iran. Navira's distinction is its configurable Google-free mode, downloadable open-data routing stack, local neural voice option and broader control over map and data sources; this does not imply that Navira has better live traffic or local place coverage in Iran.

**In short:** choose Navira when you want control over map sources and Google connectivity, downloadable regional routing data, and configurable on-device navigation. Choose CoMaps for privacy-first offline simplicity, Google Maps for its broad global place and traffic ecosystem, or Neshan when its Iran-focused traffic and Persian navigation features best match your needs.

*Comparison references: [Google Maps navigation](https://support.google.com/maps/answer/3273406), [Google Maps offline maps](https://support.google.com/maps/answer/6291838), [CoMaps](https://www.comaps.app/) and [CoMaps on Google Play](https://play.google.com/store/apps/details?id=app.comaps.google), [Neshan on Google Play](https://play.google.com/store/apps/details?id=org.rajman.neshan.traffic.tehran.navigator). Product features and regional availability can change; the Navira column describes this repository's implementation, while competitor descriptions summarize their published feature information.*

---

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
- English and Persian app interface resources, with a separately configurable navigation-instruction language and downloadable voice models.
- Metric and imperial units, plus 12-hour and 24-hour clock formats.
- Configurable map labels, place categories, navigation layout, alerts and voice behavior.
- D-pad and keyboard navigation for supported interfaces and devices.

## Privacy and network transparency

Navira is designed to make the source and purpose of network requests understandable. Not every feature uses the same data source, and Google-backed integrations are optional. Google-free mode is a deliberate operating mode, not a claim that every default configuration avoids Google.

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
