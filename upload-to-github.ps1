# PowerShell script to upload project to GitHub
# Make sure Git is installed first: https://git-scm.com/download/win

Write-Host "Initializing Git repository..." -ForegroundColor Green
git init

Write-Host "Adding remote repository..." -ForegroundColor Green
git remote add origin https://github.com/HamzaKhurshid-hash/DigitalTolkTask.git

Write-Host "Adding all files..." -ForegroundColor Green
git add .

Write-Host "Creating initial commit..." -ForegroundColor Green
git commit -m "Initial commit: Translation Management Service"

Write-Host "Setting branch to main..." -ForegroundColor Green
git branch -M main

Write-Host "Pushing to GitHub..." -ForegroundColor Green
Write-Host "You will be prompted for your GitHub credentials." -ForegroundColor Yellow
git push -u origin main

Write-Host "Done! Your code has been uploaded to GitHub." -ForegroundColor Green

