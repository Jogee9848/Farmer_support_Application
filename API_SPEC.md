# API Specification — Farmer Support Application

Base URL: `/api` · Format: JSON · Response envelope: `{ success, data, message }`

## Auth
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new farmer |
| POST | `/api/auth/login` | Returns `{token, farmerId, fullName}` |

## Weather
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/weather/forecast?lat=&lng=` | 7-day forecast |
| GET | `/api/weather/alerts?lat=&lng=` | Active alerts |

## Crop
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/crop/calculate` | Multi-crop yield estimate `{acreage, cropType, soilType, season}` |
| GET | `/api/crop/list` | Available crop names |
| GET | `/api/crop/recommend?season=&rainfallLevel=` | Ranked seasonal crop recommendations |

## Disaster / Compensation
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/report/damage` | multipart: photo + farmerId, disasterType, cropType, acresAffected, quantityLostKg, aadhaarNumber, phoneNumber, latitude, longitude |
| GET | `/api/report/my-reports?farmerId=` | Farmer's report history with status/compensation |
| POST | `/api/report/review` | Government approves/rejects `{reportId, approve, compensationAmount}` - triggers notification |

## Govt Store
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/store/products?category=` | List pesticides/fertilizers/nutrients/seeds |
| POST | `/api/store/order` | Place order `{farmerId, productId, quantity, deliveryAddress}` |

## Marketplace & Direct Govt Sale
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/marketplace/list` | List crop for open-market sale |
| POST | `/api/marketplace/buy` | Buyer purchases a listing |
| POST | `/api/marketplace/sell-to-govt` | Direct sale at per-crop MSP |
| GET | `/api/marketplace/msp-rates` | Current MSP price list |
| GET | `/api/marketplace/listings?status=&saleType=` | Browse listings |

## Payments
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/payment/qr?amount=&farmerId=&purpose=` | UPI QR + PhonePe/GPay deep links |
| GET | `/api/payment/history?farmerId=` | Transaction history |

## GPS
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/gps/location?farmerId=` | Saved location + nearest center + Maps link |
| POST | `/api/gps/location` | Update coordinates |

## Forum
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/forum/posts?category=` | List posts |
| POST | `/api/forum/posts` | Create post |
| POST | `/api/forum/replies` | Reply to post |

## Notifications
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/notifications/send` | Queue SMS/push |
| GET | `/api/notifications/my?farmerId=` | In-app notification feed |

## Admin
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/admin/stats` | Registered farmers, govt sales, store purchases, compensation totals |
