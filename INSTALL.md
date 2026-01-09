# Quick Start Without Maven Installation

If you don't have Maven installed, use the Maven Wrapper (`mvnw.cmd`):

## 🚀 Quick Commands

### Windows (PowerShell/CMD):

```powershell
# Build the project
.\mvnw.cmd clean install

# Run the application
.\mvnw.cmd spring-boot:run

# Run tests
.\mvnw.cmd test

# Run integration tests
.\mvnw.cmd verify -P integration-tests
```

### Alternative: Use your IDE

#### IntelliJ IDEA:
1. Open the `EcommServices` folder in IntelliJ
2. Wait for Maven to sync (bottom right corner)
3. Right-click `EcommerceApiApplication.java` → Run
4. Or use the green play button

#### VS Code:
1. Install "Extension Pack for Java" extension
2. Open `EcommServices` folder
3. Press F5 to run
4. Or right-click `EcommerceApiApplication.java` → Run Java

#### Eclipse:
1. File → Import → Existing Maven Projects
2. Select `EcommServices` folder
3. Right-click project → Run As → Spring Boot App

## 📦 Install Maven (Recommended for Long-term)

### Windows - Using Chocolatey:
```powershell
choco install maven
```

### Windows - Using Scoop:
```powershell
scoop install maven
```

### Windows - Manual Installation:
1. Download from: https://maven.apache.org/download.cgi
2. Extract to `C:\Program Files\Apache\maven`
3. Add to PATH:
   - Open System Properties → Environment Variables
   - Add `C:\Program Files\Apache\maven\bin` to PATH
4. Restart terminal
5. Verify: `mvn -version`

## 🎯 After Installation

Once Maven is installed/working, you can use:

```bash
mvn clean install       # Build
mvn spring-boot:run     # Run
mvn test               # Test
```

## ✅ Verify Installation

```powershell
# Check Java (required)
java -version

# Check Maven (after installation)
mvn -version

# Or use wrapper (no installation needed)
.\mvnw.cmd -version
```
