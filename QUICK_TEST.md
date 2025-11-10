# Quick Test Guide - Application is Starting!

## Status
✅ **Compilation errors fixed:**
- Added missing imports (TranslationExport, AuthService)
- Fixed Lombok @Builder warning
- Added CacheConfig for cacheManager bean
- Fixed PostgreSQL port conflict (using 5433 externally)

## Application Status
The application is rebuilding with fixes. Wait 2-3 minutes, then check:
```powershell
docker-compose logs app --tail=50
```

## Once Application is Running

### 1. Login (Get Token)
```bash
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

**PowerShell:**
```powershell
$loginBody = @{username="admin";password="admin123"} | ConvertTo-Json
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
$TOKEN = $response.token
Write-Host "Token: $TOKEN"
```

### 2. Create Translation
```bash
curl -X POST http://localhost:8080/api/translations \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"key":"button.save","content":"Save","localeCode":"en","tags":["web","mobile"]}'
```

**PowerShell:**
```powershell
$headers = @{"Authorization"="Bearer $TOKEN"; "Content-Type"="application/json"}
$translation = @{key="button.save";content="Save";localeCode="en";tags=@("web","mobile")} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/translations" -Method Post -Body $translation -Headers $headers
```

### 3. Search Translations
```bash
curl -X GET "http://localhost:8080/api/translations?search=button" -H "Authorization: Bearer $TOKEN"
```

### 4. Export Translations
```bash
curl -X GET http://localhost:8080/api/translations/export/en -H "Authorization: Bearer $TOKEN"
```

## Swagger UI
Once running: http://localhost:8080/swagger-ui.html

## Check Application Status
```powershell
# Check if running
docker-compose ps

# View logs
docker-compose logs app --tail=50 -f

# Restart if needed
docker-compose restart app
```
