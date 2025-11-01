@echo off
echo Configuring Git...
git config --global user.email "Wasif786hyd@gmail.com"

echo Initializing git repository...
git init

echo Adding all files...
git add .

echo Committing changes...
git commit -m "first commit"

echo Setting branch to main...
git branch -M main

echo Adding remote origin...
git remote add origin https://github.com/Wasiff786/GyanHub.git

echo Pushing to GitHub...
git push -u origin main

echo Done!
pause

