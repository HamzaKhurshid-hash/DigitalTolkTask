# CURL Commands for Testing Translation Management Service

## Prerequisites
- Application running on `http://localhost:8080`
- Default credentials: `admin` / `admin123`

## Step 1: Login and Get Token

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer"
}
```

**Save the token for subsequent requests:**
```bash
TOKEN="your-token-here"
```

---

## Step 2: Create Locale

```bash
curl -X POST "http://localhost:8080/api/locales?code=en&name=English" \
  -H "Authorization: Bearer $TOKEN"
```

---

## Step 3: Create Translation

```bash
curl -X POST http://localhost:8080/api/translations \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "key": "button.save",
    "content": "Save",
    "localeCode": "en",
    "tags": ["web", "mobile"]
  }'
```

**Create more translations:**
```bash
# Translation 2
curl -X POST http://localhost:8080/api/translations \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "key": "button.cancel",
    "content": "Cancel",
    "localeCode": "en",
    "tags": ["web", "desktop"]
  }'

# Translation 3
curl -X POST http://localhost:8080/api/translations \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "key": "label.name",
    "content": "Name",
    "localeCode": "en",
    "tags": ["web", "mobile", "desktop"]
  }'
```

---

## Step 4: Get Translation by ID

```bash
curl -X GET http://localhost:8080/api/translations/1 \
  -H "Authorization: Bearer $TOKEN"
```

---

## Step 5: Search Translations

### Search by key/content
```bash
curl -X GET "http://localhost:8080/api/translations?search=button&page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

### Search by tags
```bash
curl -X GET "http://localhost:8080/api/translations?tags=web&page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

### Search by tags and content
```bash
curl -X GET "http://localhost:8080/api/translations?search=save&tags=web,mobile&page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

---

## Step 6: Update Translation

```bash
curl -X PUT http://localhost:8080/api/translations/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "key": "button.save",
    "content": "Save Updated",
    "localeCode": "en",
    "tags": ["web"]
  }'
```

---

## Step 7: Export Translations by Locale

```bash
curl -X GET http://localhost:8080/api/translations/export/en \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
{
  "button.save": "Save",
  "button.cancel": "Cancel",
  "label.name": "Name"
}
```

---

## Step 8: Export All Translations

```bash
curl -X GET http://localhost:8080/api/translations/export \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
[
  {
    "locale": "en",
    "translations": {
      "button.save": "Save",
      "button.cancel": "Cancel"
    },
    "timestamp": 1699123456789
  }
]
```

---

## Step 9: Get All Locales

```bash
curl -X GET http://localhost:8080/api/locales \
  -H "Authorization: Bearer $TOKEN"
```

---

## Step 10: Delete Translation

```bash
curl -X DELETE http://localhost:8080/api/translations/1 \
  -H "Authorization: Bearer $TOKEN"
```

---

## Complete Test Sequence (Copy & Paste)

```bash
# 1. Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | grep -o '"token":"[^"]*' | cut -d'"' -f4)

echo "Token: $TOKEN"

# 2. Create locale
curl -X POST "http://localhost:8080/api/locales?code=en&name=English" \
  -H "Authorization: Bearer $TOKEN"

# 3. Create translations
curl -X POST http://localhost:8080/api/translations \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"key":"button.save","content":"Save","localeCode":"en","tags":["web","mobile"]}'

curl -X POST http://localhost:8080/api/translations \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"key":"button.cancel","content":"Cancel","localeCode":"en","tags":["web","desktop"]}'

# 4. Search
curl -X GET "http://localhost:8080/api/translations?search=button" \
  -H "Authorization: Bearer $TOKEN"

# 5. Export
curl -X GET http://localhost:8080/api/translations/export/en \
  -H "Authorization: Bearer $TOKEN"
```

---

## Windows PowerShell Alternative

Use the provided `test-api.ps1` script:
```powershell
cd E:\translation-management-service
.\test-api.ps1
```

Or use individual PowerShell commands (see `CURL_COMMANDS.md` for curl equivalents).

