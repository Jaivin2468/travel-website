# TravelWise

A climate-aware travel planning and booking website. It checks the weather at your destination, compares it with the heat, cold and humidity you are comfortable with, and then suggests places, the best time of day to visit them, what to pack and a day-by-day itinerary. You can also book hotels and cabs and pay online (demo mode or Razorpay test mode).

College project by Jaivin Trivedi, B.Tech IT, Dharmsinh Desai University.

## Features

- Register and login with JWT, user and admin roles, and a comfort profile (heat, cold, humidity)
- Destinations, places, hotels and rooms, with an admin panel to manage all the data
- Trip planner: live forecast, personal comfort score, ranked places with the best time of day, best months to travel, and a packing guide (wear, carry, avoid)
- Day-by-day itinerary generator with weather alerts, indoor alternatives, editing, and your bookings on the right days
- Hotel search with filters and sorting, map view, compare up to three hotels, and a wishlist
- Hotel and cab booking, room availability check, payment with signature verification, refunds on cancellation, and printable invoices

## Tech stack

| Part | Technology |
| --- | --- |
| Frontend | React, Vite, React Router, Axios, Tailwind CSS, Leaflet |
| Backend | Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA with Hibernate |
| Database | MySQL 8.4 |
| External services | Open-Meteo (weather), OpenStreetMap (map tiles), Razorpay (optional payments) |

## How it works

    Browser (React)  ->  /api  ->  Spring Boot REST API  ->  MySQL
                                          |
                                          +-> Open-Meteo (weather forecast)
                                          +-> Razorpay (payments, optional)

The comfort score turns your heat, cold and humidity sliders (1 to 5) into a personal comfort range. Each day is scored for the morning, afternoon and evening, and the itinerary planner puts outdoor places in the comfortable hours and indoor places in the uncomfortable ones.

## Project structure

    travel-website/
      backend/    Spring Boot application (controller, service, repository, entity, dto, config)
      frontend/   React application (pages, components, context, api, utils)

## Getting started

You need JDK 21, Node.js (LTS) and MySQL 8.4.

**1. Create the database**

    mysql -u root -p
    CREATE DATABASE travel_db;
    CREATE USER 'travel_user'@'localhost' IDENTIFIED BY 'choose_a_password';
    GRANT ALL PRIVILEGES ON travel_db.* TO 'travel_user'@'localhost';

**2. Start the backend**

    cd backend
    export DB_PASSWORD=choose_a_password
    ./mvnw spring-boot:run

The tables and the sample data (Dubai, Manali, Goa and Leh) are created on the first start.

**3. Start the frontend**

    cd frontend
    npm install
    npm run dev

Open http://localhost:5173

## Environment variables

| Variable | Purpose |
| --- | --- |
| DB_PASSWORD | Password of the MySQL user (required) |
| JWT_SECRET | Secret for signing login tokens (set your own for any real use) |
| RAZORPAY_KEY_ID, RAZORPAY_KEY_SECRET | Optional. Razorpay test keys. Without them, payments run in demo mode |

## Default account

An admin is created on the first start: admin@travel.com with the password Admin@123. Change it before sharing the site.

## Main API endpoints

| Area | Endpoints |
| --- | --- |
| Auth | POST /api/auth/register, POST /api/auth/login, GET and PUT /api/auth/me |
| Catalogue | GET /api/destinations, /api/places, /api/hotels, /api/hotels/search, /api/hotels/compare |
| Trip planner | POST /api/trips/plan, GET /api/trips/best-months |
| Itinerary | POST /api/itineraries/generate, GET, PUT and DELETE /api/itineraries/{id} and its items |
| Bookings | POST /api/bookings/hotel, POST /api/bookings/cab, GET /api/bookings, cancel and refund-preview |
| Payments | POST /api/payments/order, POST /api/payments/verify |
| Wishlist | GET, POST and DELETE /api/wishlist |
| Admin | /api/admin/** (destinations, places, hotels, rooms, climate, packing rules, cabs, bookings) |

## Running the tests

    cd backend
    ./mvnw test -Dtest='ComfortCalculatorTest,RefundPolicyTest,AlertCalculatorTest,ItineraryPlannerTest'

## Limitations and future work

- The forecast covers about two weeks. Later dates use monthly averages.
- Places, hotels, prices and climate averages are sample data.
- Payments use a demo gateway unless Razorpay test keys are set.
- Planned: Docker setup, cloud deployment, email notifications, real hotel and cab partner APIs, more destinations and languages.