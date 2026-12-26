# Docker Volume Binding Implementation - Summary

## Overview

This implementation adds support for persistent file storage using Docker volumes for the Game of Advistors application. Files uploaded through the application are now stored in a configurable directory that can be mounted as a Docker volume, ensuring data persistence across container restarts.

## Changes Summary

### 1. Application Configuration (`src/main/resources/application.properties`)
- Added `file.upload.directory` property with default value `/app/uploads`
- Supports environment variable override via `FILE_UPLOAD_DIR`

### 2. Onion Architecture Implementation

#### Port Interface (`application.ports.out.FileStoragePort`)
- Defines the contract for file storage operations
- Follows the hexagonal/onion architecture pattern
- Allows for easy testing and implementation swapping

#### Adapter Implementation (`adapter.out.filestorage.FileStorageAdapter`)
- Implements `FileStoragePort` interface
- Uses `@ConfigurationProperties` for configuration binding
- Creates upload directory automatically if it doesn't exist
- Stores files with "upload_" prefix

#### Controller Update (`adapter.in.web.UploadedFilesController`)
- Updated to use `FileStoragePort` instead of direct file operations
- Improved error handling with descriptive messages
- Maintains backward compatibility with existing upload endpoint

### 3. Docker Configuration

#### Dockerfile
- Multi-stage build using Gradle 8.5 and JDK 21
- Runtime stage uses Eclipse Temurin 21 JRE Alpine
- Creates `/app/uploads` directory with secure permissions (755)
- Exposes port 9999 for the application
- Sets `FILE_UPLOAD_DIR` environment variable

#### docker-compose.yaml
- Added `app` service with build configuration
- Configured `database` service with PostgreSQL 15
- Created two named volumes:
  - `postgres_data`: For database persistence
  - `upload_data`: For file upload persistence
- Set up `app-network` bridge network for service communication
- Environment variables configured for database connection and file storage

#### .dockerignore
- Excludes build artifacts, IDE files, and dependencies
- Keeps Docker builds clean and efficient

#### Docker README (`docker/README.md`)
- Comprehensive documentation in German
- Explains architecture and volume setup
- Provides usage instructions
- Includes production deployment guidance

## Architecture Benefits

1. **Persistence**: Files survive container restarts and updates
2. **Separation of Concerns**: Clean separation following onion architecture
3. **Flexibility**: Easy to configure for different environments
4. **Production-Ready**: Supports host directory binding for production
5. **Security**: Secure permissions and proper error handling
6. **Maintainability**: Well-documented and testable

## Testing

- All ArchUnit tests pass, confirming onion architecture compliance
- CodeQL security scan found no vulnerabilities
- Configuration validated using `docker compose config`

## Usage

### Development
```bash
cd docker
docker-compose up -d
```

### Production (with host directory binding)
Modify `docker-compose.yaml` to use host path:
```yaml
volumes:
  - /path/on/host/uploads:/app/uploads
```

### Environment Variable Override
```bash
FILE_UPLOAD_DIR=/custom/path docker-compose up
```

## Migration Notes

Existing functionality remains unchanged:
- Upload endpoint: `POST /upload` with parameter `datei`
- Files are stored with prefix `upload_` as before
- No breaking changes to the API

## Security Considerations

- Upload directory uses secure permissions (755)
- Descriptive error messages for debugging
- No sensitive information exposed in logs
- CodeQL scan passed with no vulnerabilities

## Future Enhancements

Possible improvements for the future:
- File size validation
- File type restrictions
- Cleanup of old files
- Backup strategies
- Monitoring and metrics
