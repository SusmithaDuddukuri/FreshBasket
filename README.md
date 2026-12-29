# FreshBasket

Fruit and vegetable store: Java 17, Spring Boot, Spring Data JPA, H2 and vanilla JavaScript modules.

## Run
    mvn spring-boot:run
Open http://localhost:8080. Starter accounts (password Fresh@123): customer@, seller@, delivery@ and admin@freshbasket.in. Change or remove them before going live.

| Dashboard | Roles |
|---|---|
| My account | All signed-in users |
| Seller | Seller, Admin |
| Delivery | Delivery, Admin |
| Admin | Admin |

## Test
    mvn test

## Layout
- `controller`: REST endpoints
- `service`: business rules
- `repository`, `model`: persistence
- `dto`, `exception`: validated requests and error handling
- `resources/static`: web pages and scripts

## API
| Method | Path | Sign-in |
|---|---|---|
| GET | /api/products, /api/me | No |
| POST | /api/register, /api/login, /api/logout | No |
| GET, POST | /api/orders | Yes |

## Limitations
No payment gateway, password reset or Spring Security (including CSRF tokens).

## Photo credits
Product photos load from Wikipedia and Wikimedia Commons under each file's own licence.

### Add household shopping profiles

Maintain household shopping preferences, member details, and shared grocery requirements.

- Module: `feature-modules/freshbasket30b/household-shopping-profiles.js`
- Export: `HouseholdShoppingProfiles`
- Includes record creation, lookup, updates, deletion, filtering, and summary operations.
