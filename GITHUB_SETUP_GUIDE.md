# GitHub Setup Guide

## Step 1: Install Git for Windows

1. **Download Git**: Visit https://git-scm.com/download/win
2. **Install Git**: Run the installer with default settings
3. **Restart PowerShell**: Close and reopen your PowerShell/terminal after installation
4. **Verify Installation**: Run `git --version` to confirm it's installed

## Step 2: Generate GitHub Personal Access Token

Since GitHub no longer accepts passwords for Git operations, you need to create a Personal Access Token (PAT):

### Steps to Generate Token:

1. **Go to GitHub Settings**:
   - Visit: https://github.com/settings/tokens
   - Or navigate: GitHub → Your Profile (top right) → Settings → Developer settings → Personal access tokens → Tokens (classic)

2. **Generate New Token**:
   - Click "Generate new token" → "Generate new token (classic)"
   - Give it a descriptive name: `DigitalTolkTask Upload`
   - Set expiration: Choose your preference (30 days, 60 days, 90 days, or No expiration)

3. **Select Scopes** (permissions):
   - ✅ **repo** (Full control of private repositories) - This is the most important one
   - This gives access to:
     - repo:status
     - repo_deployment
     - public_repo
     - repo:invite
     - security_events

4. **Generate Token**:
   - Click "Generate token" at the bottom
   - **IMPORTANT**: Copy the token immediately! It will look like: `ghp_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`
   - You won't be able to see it again after closing the page
   - Save it securely (password manager, or temporary note)

5. **Use Token as Password**:
   - When Git prompts for credentials:
     - Username: `HamzaKhurshid-hash`
     - Password: Paste your Personal Access Token (NOT your GitHub password)

## Step 3: Push Code to GitHub

After Git is installed, run these commands in PowerShell:

```powershell
# Navigate to your project directory (if not already there)
cd E:\translation-management-service

# Initialize Git repository
git init

# Add remote repository
git remote add origin https://github.com/HamzaKhurshid-hash/DigitalTolkTask.git

# Add all files
git add .

# Create initial commit
git commit -m "Initial commit: Translation Management Service"

# Set branch to main
git branch -M main

# Push to GitHub (you'll be prompted for username and password/token)
git push -u origin main
```

### When prompted for credentials:
- **Username**: `HamzaKhurshid-hash`
- **Password**: Paste your Personal Access Token (the one starting with `ghp_`)

## Alternative: Use GitHub Desktop (Easier GUI Option)

If you prefer a graphical interface:

1. **Download GitHub Desktop**: https://desktop.github.com/
2. **Sign in** with your GitHub account (`HamzaKhurshid-hash`)
3. **Add Repository**:
   - File → Add Local Repository
   - Select: `E:\translation-management-service`
4. **Publish Repository**:
   - Click "Publish repository"
   - Repository name: `DigitalTolkTask`
   - Description: (optional)
   - Keep it private: (your choice)
   - Click "Publish repository"

## Troubleshooting

### If you get "remote origin already exists":
```powershell
git remote remove origin
git remote add origin https://github.com/HamzaKhurshid-hash/DigitalTolkTask.git
```

### If you need to update the remote URL:
```powershell
git remote set-url origin https://github.com/HamzaKhurshid-hash/DigitalTolkTask.git
```

### If authentication fails:
- Make sure you're using the Personal Access Token, not your GitHub password
- Verify the token has `repo` scope enabled
- Check if the token has expired

