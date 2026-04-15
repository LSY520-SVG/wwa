# API Notes

Base URL: `http://localhost:8080`

## Auth

- POST `/api/auth/register`  { username, password }
- POST `/api/auth/login`     { username, password }
- POST `/api/auth/logout`
- POST `/api/auth/forgot-password`  { username, newPassword }

## User

- GET `/api/users/me`
- PUT `/api/users/me`
- GET `/api/users/addresses`
- POST `/api/users/addresses`
- PUT `/api/users/addresses/{id}`
- DELETE `/api/users/addresses/{id}`

## Menu

- GET `/api/categories`
- GET `/api/dishes`            params: keyword, categoryId, minPrice, maxPrice, sortBy, page, size
- GET `/api/dishes/{id}`
- GET `/api/dishes/hot`
- GET `/api/dishes/recommend`
- GET `/api/combos`
- GET `/api/combos/{id}`
- GET `/api/combos/{id}/items`
- GET `/api/stores`

## Cart + Orders

- GET `/api/cart`
- POST `/api/cart`
- PUT `/api/cart/{id}`
- DELETE `/api/cart/{id}`
- DELETE `/api/cart`

- POST `/api/orders`
- GET `/api/orders/my`
- GET `/api/orders/{id}`
- POST `/api/orders/{id}/cancel`
- POST `/api/orders/{id}/pay`  (mock)

## Favorites + Reviews

- GET `/api/favorites`
- POST `/api/favorites`
- DELETE `/api/favorites/{id}`

- POST `/api/reviews`
- GET `/api/reviews`           params: itemId
- GET `/api/reviews/my`

## Content

- GET `/api/content`           params: type

## Admin

- GET `/api/admin/users`
- PUT `/api/admin/users/{id}/status`

- GET `/api/admin/categories`
- POST `/api/admin/categories`
- PUT `/api/admin/categories/{id}`
- DELETE `/api/admin/categories/{id}`

- GET `/api/admin/dishes`
- POST `/api/admin/dishes`
- PUT `/api/admin/dishes/{id}`
- DELETE `/api/admin/dishes/{id}`

- GET `/api/admin/combos`
- POST `/api/admin/combos`
- PUT `/api/admin/combos/{id}`
- DELETE `/api/admin/combos/{id}`
- GET `/api/admin/combos/{id}/items`
- POST `/api/admin/combos/{id}/items`

- GET `/api/admin/stores`
- POST `/api/admin/stores`
- PUT `/api/admin/stores/{id}`
- DELETE `/api/admin/stores/{id}`

- GET `/api/admin/orders`
- GET `/api/admin/orders/{id}`
- PUT `/api/admin/orders/{id}/status`

- GET `/api/admin/reviews`
- PUT `/api/admin/reviews/{id}/status`
- DELETE `/api/admin/reviews/{id}`

- GET `/api/admin/content`
- POST `/api/admin/content`
- PUT `/api/admin/content/{id}`
- DELETE `/api/admin/content/{id}`

- GET `/api/admin/stats/summary`
