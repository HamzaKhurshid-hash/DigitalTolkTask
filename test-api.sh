#!/bin/bash

# Translation Management Service API Test Script
# Base URL
BASE_URL="http://localhost:8080/api"

echo "=========================================="
echo "Translation Management Service API Tests"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 1. Login and get token
echo -e "${YELLOW}1. Testing Login...${NC}"
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }')

TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
  echo -e "${RED}Login failed!${NC}"
  echo "Response: $LOGIN_RESPONSE"
  exit 1
fi

echo -e "${GREEN}✓ Login successful${NC}"
echo "Token: ${TOKEN:0:50}..."
echo ""

# 2. Create a locale
echo -e "${YELLOW}2. Creating locale 'en' (English)...${NC}"
curl -s -X POST "$BASE_URL/locales?code=en&name=English" \
  -H "Authorization: Bearer $TOKEN" | jq .
echo ""

# 3. Create tags (via translation with tags)
echo -e "${YELLOW}3. Creating translation with tags...${NC}"
TRANSLATION_RESPONSE=$(curl -s -X POST "$BASE_URL/translations" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "key": "button.save",
    "content": "Save",
    "localeCode": "en",
    "tags": ["web", "mobile"]
  }')

TRANSLATION_ID=$(echo $TRANSLATION_RESPONSE | grep -o '"id":[0-9]*' | cut -d':' -f2)
echo -e "${GREEN}✓ Translation created${NC}"
echo "$TRANSLATION_RESPONSE" | jq .
echo ""

# 4. Create more translations
echo -e "${YELLOW}4. Creating more translations...${NC}"
curl -s -X POST "$BASE_URL/translations" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "key": "button.cancel",
    "content": "Cancel",
    "localeCode": "en",
    "tags": ["web", "desktop"]
  }' | jq .

curl -s -X POST "$BASE_URL/translations" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "key": "label.name",
    "content": "Name",
    "localeCode": "en",
    "tags": ["web", "mobile", "desktop"]
  }' | jq .
echo ""

# 5. Get translation by ID
echo -e "${YELLOW}5. Getting translation by ID ($TRANSLATION_ID)...${NC}"
curl -s -X GET "$BASE_URL/translations/$TRANSLATION_ID" \
  -H "Authorization: Bearer $TOKEN" | jq .
echo ""

# 6. Search translations
echo -e "${YELLOW}6. Searching translations by key/content...${NC}"
curl -s -X GET "$BASE_URL/translations?search=button&page=0&size=10" \
  -H "Authorization: Bearer $TOKEN" | jq .
echo ""

# 7. Search by tags
echo -e "${YELLOW}7. Searching translations by tags (web)...${NC}"
curl -s -X GET "$BASE_URL/translations?tags=web&page=0&size=10" \
  -H "Authorization: Bearer $TOKEN" | jq .
echo ""

# 8. Update translation
echo -e "${YELLOW}8. Updating translation...${NC}"
curl -s -X PUT "$BASE_URL/translations/$TRANSLATION_ID" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "key": "button.save",
    "content": "Save Updated",
    "localeCode": "en",
    "tags": ["web"]
  }' | jq .
echo ""

# 9. Export translations by locale
echo -e "${YELLOW}9. Exporting translations for locale 'en'...${NC}"
curl -s -X GET "$BASE_URL/translations/export/en" \
  -H "Authorization: Bearer $TOKEN" | jq .
echo ""

# 10. Export all translations
echo -e "${YELLOW}10. Exporting all translations...${NC}"
curl -s -X GET "$BASE_URL/translations/export" \
  -H "Authorization: Bearer $TOKEN" | jq .
echo ""

# 11. Get all locales
echo -e "${YELLOW}11. Getting all locales...${NC}"
curl -s -X GET "$BASE_URL/locales" \
  -H "Authorization: Bearer $TOKEN" | jq .
echo ""

echo -e "${GREEN}=========================================="
echo "All tests completed!"
echo "==========================================${NC}"

