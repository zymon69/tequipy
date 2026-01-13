## OS-Ubuntu

### GET /api/v1/temperature/current

**Parameters:**
- `lat` (required): Latitude (-90.0 to 90.0)
- `lon` (required): Longitude (-180.0 to 180.0)

**Example Request:**
```bash
curl "http://localhost:8080/api/v1/temperature/current?lat=52.52&lon=13.41"
```

**Response:**
```json
{
  "location": {
    "lat": 52.52,
    "lon": 13.41
  },
  "current": {
    "temperatureC": 18.5,
    "windSpeedKmh": 12.3
  },
  "source": "open-meteo",
  "retrievedAt": "2024-01-11T10:12:54Z"
}
```

### API Documentation
http://localhost:8080/swagger-ui.html

## Docker

### Build Image
```bash
docker build -t temperature-proxy-api .
```

### Run Container
```bash
docker run -p 8080:8080 temperature-proxy-api
```

## Testing

### Unit Tests
```bash
./gradlew test
```

### Integration Tests
```bash
./gradlew integrationTest
```