# Spring Boot Architecture Analyzer (Rust)

A powerful command-line tool written in Rust that analyzes Spring Boot applications and generates comprehensive architecture documentation in multiple formats.

## Features

- 🔍 **Controller Analysis**: Automatically detects Spring controllers (@Controller, @RestController)
- 🗺️ **Endpoint Mapping**: Extracts all HTTP endpoints with their mappings and methods
- 🎨 **Template Detection**: Scans HTML/Thymeleaf templates for links and forms
- 🔗 **Service Dependencies**: Identifies service layer usage in controllers
- 📊 **Multiple Output Formats**:
  - PlantUML diagrams (`.puml`)
  - JSON statistics (`.json`)
  - Markdown documentation (`.md`)
- 📈 **Statistics Export**: Detailed metrics about your application architecture
- 🎯 **Configurable**: Full control via command-line arguments
- 🚀 **Fast**: Written in Rust for maximum performance

## Installation

### Prerequisites

- Rust 1.70 or higher
- Cargo (comes with Rust)

### Building from Source

```bash
cd architecture_overview
cargo build --release
```

The compiled binaries will be available at:
- `target/release/architecture_overview` - Main analyzer
- `target/release/compare` - Comparison tool

## Usage

### Basic Usage

Analyze your Spring Boot project with default settings:

```bash
cargo run
```

Or use the compiled binary:

```bash
./target/release/architecture_overview
```

### Custom Paths

Specify custom Java and template paths:

```bash
cargo run -- --java-path ./src/main/java --html-path ./src/main/resources/templates
```

### Output Formats

#### Generate PlantUML Diagram (default)

```bash
cargo run -- --output my_architecture
# Creates: my_architecture.puml
```

#### Generate JSON Statistics

```bash
cargo run -- --format json --output stats
# Creates: stats.json
```

#### Generate Markdown Documentation

```bash
cargo run -- --format markdown --output docs
# Creates: docs.md
```

#### Generate HTML Report (NEW!)

```bash
cargo run -- --format html --output report
# Creates: report.html (open directly in your browser!)
```

#### Generate All Formats

```bash
cargo run -- --format all --output architecture
# Creates: architecture.puml, architecture.json, architecture.md, architecture.html
```

### Advanced Options

#### Verbose Mode

Get detailed logging during analysis:

```bash
cargo run -- --verbose
```

#### Export Statistics

Export statistics to a separate JSON file:

```bash
cargo run -- --export-stats --stats-file project-stats.json
```

#### Include Service Layer Analysis

```bash
cargo run -- --include-services
```

### Complete Example

```bash
cargo run -- \
  --java-path ./src/main/java \
  --html-path ./src/main/resources/templates \
  --output architecture_analysis \
  --format all \
  --export-stats \
  --stats-file stats.json \
  --verbose
```

## Configuration File

### Using a Configuration File (NEW!)

Instead of typing all command-line arguments each time, you can save your preferences in a TOML configuration file:

```bash
# Create a config file
cp config.example.toml my-config.toml

# Edit the file to set your preferences
# Then run with the config file
cargo run -- --config my-config.toml
```

**Example configuration file (`config.toml`):**

```toml
# Path to Java source files
java_path = "./src/main/java"

# Path to HTML/Thymeleaf templates
html_path = "./src/main/resources/templates"

# Output file path (without extension)
output = "architecture"

# Output format: "plantuml", "json", "markdown", "html", or "all"
format = "all"

# Export statistics to a separate JSON file
export_stats = true

# Statistics file path
stats_file = "project-stats.json"

# Include service layer analysis
include_services = true

# Enable verbose output
verbose = false
```

### Combining Configuration File and CLI Arguments

CLI arguments always override configuration file settings:

```bash
# Use config file but override the output format
cargo run -- --config config.toml --format json

# Use config file but change the output location
cargo run -- --config config.toml --output my-output
```

This is useful when you have a standard configuration but need to make occasional adjustments.

## Command-Line Options

| Option | Short | Description | Default |
|--------|-------|-------------|---------|
| `--config` | `-c` | Path to configuration file (TOML format) | None |
| `--java-path` | `-j` | Path to Java source files | `./src/main/java` |
| `--html-path` | `-t` | Path to HTML/Thymeleaf templates | `./src/main/resources/templates` |
| `--output` | `-o` | Output file path (without extension) | `mapping` |
| `--format` | `-f` | Output format: `plantuml`, `json`, `markdown`, `html`, `all` | `plantuml` |
| `--export-stats` | | Export statistics to JSON | `false` |
| `--stats-file` | | Statistics file path (with --export-stats) | `stats.json` |
| `--include-services` | | Include service layer nodes and usage arrows in output (PlantUML, Markdown, HTML) | `false` |
| `--version-info` | | Display version information | `false` |
| `--verbose` | `-v` | Verbose output | `false` |
| `--help` | `-h` | Print help information | |
| `--version` | `-V` | Print version information | |

## Output Formats

### PlantUML (`.puml`)

Generates a PlantUML diagram showing:
- HTML templates (as rectangles)
- Controllers/Endpoints (as components)
- Views (as classes)
- Services (as classes, only when `--include-services` is set)
- Relationships between all components

**Visualizing PlantUML:**
1. Visit https://plantuml.com/try
2. Upload or paste the generated `.puml` file
3. Download as PNG, SVG, or other formats

Or use PlantUML locally:
```bash
plantuml architecture.puml
```

### HTML (`.html`) - NEW!

Generates a beautiful, interactive HTML report with:
- Color-coded summary statistics
- Detailed controller and endpoint tables
- Template analysis
- Service dependencies
- Responsive design
- Modern styling

**Perfect for:**
- Quick viewing without external tools
- Sharing with non-technical stakeholders
- Documentation websites
- Embedding in internal wikis

**View it:**
```bash
# Generate
cargo run -- --format html --output report

# Open in browser
open report.html  # macOS
xdg-open report.html  # Linux
start report.html  # Windows
```

### JSON (`.json`)

Structured data containing:
- Controller information with endpoints
- HTML template links
- Service dependencies
- Summary statistics

**Example structure:**
```json
{
  "controllers": [
    {
      "file": "StudentController.java",
      "class_name": "StudentController",
      "base_mapping": "/students",
      "methods_count": 5,
      "endpoints": [
        {
          "path": "/students/list",
          "http_method": "GET",
          "view": "student-list",
          "response_body": false,
          "services_used": ["studentService"]
        }
      ]
    }
  ],
  "summary": {
    "total_controllers": 8,
    "total_endpoints": 42,
    "total_html_files": 15,
    "total_services": 6,
    "total_links": 35
  }
}
```

### Markdown (`.md`)

Human-readable documentation including:
- Summary statistics
- Detailed controller information
- Endpoint tables
- Service usage
- HTML template links

Perfect for:
- README documentation
- Architecture documentation
- Onboarding new developers
- Code reviews

## What Gets Analyzed

### Java Controllers

The tool detects:
- `@Controller` annotations
- `@RestController` annotations
- `@RequestMapping` at class and method level
- `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PatchMapping`
- `@ResponseBody` annotations
- View names from return statements
- Service dependencies via `@Autowired` fields

### HTML Templates

The tool extracts:
- Form actions (`<form action="...">`)
- Thymeleaf form actions (`th:action="..."`)
- Anchor links (`<a href="...">`)
- Thymeleaf links (`th:href="..."`)
- JavaScript fetch/axios calls
- Thymeleaf includes/replaces

## Comparison Tool

The `compare` binary allows you to track architectural changes over time by comparing two statistics files.

### Usage

```bash
# Generate "before" statistics
cargo run -- --export-stats --stats-file before.json

# ... make changes to your code ...

# Generate "after" statistics
cargo run -- --export-stats --stats-file after.json

# Compare the two versions
cargo run --bin compare -- before.json after.json
```

### Command-Line Options

| Option | Short | Description | Default |
|--------|-------|-------------|---------|
| `<BEFORE>` | | Path to the first (before) statistics file | Required |
| `<AFTER>` | | Path to the second (after) statistics file | Required |
| `--output` | `-o` | Output file path for the comparison report | `comparison.md` |
| `--format` | `-f` | Output format: `markdown`, `json` | `markdown` |

### Comparison Output

The comparison tool generates a report showing:
- **Summary changes**: Before/after counts with differences
- **Added controllers**: New controllers detected
- **Removed controllers**: Controllers that were removed
- **Modified controllers**: Controllers with changed endpoint counts
- **Endpoint changes**: Added and removed endpoints
- **HTML template changes**: Added and removed templates
- **Service changes**: Added and removed services

### Example Comparison Report

```markdown
# Architecture Comparison Report

## Summary Changes

| Metric | Before | After | Change |
|--------|--------|-------|--------|
| Controllers | 8 | 10 | +2 |
| Endpoints | 42 | 48 | +6 |
| HTML Files | 15 | 16 | +1 |
| Services | 6 | 7 | +1 |

## Controller Changes

### ✅ Added Controllers

- UserProfileController
- NotificationController

### 🔄 Modified Controllers

- StudentController (endpoint count changed)
```

### Use Cases for Comparison

1. **Refactoring Validation**: Ensure your refactoring didn't accidentally remove functionality
2. **Code Review**: Show reviewers what architectural changes were made
3. **Release Notes**: Auto-generate architectural change notes
4. **CI/CD Integration**: Fail builds if architectural constraints are violated
5. **Documentation**: Track project evolution over time

## Use Cases

### 1. Project Documentation

Generate up-to-date architecture documentation automatically:

```bash
cargo run -- --format markdown --output docs/ARCHITECTURE
```

### 2. Code Review

Understand the structure before reviewing:

```bash
cargo run -- --format all --verbose
```

### 3. Refactoring

Track changes over time:

```bash
# Before refactoring
cargo run -- --export-stats --stats-file before.json

# After refactoring
cargo run -- --export-stats --stats-file after.json

# Compare (use external diff tool or create comparison script)
```

### 4. Onboarding

Help new developers understand the codebase:

```bash
cargo run -- --format all --output onboarding/architecture
```

### 5. Architecture Validation

Verify architectural patterns and dependencies:

```bash
cargo run -- --format json --output architecture-validation.json
# Parse JSON to validate rules
```

### 6. Team Configuration (NEW!)

Create a shared configuration file for the team:

```bash
# Create team config
cat > team-config.toml << EOF
java_path = "./src/main/java"
html_path = "./src/main/resources/templates"
output = "docs/architecture"
format = "all"
export_stats = true
verbose = false
EOF

# Commit the config to the repository
git add team-config.toml

# Now everyone can use the same settings
cargo run -- --config team-config.toml
```

## Integration

### CI/CD Pipeline

Add to your build process:

```yaml
# GitHub Actions example
- name: Generate Architecture Documentation
  run: |
    cd architecture_overview
    cargo build --release
    ./target/release/architecture_overview \
      --format all \
      --output ../docs/architecture \
      --export-stats
```

### Pre-commit Hook

```bash
#!/bin/bash
cd architecture_overview
cargo run -- --format markdown --output ../ARCHITECTURE.md
git add ../ARCHITECTURE.md
```

## Development

### Project Structure

```
architecture_overview/
├── Cargo.toml          # Dependencies and project config
├── Cargo.lock          # Locked dependency versions
├── README.md           # This file
├── src/
│   └── main.rs         # Main application code
└── target/             # Build artifacts (gitignored)
```

### Dependencies

- `walkdir` - Directory traversal
- `regex` - Pattern matching for Java and HTML
- `clap` - Command-line argument parsing
- `serde` & `serde_json` - JSON serialization
- `anyhow` - Error handling
- `log` & `env_logger` - Logging

### Building for Production

```bash
cargo build --release
```

The optimized binary will be at `target/release/architecture_overview`.

### Running Tests

The project includes comprehensive test coverage:
- **Unit tests**: 29 tests covering core functions in main.rs and compare.rs
- **Integration tests**: 7 tests covering full workflows and CLI commands

```bash
# Run all tests
cargo test

# Run only unit tests
cargo test --lib

# Run only integration tests
cargo test --test integration_tests

# Run tests with output
cargo test -- --nocapture

# Run a specific test
cargo test test_sanitize_name
```

All tests are automated and run in CI/CD pipelines.

## Troubleshooting

### Issue: "No controllers found"

**Solution**: Check your `--java-path` points to the correct directory containing Java source files.

### Issue: "No templates found"

**Solution**: Verify `--html-path` points to your templates directory.

### Issue: "Permission denied"

**Solution**: Ensure the tool has read access to your project directories.

### Issue: "PlantUML file too large"

**Solution**: Try splitting the analysis or filtering specific packages.

## Comparison with Python Scripts

This Rust tool is similar to the Python scripts in `penpot/` but offers:

| Feature | Rust Tool | Python Scripts |
|---------|-----------|----------------|
| **Speed** | ⚡ Very Fast | 🐌 Slower |
| **Memory** | 💚 Low usage | 💛 Higher usage |
| **PlantUML** | ✅ Yes | ❌ No |
| **Penpot Format** | ❌ No | ✅ Yes |
| **JSON Export** | ✅ Yes | ✅ Yes |
| **Markdown** | ✅ Yes | ❌ No |
| **Interactive Mode** | ❌ No* | ✅ Yes |
| **Comparison Tool** | ✅ Yes | ✅ Yes |

*Note: Interactive mode can be added in future versions

## Future Enhancements

Potential improvements:
- [x] Configuration file support (YAML/TOML) - **COMPLETED**
- [ ] REST API documentation generation
- [ ] Database schema analysis
- [ ] Dependency graph visualization
- [x] HTML output format (COMPLETED - see usage examples above)
- [ ] Interactive TUI mode
- [x] Unit tests (COMPLETED - 29 unit tests)
- [x] Integration tests (COMPLETED - 7 integration tests)
- [ ] Performance benchmarks

## Contributing

Contributions are welcome! Please:
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is part of the thesis-javax repository.

## Related Tools

- Python scripts in `penpot/` directory - Generate Penpot design files
- PlantUML - Visualize the generated diagrams

## Support

For issues or questions:
1. Check this README
2. Review the generated output with `--verbose`
3. Create an issue in the repository

---

**Version**: 0.2.0  
**Last Updated**: 2026-02-01
