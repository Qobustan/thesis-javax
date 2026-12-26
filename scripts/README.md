# Scripts Directory

This directory contains various shell scripts (for Linux/macOS) and batch scripts (for Windows) for building, testing, and managing the thesis-javax project.

## Cross-Platform Support

All main development scripts are available in two versions:
- **Shell scripts (.sh)** - For Linux, macOS, and Unix-like systems
- **Batch scripts (.bat)** - For Windows systems

Both versions provide identical functionality and command-line options.

## Script Standards

All scripts in this directory follow these standards:

- **Version Headers**: Each script includes a version number and description
- **Version Flag**: All scripts support `--version` flag to display version information
- **Error Handling**: Shell scripts use `set -euo pipefail`; Batch scripts use error level checking
- **Help Documentation**: All scripts support `--help` flag with comprehensive usage information
- **Exit Status Codes**: Scripts document their exit status codes (0=success, 1=error, 2=invalid args, etc.)
- **Consistent Options**: Common flags like `--verbose`, `--help`, `--version`, and `--clean` work consistently across scripts

## Available Scripts

### Development Scripts

### 🚀 dev.sh / dev.bat
Start the Spring Boot application in development mode with hot reload.

**Requirements:** Java 25, Gradle

**Usage (Linux/macOS):**
```bash
./dev.sh [--help] [--version] [--port PORT] [--profile PROFILE]
```

**Usage (Windows):**
```batch
dev.bat [--help] [--version] [--port PORT] [--profile PROFILE]
```

**Options:**
- `--help`: Show help message
- `--version`: Show version information
- `--port PORT`: Server port (default: 8080)
- `--profile PROFILE`: Spring profile (default: dev)

### 🧪 test.sh / test.bat
Run unit tests, integration tests, or coverage reports.

**Requirements:** Java 25, Gradle

**Usage (Linux/macOS):**
```bash
./test.sh [--help] [--version] [--unit] [--integration] [--coverage] [--verbose]
```

**Usage (Windows):**
```batch
test.bat [--help] [--version] [--unit] [--integration] [--coverage] [--verbose]
```

**Options:**
- `--help`: Show help message
- `--version`: Show version information
- `--unit`: Run only unit tests
- `--integration`: Run only integration tests
- `--coverage`: Run tests with coverage report (pitest)
- `--verbose`: Show verbose test output

### 🔨 build.sh / build.bat
Build the application with various configurations.

**Requirements:** Java 25, Gradle

**Usage (Linux/macOS):**
```bash
./build.sh [--help] [--version] [--clean] [--skip-tests] [--war]
```

**Usage (Windows):**
```batch
build.bat [--help] [--version] [--clean] [--skip-tests] [--war]
```

**Options:**
- `--help`: Show help message
- `--version`: Show version information
- `--clean`: Clean before building
- `--skip-tests`: Skip running tests
- `--war`: Build WAR file for deployment

### 🎨 lint.sh / lint.bat
Format and lint code using Spotless.

**Requirements:** Java 25, Gradle

**Usage (Linux/macOS):**
```bash
./lint.sh [--help] [--version] [--fix] [--check]
```

**Usage (Windows):**
```batch
lint.bat [--help] [--version] [--fix] [--check]
```

**Options:**
- `--help`: Show help message
- `--version`: Show version information
- `--fix`: Apply formatting fixes automatically
- `--check`: Only check formatting without fixing

### 🗄️ db.sh / db.bat
Manage PostgreSQL database via Docker Compose.

**Requirements:** Docker, Docker Compose

**Usage (Linux/macOS):**
```bash
./db.sh {start|stop|restart|logs|clean} [--help] [--version]
```

**Usage (Windows):**
```batch
db.bat {start|stop|restart|logs|clean} [--help] [--version]
```

**Commands:**
- `start`: Start the database container
- `stop`: Stop the database container
- `restart`: Restart the database container
- `logs`: Show database logs (follow mode)
- `clean`: Stop and remove database container and volumes

**Options:**
- `--help`: Show help message
- `--version`: Show version information

**Database connection details:**
- Host: localhost
- Port: 9997
- Database: jdbc
- User: dbuser
- Password: dbpass

### Build and Deployment Scripts

### 🔑 generate_keys.sh
Generates cryptographic keys for the application (EC private keys, public keys, certificates, keystores).

**Requirements:** openssl, keytool

**Usage:**
```bash
./generate_keys.sh [--help] [--version] [--verbose] [--dry-run]
```

**Options:**
- `--help`: Show help message
- `--version`: Show version information
- `--verbose`: Enable verbose output
- `--dry-run`: Show what would be done without executing

### 📦 generate_protobuf.sh
Generates Java classes from Protocol Buffer definitions.

**Requirements:** protoc (Protocol Buffer compiler)

**Usage:**
```bash
./generate_protobuf.sh [--help] [--version] [--verbose]
```

**Options:**
- `--help`: Show help message
- `--version`: Show version information
- `--verbose`: Enable verbose output

### 🏗️ prebuilder.sh
Build script for frontend assets (SCSS compilation, JS/CSS minification, linting).

**Requirements:** Node.js, npm, npx

**Usage:**
```bash
./prebuilder.sh [--help] [--version] [--verbose] [--skip-lint] [--clean]
```

**Options:**
- `--help`: Show help message
- `--version`: Show version information
- `--verbose`: Enable verbose output
- `--skip-lint`: Skip the linting step
- `--clean`: Clean dist directory before building

### Utility Scripts

### 🛠️ utils.sh
Utility functions library used by other shell scripts (Linux/macOS).

**Functions provided:**
- `print_exit`: Print error message and exit
- `showBanner`: Display banner from file
- `showProgress`: Show spinner during long operations
- `installPackage`: Install apt packages with progress
- `mavenTarget`: Run Maven targets with progress
- `log`: Log message with timestamp
- `log_verbose`: Log verbose messages (when VERBOSE=1)
- `command_exists`: Check if command exists
- `check_dependencies`: Check required dependencies
- `print_success`: Print success message with green checkmark
- `print_info`: Print info message with blue icon
- `print_warning`: Print warning message with yellow icon
- `print_error`: Print error message (without exit)
- `validate_project_root`: Validate script is run from project root
- `print_header`: Print formatted script header
- `measure_time`: Calculate elapsed time from start timestamp

### 🎨 variables.sh / variables.bat
Color and constant variables for terminal output.

**Shell Script (variables.sh) - Linux/macOS:**

**Color Variables:**
- `RED`, `GREEN`, `YELLOW`, `BLUE`, `MAGENTA`, `CYAN`, `WHITE`: Color codes
- `NOCOLOR`, `RESET`: Reset color code
- `BOLD`, `DIM`, `UNDERLINE`: Text formatting codes

**Exit Code Constants:**
- `EXIT_SUCCESS`: Success (0)
- `EXIT_ERROR`: Generic error (1)
- `EXIT_INVALID_ARGS`: Invalid arguments (2)
- `EXIT_MISSING_DEPENDENCY`: Missing dependency (3)
- `EXIT_PERMISSION_DENIED`: Permission denied (4)

**Batch Script (variables.bat) - Windows:**

Provides the same color codes and exit constants for Windows batch scripts. Includes automatic VT100 terminal support enablement for Windows 10+.


### ⏳ wait-for-it.sh
Wait for a host and TCP port to become available.

**Usage:**
```bash
./wait-for-it/wait-for-it.sh host:port [-s] [-t timeout] [-- command args]
```

**Options:**
- `-h HOST | --host=HOST`: Host or IP under test
- `-p PORT | --port=PORT`: TCP port under test
- `-s | --strict`: Only execute subcommand if the test succeeds
- `-q | --quiet`: Don't output any status messages
- `-t TIMEOUT | --timeout=TIMEOUT`: Timeout in seconds, zero for no timeout
- `-- COMMAND ARGS`: Execute command with args after the test finishes

## Setup Script (../setup.sh)

Main setup script for deploying the application to Tomcat.

**Requirements:** Root privileges, Maven, Tomcat 9

**Usage:**
```bash
sudo ./setup.sh [--help] [--verbose] [--skip-tests] [APP_CONTEXT]
```

**Options:**
- `--help`: Show help message
- `--verbose`: Enable verbose output
- `--skip-tests`: Skip Maven test phase

**Arguments:**
- `APP_CONTEXT`: Application context path (default: 'app')

## Quick Start

### Development Workflow (Linux/macOS)

1. **Start the database:**
   ```bash
   ./db.sh start
   ```

2. **Run the development server:**
   ```bash
   ./dev.sh
   ```

3. **In another terminal, run tests:**
   ```bash
   ./test.sh
   ```

4. **Format your code:**
   ```bash
   ./lint.sh --fix
   ```

5. **Build for production:**
   ```bash
   ./build.sh --war
   ```

### Development Workflow (Windows)

1. **Start the database:**
   ```batch
   cd scripts
   db.bat start
   ```

2. **Run the development server:**
   ```batch
   cd scripts
   dev.bat
   ```

3. **In another terminal, run tests:**
   ```batch
   cd scripts
   test.bat
   ```

4. **Format your code:**
   ```batch
   cd scripts
   lint.bat --fix
   ```

5. **Build for production:**
   ```batch
   cd scripts
   build.bat --war
   ```

### First Time Setup (Linux/macOS)

1. **Generate keys (if needed):**
   ```bash
   ./generate_keys.sh
   ```

2. **Build frontend assets:**
   ```bash
   ./prebuilder.sh
   ```

3. **Start the database:**
   ```bash
   ./db.sh start
   ```

4. **Run the application:**
   ```bash
   ./dev.sh
   ```

### First Time Setup (Windows)

1. **Generate keys (if needed):**
   ```bash
   # Use WSL, Git Bash, or Cygwin for shell scripts
   ./generate_keys.sh
   ```

2. **Build frontend assets:**
   ```bash
   # Use WSL, Git Bash, or Cygwin for shell scripts
   ./prebuilder.sh
   ```

3. **Start the database:**
   ```batch
   cd scripts
   db.bat start
   ```

4. **Run the application:**
   ```batch
   cd scripts
   dev.bat
   ```

## Common Patterns

### Error Handling

**Shell Scripts (Linux/macOS):**
All shell scripts use `set -euo pipefail` for robust error handling:
- `set -e`: Exit on error
- `set -u`: Exit on undefined variable
- `set -o pipefail`: Exit on pipe failure

**Batch Scripts (Windows):**
Batch scripts use `if errorlevel 1` checks and exit codes for error handling.

### Verbose Mode
Enable verbose output with the `--verbose` or `-v` flag:

**Linux/macOS:**
```bash
VERBOSE=1 ./script.sh
# or
./script.sh --verbose
```

**Windows:**
```batch
script.bat --verbose
```

### Help Messages
All scripts support `--help` or `-h` to display usage information:

**Linux/macOS:**
```bash
./script.sh --help
```

**Windows:**
```batch
script.bat --help
```

### Version Information
All scripts support `--version` or `-v` to display version information:

**Linux/macOS:**
```bash
./script.sh --version
```

**Windows:**
```batch
script.bat --version
```

## Platform-Specific Notes

### Windows Users

1. **Batch Scripts Location**: All batch scripts are in the `scripts/` directory. Run them from that directory or use full paths.

2. **Docker Desktop Required**: The database scripts require Docker Desktop for Windows.

3. **Shell Scripts**: Some scripts (like `generate_keys.sh`, `generate_protobuf.sh`, `prebuilder.sh`) are only available as shell scripts. Windows users can run them using:
   - Windows Subsystem for Linux (WSL)
   - Git Bash
   - Cygwin
   - MinGW

4. **ANSI Color Codes**: Windows 10+ with VT100 support enabled will display colors correctly. The `variables.bat` script attempts to enable this automatically by checking and setting the registry key if needed.

5. **Line Endings**: Batch scripts should automatically have CRLF line endings as configured in the repository's `.gitattributes` file. If you experience issues, the repository is already configured with:
   ```
   *.bat text eol=crlf
   ```

### Linux/macOS Users

1. **Executable Permissions**: Shell scripts must be executable:
   ```bash
   chmod +x scripts/*.sh
   ```

2. **Docker**: Docker and Docker Compose must be installed for database management scripts.

3. **Dependencies**: Install required tools based on which scripts you need:
   - Java 25, Gradle: for build/dev/test/lint scripts
   - Docker, Docker Compose: for database scripts
   - openssl, keytool: for key generation
   - protoc: for protobuf generation
   - Node.js, npm: for frontend building
```

## Dependencies

Before running the scripts, ensure you have the required tools installed:

- **For development:** Java 25, Gradle
- **For database:** Docker, Docker Compose
- **For key generation:** openssl, keytool (JDK)
- **For protobuf:** protoc
- **For frontend build:** Node.js, npm
- **For deployment:** Maven, Tomcat 9

## Contributing

When adding new scripts:

**For Shell Scripts (.sh):**
1. Add proper error handling with `set -euo pipefail`
2. Implement `--help` flag with usage information
3. Add `--version` flag for version information
4. Add `--verbose` flag for detailed output
5. Source `utils.sh` for common functions
6. Make executable with `chmod +x`

**For Batch Scripts (.bat):**
1. Add proper error handling with error level checks
2. Implement `--help` flag with usage information
3. Add `--version` flag for version information
4. Use `setlocal enabledelayedexpansion` for variable handling
5. Include exit status codes in help text

**General:**
1. Update this README with script documentation
2. Create both shell and batch versions for core development scripts
3. Maintain consistent command-line options across both versions
4. Test on both platforms if possible
