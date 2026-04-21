# StayBooking

A full-stack property booking application inspired by Airbnb, built with Spring Boot and React.

## Screenshots

### Search Stays
![Search Stays](/backend/src/main/resources/static/screenshots/searchStays.png)

### Upload Stay
![Upload Stay](/backend/src/main/resources/static/screenshots/uploadStay.png) 
![Upload Stay](/backend/src/main/resources/static/screenshots/uploadStay_1.png)

### My Reservations
![My Reservations](/backend/src/main/resources/static/screenshots/reservation.png)

## Tech Stack

**Backend**
- Java 21 + Spring Boot 3
- Spring Security + JWT Authentication
- PostgreSQL + PostGIS (geospatial search)
- Google Cloud Storage (image hosting)
- Google Maps Geocoding API (address to coordinates)

**Frontend**
- React 18
- Ant Design (antd v4)

## Features

- User registration and login (Host / Guest roles)
- Hosts can upload, view, and remove property listings
- Guests can search available listings by date, location, and guest count
- Geospatial search using PostGIS `ST_DWithin`
- Guests can book and cancel reservations
- Hosts can view reservations for their listings
- JWT-based stateless authentication

## Local Development Setup

### Prerequisites
- Java 21
- Node.js 18+
- Docker

### 1. Start the database
```bash
docker-compose up -d
```

### 2. Run the backend
```bash
./gradlew bootRun
```

The backend runs on `http://localhost:8080`.

### 3. Run the frontend
```bash
cd frontend
npm install
npm start
```

The frontend runs on `http://localhost:3000`.

## Environment Notes

This project integrates with the following external services in production:

| Service | Purpose | Dev Behavior |
|---|---|---|
| Google Cloud Storage | Image hosting | Returns placeholder house images via loremflickr |
| Google Maps Geocoding API | Address to coordinates | Returns random SF Bay Area coordinates |

In `dev` profile, both services are mocked so no GCP credentials are needed for local development.

To enable real GCS and Geocoding:
1. Set `spring.profiles.active=prod` in `application.yaml`
2. Add `credentials.json` (GCS service account key) to `src/main/resources/`
3. Set a valid Google Maps API key in `application.yaml`

## Configuration
Copy `application.yaml` and set the following environment variables for production:
- `GCS_BUCKET`: Google Cloud Storage bucket name
- `GEOCODING_KEY`: Google Maps API key  
- `JWT_SECRET`: JWT signing secret (base64 encoded)

## Demo Data

When running locally in `dev` profile, sample users, listings, and bookings
are automatically seeded on startup for demonstration purposes.

All listing images are sourced from [loremflickr.com](https://loremflickr.com)
as placeholder images for local development. In production, images are uploaded
to and served from Google Cloud Storage.

Geolocation data is randomly generated within the San Francisco Bay Area
for local development. In production, addresses are resolved via the
Google Maps Geocoding API.

**Sample Host accounts:**
| Username | Password |
|---|---|
| rich_the_landlord | YT61cW |
| starry_nights | sa4NiK |
| eternal_optimist | akKKN6 |

**Sample Guest accounts:**
| Username | Password |
|---|---|
| lively_wanderlust | 1z3dUW |
| cool_coder_dude | 0k/N1i |
| thunderstorm_rider | C5AB0. |

## Security Notes

- Sensitive keys in `application.yaml` (JWT secret, GCS bucket, Maps API key) should be replaced with environment variables in production
- Passwords in `DevRunner` are for development only and are BCrypt-encoded at runtime
- The `dev` profile should never be used in production

## Project Structure

```
staybooking/
├── backend
│   ├── src/main/java/com/frances/staybooking/
│       ├── authentication/  # Login, register, JWT
│       ├── booking/         # Booking controller, service, exceptions
│       ├── listing/         # Listing controller, service, exceptions
│       ├── location/        # Geocoding service (real + mock)
│       ├── model/           # Entities, DTOs, records
│       ├── repository/      # JPA repositories
│       ├── security/        # JWT filter, CORS filter
│       ├── storage/         # GCS image upload (real + mock)
│   ├── AppConfig.java       # Security, beans configuration
│   ├── DevRunner.java       # Sample data seeder (dev only)
│   ├── GlobalControllerExceptionHandler.java   # Global exception handler
│   └── StaybookingApplication.java # Main staybooking application
├── src/main/resources/
│   ├── application.yaml
│   └── postgis_extension.sql
└── frontend/
    ├── src/
    │   ├── components/      # React components
    │   └── utils.js         # API call utilities
    └── package.json
```