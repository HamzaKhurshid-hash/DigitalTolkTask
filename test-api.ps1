# Translation Management Service API Test Script (PowerShell)
# Base URL
$BASE_URL = "http://localhost:8080/api"

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "Translation Management Service API Tests" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""

# 1. Login and get token
Write-Host "1. Testing Login..." -ForegroundColor Yellow
$loginBody = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

$loginResponse = Invoke-RestMethod -Uri "$BASE_URL/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
$TOKEN = $loginResponse.token

if (-not $TOKEN) {
    Write-Host "Login failed!" -ForegroundColor Red
    exit 1
}

Write-Host "✓ Login successful" -ForegroundColor Green
Write-Host "Token: $($TOKEN.Substring(0, [Math]::Min(50, $TOKEN.Length)))..." -ForegroundColor Gray
Write-Host ""

# Headers for authenticated requests
$headers = @{
    "Authorization" = "Bearer $TOKEN"
    "Content-Type" = "application/json"
}

# 2. Create a locale
Write-Host "2. Creating locale 'en' (English)..." -ForegroundColor Yellow
try {
    Invoke-RestMethod -Uri "$BASE_URL/locales?code=en&name=English" -Method Post -Headers $headers | ConvertTo-Json
} catch {
    Write-Host "Locale might already exist (this is OK)" -ForegroundColor Gray
}
Write-Host ""

# 3. Create translation with tags
Write-Host "3. Creating translation with tags..." -ForegroundColor Yellow
$translationBody = @{
    key = "button.save"
    content = "Save"
    localeCode = "en"
    tags = @("web", "mobile")
} | ConvertTo-Json

$translationResponse = Invoke-RestMethod -Uri "$BASE_URL/translations" -Method Post -Body $translationBody -Headers $headers
$TRANSLATION_ID = $translationResponse.id
Write-Host "✓ Translation created (ID: $TRANSLATION_ID)" -ForegroundColor Green
$translationResponse | ConvertTo-Json
Write-Host ""

# 4. Create more translations
Write-Host "4. Creating more translations..." -ForegroundColor Yellow
$translation2 = @{
    key = "button.cancel"
    content = "Cancel"
    localeCode = "en"
    tags = @("web", "desktop")
} | ConvertTo-Json
Invoke-RestMethod -Uri "$BASE_URL/translations" -Method Post -Body $translation2 -Headers $headers | ConvertTo-Json

$translation3 = @{
    key = "label.name"
    content = "Name"
    localeCode = "en"
    tags = @("web", "mobile", "desktop")
} | ConvertTo-Json
Invoke-RestMethod -Uri "$BASE_URL/translations" -Method Post -Body $translation3 -Headers $headers | ConvertTo-Json
Write-Host ""

# 5. Get translation by ID
Write-Host "5. Getting translation by ID ($TRANSLATION_ID)..." -ForegroundColor Yellow
Invoke-RestMethod -Uri "$BASE_URL/translations/$TRANSLATION_ID" -Method Get -Headers $headers | ConvertTo-Json
Write-Host ""

# 6. Search translations
Write-Host "6. Searching translations by key/content..." -ForegroundColor Yellow
Invoke-RestMethod -Uri "$BASE_URL/translations?search=button&page=0&size=10" -Method Get -Headers $headers | ConvertTo-Json
Write-Host ""

# 7. Search by tags
Write-Host "7. Searching translations by tags (web)..." -ForegroundColor Yellow
Invoke-RestMethod -Uri "$BASE_URL/translations?tags=web&page=0&size=10" -Method Get -Headers $headers | ConvertTo-Json
Write-Host ""

# 8. Update translation
Write-Host "8. Updating translation..." -ForegroundColor Yellow
$updateBody = @{
    key = "button.save"
    content = "Save Updated"
    localeCode = "en"
    tags = @("web")
} | ConvertTo-Json
Invoke-RestMethod -Uri "$BASE_URL/translations/$TRANSLATION_ID" -Method Put -Body $updateBody -Headers $headers | ConvertTo-Json
Write-Host ""

# 9. Export translations by locale
Write-Host "9. Exporting translations for locale 'en'..." -ForegroundColor Yellow
Invoke-RestMethod -Uri "$BASE_URL/translations/export/en" -Method Get -Headers $headers | ConvertTo-Json
Write-Host ""

# 10. Export all translations
Write-Host "10. Exporting all translations..." -ForegroundColor Yellow
Invoke-RestMethod -Uri "$BASE_URL/translations/export" -Method Get -Headers $headers | ConvertTo-Json
Write-Host ""

# 11. Get all locales
Write-Host "11. Getting all locales..." -ForegroundColor Yellow
Invoke-RestMethod -Uri "$BASE_URL/locales" -Method Get -Headers $headers | ConvertTo-Json
Write-Host ""

Write-Host "==========================================" -ForegroundColor Green
Write-Host "All tests completed!" -ForegroundColor Green
Write-Host "==========================================" -ForegroundColor Green

