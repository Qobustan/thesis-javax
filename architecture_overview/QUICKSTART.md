# Rust Script Extensions - Quick Start Guide

This guide provides a quick overview of the newly extended Rust tools for architecture analysis.

## 📦 What's Included

Two powerful command-line tools:

1. **architecture_overview** - Main analyzer for Spring Boot applications
2. **compare** - Comparison tool for tracking architectural changes

## 🚀 Quick Start

### 1. Build the Tools

```bash
cd architecture_overview
cargo build --release
```

Binaries will be at:
- `target/release/architecture_overview`
- `target/release/compare`

### 2. Basic Analysis

Analyze your project with default settings:

```bash
cargo run
# Or with the release binary:
./target/release/architecture_overview
```

This generates: `mapping.puml`

### 3. Generate All Formats

```bash
cargo run -- --format all --output architecture
```

This generates:
- `architecture.puml` - PlantUML diagram
- `architecture.json` - JSON statistics
- `architecture.md` - Markdown documentation

### 4. Export Statistics

```bash
cargo run -- --export-stats --stats-file my-stats.json
```

### 5. Compare Two Versions

```bash
# Before changes
cargo run -- --export-stats --stats-file before.json

# Make your code changes...

# After changes
cargo run -- --export-stats --stats-file after.json

# Compare
cargo run --bin compare -- before.json after.json
```

This generates: `comparison.md`

## 📋 Common Use Cases

### For Documentation

Generate markdown docs for your README:

```bash
cargo run -- --format markdown --output ARCHITECTURE
```

### For Diagrams

Generate PlantUML diagrams:

```bash
cargo run -- --format plantuml --output diagram
# Then: plantuml diagram.puml
```

### For CI/CD

Export JSON for automated checks:

```bash
cargo run --release -- --format json --output stats
# Parse stats.json in your CI pipeline
```

### With Verbose Output

Debug or see what's happening:

```bash
cargo run -- --verbose --format all
```

## 📁 Output Files

### PlantUML (.puml)
- Visual architecture diagrams
- Shows controllers, endpoints, views, services
- Relationships and data flow
- Render with PlantUML or online at https://plantuml.com/try

### JSON (.json)
- Structured project data
- Controller information
- Endpoint details
- Service dependencies
- HTML template links
- Summary statistics

### Markdown (.md)
- Human-readable documentation
- Summary tables
- Controller listings
- Endpoint tables
- Service usage
- Perfect for README or docs

### Comparison Reports (comparison.md)
- Before/after tables
- Added/removed items
- Modified controllers
- Change tracking
- Great for PRs and releases

## 🎯 Command-Line Options

### architecture_overview

| Option | Description | Default |
|--------|-------------|---------|
| `-j, --java-path` | Path to Java sources | `./src/main/java` |
| `-t, --html-path` | Path to HTML templates | `./src/main/resources/templates` |
| `-o, --output` | Output file name | `mapping` |
| `-f, --format` | Format: plantuml, json, markdown, all | `plantuml` |
| `--export-stats` | Export statistics to JSON | `false` |
| `--stats-file` | Statistics file path | `stats.json` |
| `-v, --verbose` | Verbose logging | `false` |

### compare

| Option | Description | Default |
|--------|-------------|---------|
| `<BEFORE>` | Before statistics file | Required |
| `<AFTER>` | After statistics file | Required |
| `-o, --output` | Output file path | `comparison.md` |
| `-f, --format` | Format: markdown, json | `markdown` |

## 💡 Tips

1. **Start Simple**: Run without arguments first
2. **Use Verbose**: Add `-v` when debugging
3. **Try All Formats**: Use `-f all` to see everything
4. **Track Changes**: Export stats before/after refactoring
5. **Automate**: Add to CI/CD for automatic docs
6. **Custom Paths**: Use `-j` and `-t` for non-standard layouts

## 🔍 Example Workflow

### Architecture Documentation Workflow

```bash
# 1. Analyze current state
cd architecture_overview
cargo run -- --format all --output ../docs/current-architecture

# 2. Commit the docs
cd ..
git add docs/current-architecture.*
git commit -m "Update architecture documentation"
```

### Refactoring Workflow

```bash
# 1. Capture before state
cargo run -- --export-stats --stats-file before.json

# 2. Make your changes
# ... edit code ...

# 3. Capture after state
cargo run -- --export-stats --stats-file after.json

# 4. Generate comparison
cargo run --bin compare -- before.json after.json -o refactoring-changes.md

# 5. Review changes
cat refactoring-changes.md
```

### CI/CD Workflow

```bash
# In your CI script
cd architecture_overview
cargo build --release

# Generate docs
./target/release/architecture_overview \
  --format all \
  --output ../docs/architecture \
  --export-stats

# Optionally: Compare with main branch
# ... comparison logic ...
```

## 📚 Full Documentation

For complete documentation, see:
- [README.md](README.md) - Comprehensive guide
- [ENHANCEMENT_SUMMARY.md](ENHANCEMENT_SUMMARY.md) - Enhancement details

## 🆘 Troubleshooting

### "No controllers found"
Check that `--java-path` points to your Java source directory.

### "No templates found"
Verify `--html-path` points to your HTML templates.

### "Permission denied"
Ensure read access to source directories.

### Build errors
Run `cargo clean` then `cargo build` again.

## 🤝 Comparison with Python Tools

| Feature | Rust Tools | Python Tools |
|---------|------------|--------------|
| Speed | ⚡ Very Fast | 🐌 Slower |
| PlantUML | ✅ Yes | ❌ No |
| Penpot | ❌ No | ✅ Yes |
| JSON | ✅ Yes | ✅ Yes |
| Markdown | ✅ Yes | ❌ No |
| Comparison | ✅ Yes | ✅ Yes |

**Recommendation**: Use both!
- Rust for speed and PlantUML/Markdown
- Python for Penpot design files

## 📝 License

Part of the thesis-javax project.

---

**Quick Reference Card**

```bash
# Analyze (default)
cargo run

# All formats
cargo run -- -f all -o output

# Compare versions
cargo run -- --export-stats --stats-file before.json
# ... make changes ...
cargo run -- --export-stats --stats-file after.json
cargo run --bin compare -- before.json after.json

# Production build
cargo build --release
./target/release/architecture_overview -f all
```

**Version**: 0.2.0  
**Last Updated**: 2026-02-01
