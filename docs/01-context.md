# Context — Stock Alert System

## Overview
Stock alert application where users can create their own rules that determine when they receive notifications.
A user may select a stock symbol, a condition, and a threshold.
For example, symbol: AAPL, condition: is below, threshold: $340.
Alerts make it easy to monitor stocks so that users don't have to watch stock prices all day.
The application is split into separate services. One service fetches prices from the Finnhub API, and the services communicate with each other through a message broker (RabbitMQ).

## Users
| Actor | Description |
|---|---|
| User | creates, views, pauses, removes alert rules |
| Finnhub | external API to fetch stock prices |
| System | polls prices, evaluates rules, sends alerts |

## Features
- User can create stock alert rules
- User can view alerts, rules, and delete or re-activate triggered rules
- User can pause/delete their rules
- Stock price checks using Finnhub API
- Web interface

## Constraints and Assumptions
- No authentication to make grading/testing simpler
- Finnhub only allows 60 API calls per minute
- Application starts with one command: `docker compose up`
- Each service that stores data has its own database
- Prices do not change while the market is closed

## Technology
Java 25, Spring Boot, Maven, Thymeleaf, JUnit 5, Cucumber, Docker, Finnhub, RabbitMQ, PostgreSQL

- Thymeleaf for local web GUI
- Cucumber for acceptance tests
- JUnit 5 for unit tests
- Finnhub for stock API calls
- Docker for distributed services
- RabbitMQ for communication between services
- PostgreSQL for distributed databases