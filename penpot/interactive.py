#!/usr/bin/env python3
"""
Interactive mode for penpot.py

This script provides an interactive command-line interface to select
which features to include in the Penpot visualization.
"""
import sys
import subprocess
from pathlib import Path
from typing import Dict

try:
    import yaml
    YAML_AVAILABLE = True
except ImportError:
    YAML_AVAILABLE = False

def clear_screen():
    """Clear the terminal screen."""
    print('\033[2J\033[H', end='')

def print_header():
    """Print the application header."""
    print("="*60)
    print("  Penpot Project Visualizer - Interactive Mode")
    print("="*60)
    print()

def get_yes_no(prompt, default=True):
    """Get yes/no input from user."""
    default_str = "Y/n" if default else "y/N"
    while True:
        response = input(f"{prompt} [{default_str}]: ").strip().lower()
        if not response:
            return default
        if response in ['y', 'yes']:
            return True
        if response in ['n', 'no']:
            return False
        print("Please enter 'y' or 'n'")

def get_string(prompt, default=""):
    """Get string input from user."""
    response = input(f"{prompt} [{default}]: ").strip()
    return response if response else default

def load_config(root: str = '.') -> Dict:
    """Load configuration from penpot-config.yaml if it exists."""
    # If root is a file path, use it directly
    if Path(root).is_file():
        config_path = Path(root)
    else:
        # Otherwise, treat it as a directory
        config_path = Path(root) / 'penpot-config.yaml'
    
    if not config_path.exists():
        return {}
    if not YAML_AVAILABLE:
        print("⚠️  Warning: penpot-config.yaml found but PyYAML not available.")
        return {}
    try:
        with open(config_path, 'r', encoding='utf-8') as f:
            config = yaml.safe_load(f)
            return config if config else {}
    except Exception as e:
        print(f"⚠️  Warning: Could not load config file: {e}")
        return {}

def main():
    """Run interactive mode."""
    clear_screen()
    print_header()
    
    print("This tool will guide you through generating a Penpot visualization")
    print("of your Spring Boot project.\n")
    
    # Load configuration
    config = load_config('.')
    
    # Get defaults from config
    features = config.get('features', {})
    output_config = config.get('output', {})
    
    default_output = output_config.get('default_name', Path.cwd().name + ".penpot")
    default_entities = features.get('include_entities', True)
    default_css = features.get('include_css', True)
    default_export_stats = features.get('export_stats', True)
    default_stats_file = output_config.get('stats_file', 'project-stats.json')
    default_verbose = features.get('verbose', False)
    
    if config:
        print("📝 Configuration loaded from penpot-config.yaml\n")
    
    # Collect user preferences
    print("📋 Configuration Options:")
    print("-" * 60)
    
    output_file = get_string(
        "\n1. Output file name", 
        default_output
    )
    
    include_entities = get_yes_no(
        "\n2. Include entity/model classes?",
        default=default_entities
    )
    
    include_css = get_yes_no(
        "\n3. Include CSS classes and static resources?",
        default=default_css
    )
    
    export_stats = get_yes_no(
        "\n4. Export project statistics to JSON?",
        default=default_export_stats
    )
    
    stats_file = ""
    if export_stats:
        stats_file = get_string(
            "   Statistics file name",
            default_stats_file
        )
    
    verbose = get_yes_no(
        "\n5. Enable verbose output?",
        default=default_verbose
    )
    
    # Build command
    cmd = ['python3', 'penpot/penpot.py', '--output', output_file]
    
    if include_entities:
        cmd.append('--include-entities')
    
    if include_css:
        cmd.append('--include-css')
    
    if export_stats:
        cmd.extend(['--export-stats', '--stats-file', stats_file])
    
    if verbose:
        cmd.append('--verbose')
    
    # Show summary
    print("\n" + "="*60)
    print("Configuration Summary:")
    print("="*60)
    print(f"Output file:      {output_file}")
    print(f"Include entities: {'Yes' if include_entities else 'No'}")
    print(f"Include CSS:      {'Yes' if include_css else 'No'}")
    print(f"Export stats:     {'Yes' if export_stats else 'No'}")
    if export_stats:
        print(f"Stats file:       {stats_file}")
    print(f"Verbose:          {'Yes' if verbose else 'No'}")
    print("="*60)
    
    proceed = get_yes_no("\nProceed with generation?", default=True)
    
    if not proceed:
        print("\n❌ Operation cancelled")
        return 1
    
    # Execute
    print("\n🚀 Generating visualization...\n")
    print("Command:", ' '.join(cmd))
    print("-"*60)
    
    result = subprocess.run(cmd)
    
    if result.returncode == 0:
        print("\n" + "="*60)
        print("✅ Generation completed successfully!")
        print("="*60)
        print(f"\n📁 Output file: {output_file}")
        if export_stats:
            print(f"📊 Statistics:  {stats_file}")
        print("\n💡 Next steps:")
        print("   1. Open Penpot (https://penpot.app)")
        print(f"   2. Go to File → Open")
        print(f"   3. Select {output_file}")
        print("="*60)
        return 0
    else:
        print("\n❌ Generation failed")
        return result.returncode

if __name__ == "__main__":
    try:
        sys.exit(main())
    except KeyboardInterrupt:
        print("\n\n❌ Operation cancelled by user")
        sys.exit(1)
    except Exception as e:
        print(f"\n❌ Error: {e}")
        sys.exit(1)
