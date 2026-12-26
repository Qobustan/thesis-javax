# Penpot Project Visualization Tools

This directory contains Python scripts for analyzing Spring Boot projects and generating visual design files for [Penpot](https://penpot.app/), an open-source design and prototyping platform.

## Quick Start

```bash
# Navigate to your Spring Boot project root
cd /path/to/your/spring-boot-project

# Run the interactive setup (recommended for first-time users)
python3 penpot/interactive.py

# Or run directly with all features
python3 penpot/penpot.py --include-entities --include-css --export-stats

# Open the generated .penpot file in Penpot
```

## Scripts

### penpot.py

The main script for generating comprehensive Penpot design files from Spring Boot projects.

**Features:**
- Extracts Spring MVC controllers and their endpoints
- Parses Thymeleaf HTML templates and UI elements
- Identifies entity/model classes and their fields
- Collects CSS classes from templates
- Lists static resources (CSS and JS files)
- Generates multi-page Penpot visualizations
- Exports project statistics to JSON

**Usage:**

```bash
# Basic usage - creates a Penpot file with controllers and templates
python3 penpot.py

# Interactive mode - guided setup with prompts
python3 penpot/interactive.py

# Include all features with verbose output
python3 penpot.py --include-entities --include-css --export-stats --verbose

# Export as HTML report (NEW!)
python3 penpot.py --export-html --html-file my-report.html

# Custom output file name
python3 penpot.py --output my-project.penpot

# See all options
python3 penpot.py --help
```

**Command-line Arguments:**
- `--output, -o`: Custom output file name
- `--include-entities, -e`: Include entity/model classes visualization
- `--include-css, -c`: Include CSS classes and static resources
- `--export-stats, -s`: Export project statistics to JSON
- `--export-html`: Export analysis as HTML report (NEW!)
- `--html-file`: Custom HTML file name (default: project-analysis.html)
- `--stats-file`: Custom statistics file name (default: project-stats.json)
- `--verbose, -v`: Enable verbose output
- `--root, -r`: Project root directory (default: current directory)
- `--config`: Path to YAML configuration file (default: penpot-config.yaml in project root)

**Output:**
- A `.penpot` file that can be opened in Penpot
- Optional JSON statistics file with project metrics
- Optional HTML report for viewing in web browsers (NEW!)

**Penpot File Structure:**
1. **🏗️ Controller Flow** - Overview of all controllers and their endpoints
2. **🎨 UI Templates** - Visual representation of each Thymeleaf template
3. **📦 Data Entities** - Entity classes with their fields (when `--include-entities` is used)
4. **🎨 Styles & Assets** - CSS classes and static resources (when `--include-css` is used)

**HTML Report Features (NEW!):**
- Color-coded summary statistics with gradient cards
- Detailed controller listings with endpoints
- Template element analysis
- Entity visualization with fields
- CSS class inventory
- Static resource listings
- Modern, responsive design
- Timestamp of generation

---

### svg.py

Creates SVG visualizations packaged as a ZIP file for import into Penpot.

**Features:**
- Generates SVG diagrams of controller flows
- Creates SVG representations of template UI elements
- Packages everything into a ZIP file

**Usage:**

```bash
# Basic usage
python3 svg.py

# Custom output name with verbose output
python3 svg.py --output custom-name.zip --verbose

# See all options
python3 svg.py --help
```

**Command-line Arguments:**
- `--output, -o`: Output ZIP file name (default: penpot-prototype.zip)
- `--verbose, -v`: Enable verbose output
- `--root, -r`: Project root directory (default: current directory)
- `--config`: Path to YAML configuration file (default: penpot-config.yaml in project root)

**Output:**
- A `.zip` file containing SVG visualizations
- Import into Penpot via File → Import → ZIP

---

## Requirements

- Python 3.6+
- Standard library only for basic functionality
- **Optional**: PyYAML for YAML configuration file support
  ```bash
  pip install pyyaml
  ```

## Configuration

You can create a `penpot-config.yaml` file in your project root to customize default behavior. See `penpot-config-example.yaml` for all available options.

### Configuration File Location

By default, all scripts look for `penpot-config.yaml` in the project root directory. You can specify a custom configuration file using the `--config` option:

```bash
python3 penpot/penpot.py --config /path/to/my-config.yaml
python3 penpot/svg.py --config /path/to/my-config.yaml
python3 penpot/compare.py --config /path/to/my-config.yaml
```

The `interactive.py` script automatically loads configuration from the project root.

### Configuration Priority

Command-line arguments always take precedence over configuration file settings. This allows you to:
1. Set project-wide defaults in `penpot-config.yaml`
2. Override specific settings via command-line when needed

### Example Configuration

Example minimal configuration:

```yaml
features:
  include_entities: true
  include_css: true
  export_stats: true
  export_html: false
  verbose: false

output:
  default_name: "my-project.penpot"
  svg_file: "my-project-svg.zip"
  stats_file: "my-stats.json"
  html_file: "my-report.html"
  comparison_file: "comparison.md"
```

### Configuration Sections

- **features**: Enable/disable features by default (can be overridden with command-line flags)
- **output**: Set default output file names
- **parsing**: Configure parsing limits and thresholds
- **directories**: Customize source directory paths
- **filters**: Include/exclude patterns for files
- **styling**: Customize colors for Penpot visualizations

### Requirements

YAML configuration support requires PyYAML. Install it with:

```bash
pip install pyyaml
```

If PyYAML is not installed, the scripts will:
- Display a warning if a config file is found
- Continue working normally using command-line arguments and defaults

Note: Command-line arguments will override configuration file settings.

## Testing

Run the test suite to validate the scripts are working correctly:

```bash
python3 penpot/test_scripts.py
```

The test suite validates:
- Help command functionality
- Basic file generation
- Advanced features (entities, CSS, statistics)
- Output file creation
- JSON statistics structure

## How to Use with Penpot

1. **Run the script** in your Spring Boot project directory:
   ```bash
   cd /path/to/your/spring-boot-project
   python3 penpot.py --include-entities --include-css
   ```

2. **Open Penpot** (https://penpot.app or self-hosted instance)

3. **Import the file**:
   - For `penpot.py`: Go to File → Open → Select the `.penpot` file
   - For `svg.py`: Go to File → Import → Select the `.zip` file

4. **Explore** the generated visualizations of your project architecture

## Example Output

When run on the thesis-javax project:

```
🔍 Controller & Templates...
  ✓ UserRolesManagerController.java: 4 endpoints
  ✓ LoginController.java: 4 endpoints
  ✓ index.html: 7 elements, 34 CSS classes
  ✓ registrierung_student.html: 60 elements, 32 CSS classes

📊 Summary: 8 Controllers, 9 Templates, 46 unique CSS classes
🔍 Parsing Entities...
📦 Static Resources: 33 CSS, 17 JS

🎉 thesis-javax.penpot ERSTELLT!
📊 8 Controller, 9 Templates
🚀 Penpot: File → Open → thesis-javax.penpot öffnen
```

## Statistics Export

The `--export-stats` flag generates a JSON file with detailed project metrics:

```json
{
  "controllers": {
    "count": 8,
    "total_endpoints": 19,
    "files": ["LoginController.java", "StudentController.java", ...]
  },
  "templates": {
    "count": 9,
    "total_elements": 136,
    "files": ["index.html", "registrierung_student.html", ...]
  },
  "css_classes": {
    "count": 46,
    "classes": ["btn", "form-control", "container-fluid", ...]
  },
  "static_resources": {
    "css": ["css/style.css", "bootstrap/css/bootstrap.min.css", ...],
    "js": ["js/dive.js", "bootstrap/js/bootstrap.min.js", ...]
  }
}
```

---

### compare.py

Compare two project statistics files to identify changes between versions.

**Features:**
- Shows added/removed controllers, templates, and entities
- Calculates numerical changes (endpoints, elements, etc.)
- Generates markdown comparison reports
- Useful for tracking refactoring progress

**Usage:**

```bash
# Generate stats for version 1
python3 penpot/penpot.py --export-stats --stats-file before.json

# Make changes to your project...

# Generate stats for version 2
python3 penpot/penpot.py --export-stats --stats-file after.json

# Compare
python3 penpot/compare.py before.json after.json

# Save comparison report
python3 penpot/compare.py before.json after.json --output changes.md
```

**Command-line Arguments:**
- `stats1`: First statistics file (before changes)
- `stats2`: Second statistics file (after changes)
- `--output, -o`: Save comparison report to markdown file
- `--verbose, -v`: Enable verbose output
- `--config`: Path to YAML configuration file (default: penpot-config.yaml in project root)

---

### interactive.py

Interactive command-line interface for generating Penpot visualizations.

**Features:**
- Guided setup with prompts for each option
- Shows configuration summary before execution
- Beginner-friendly alternative to command-line arguments
- Displays next steps after completion

**Usage:**

```bash
# Run interactive mode
python3 penpot/interactive.py
```

The script will guide you through:
1. Choosing output file name
2. Selecting features to include
3. Configuring statistics export
4. Confirming before execution

---

### test_scripts.py

Test suite for validating the Python scripts.

**Usage:**

```bash
python3 penpot/test_scripts.py
```

Tests include:
- Help command functionality
- Basic file generation
- Advanced features
- Output validation
- JSON structure verification

---

## Legacy Scripts

The `legacy/` directory contains older versions of these scripts that are kept for reference but may not be actively maintained.

## Contributing

When modifying these scripts:
1. Maintain backward compatibility
2. Add appropriate error handling
3. Update this README with new features
4. Test with the thesis-javax project

## License

Part of the thesis-javax project. See repository root for license information.
