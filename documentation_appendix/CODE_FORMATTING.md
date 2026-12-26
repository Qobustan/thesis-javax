# Code Formatting Standard

This repository uses automated code formatting to maintain consistent code style across the project.

## Java Code Formatting

We use **Spotless** with **Google Java Format** for automatic Java code formatting.

### Running the Formatter

```bash
# Check if your code is properly formatted
./gradlew spotlessCheck

# Automatically fix formatting issues
./gradlew spotlessApply
```

### What Gets Formatted

- **Import ordering**: Imports are organized into groups
- **Indentation**: 2 spaces (Google Java Format standard)
- **Line wrapping**: Long lines are wrapped for readability
- **Trailing whitespace**: Automatically removed
- **File endings**: Files end with a newline

### IDE Integration

The `.editorconfig` file in the root directory configures your IDE to match the formatting standard:
- Java files: 4-space indentation
- Other files (JS, CSS, HTML): 2-space indentation
- YAML/JSON: 2-space indentation
- Shell scripts: 2-space indentation

Most modern IDEs (IntelliJ IDEA, VS Code, Eclipse) support `.editorconfig` automatically.

### Excluded Files

Some files are excluded from formatting:
- `**/authentification/security/security_config/SecurityConfig.java` - Uses Java 22+ `_` lambda syntax
- `**/config/SecurityConfig.java` - Uses Java 22+ `_` lambda syntax

These files use Java 22+ features not yet fully supported by Google Java Format.

## GitHub Linguist Configuration

The `.gitattributes` file configures how GitHub classifies languages in the repository:

- Text and documentation files are marked as `linguist-documentation`
- Archived code is marked as `linguist-vendored`
- Shell scripts without extensions are explicitly marked as `linguist-language=Shell`

This ensures GitHub correctly identifies Java and Shell as the primary languages, eliminating the "Other" classification.

## Best Practices

1. **Run spotless before committing**: Always run `./gradlew spotlessApply` before committing your changes
2. **Configure your IDE**: Make sure your IDE respects the `.editorconfig` settings
3. **Don't manually format**: Let the automated tools handle formatting to ensure consistency
4. **Review formatted changes**: While formatting is automated, always review the changes before committing

## Troubleshooting

### Spotless fails on my changes

If `spotlessCheck` fails, simply run:
```bash
./gradlew spotlessApply
```

This will automatically fix most formatting issues.

### My IDE uses different formatting

Make sure your IDE is configured to use the `.editorconfig` file. Most modern IDEs support this automatically, but you may need to enable it in settings.

### A file can't be formatted

If a file uses syntax not supported by Google Java Format (like Java 22+ features), it can be excluded in `spotless.gradle`.

## More Information

- [Spotless Documentation](https://github.com/diffplug/spotless)
- [Google Java Format](https://github.com/google/google-java-format)
- [EditorConfig](https://editorconfig.org/)
- [GitHub Linguist](https://github.com/github-linguist/linguist)
