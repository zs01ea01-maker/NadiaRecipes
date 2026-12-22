cd C:\Users\zs01e\AndroidStudioProjects\NadiaRecipes
.\gradlew.bat :app:compileDebugKotlin 2>&1 | findstr /R "^error" > errors.txt
echo Build complete, checking errors...
type errors.txt