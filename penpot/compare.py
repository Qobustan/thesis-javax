#!/usr/bin/env python3
"""
Project Comparison Utility

This script compares two project analysis results to show what changed
between versions (e.g., before and after refactoring).

Usage:
    python3 compare.py stats1.json stats2.json [--output report.md]
"""
import json
import sys
import argparse
from pathlib import Path
from typing import Dict, Set, List, Tuple

try:
    import yaml
    YAML_AVAILABLE = True
except ImportError:
    YAML_AVAILABLE = False

# Configuration constants
MAX_COMPARISON_ITEMS = 20


def load_stats(filename: str) -> Dict:
    """Load statistics from JSON file."""
    with open(filename, 'r', encoding='utf-8') as f:
        return json.load(f)

def compare_controllers(stats1: Dict, stats2: Dict) -> Dict:
    """Compare controller statistics."""
    c1 = stats1.get('controllers', {})
    c2 = stats2.get('controllers', {})
    
    files1 = set(c1.get('files', []))
    files2 = set(c2.get('files', []))
    
    return {
        'added': sorted(files2 - files1),
        'removed': sorted(files1 - files2),
        'unchanged': sorted(files1 & files2),
        'count_change': c2.get('count', 0) - c1.get('count', 0),
        'endpoint_change': c2.get('total_endpoints', 0) - c1.get('total_endpoints', 0)
    }

def compare_templates(stats1: Dict, stats2: Dict) -> Dict:
    """Compare template statistics."""
    t1 = stats1.get('templates', {})
    t2 = stats2.get('templates', {})
    
    files1 = set(t1.get('files', []))
    files2 = set(t2.get('files', []))
    
    return {
        'added': sorted(files2 - files1),
        'removed': sorted(files1 - files2),
        'unchanged': sorted(files1 & files2),
        'count_change': t2.get('count', 0) - t1.get('count', 0),
        'element_change': t2.get('total_elements', 0) - t1.get('total_elements', 0)
    }

def compare_entities(stats1: Dict, stats2: Dict) -> Dict:
    """Compare entity statistics."""
    e1 = stats1.get('entities', {})
    e2 = stats2.get('entities', {})
    
    if not e1 or not e2:
        return None
    
    classes1 = set(e1.get('classes', []))
    classes2 = set(e2.get('classes', []))
    
    return {
        'added': sorted(classes2 - classes1),
        'removed': sorted(classes1 - classes2),
        'unchanged': sorted(classes1 & classes2),
        'count_change': e2.get('count', 0) - e1.get('count', 0),
        'field_change': e2.get('total_fields', 0) - e1.get('total_fields', 0)
    }

def compare_css_classes(stats1: Dict, stats2: Dict) -> Dict:
    """Compare CSS class statistics."""
    css1 = stats1.get('css_classes', {})
    css2 = stats2.get('css_classes', {})
    
    if not css1 or not css2:
        return None
    
    classes1 = set(css1.get('classes', []))
    classes2 = set(css2.get('classes', []))
    
    return {
        'added': sorted(classes2 - classes1),
        'removed': sorted(classes1 - classes2),
        'unchanged': sorted(classes1 & classes2),
        'count_change': css2.get('count', 0) - css1.get('count', 0)
    }

def format_change(value: int) -> str:
    """Format a change value with appropriate sign."""
    if value > 0:
        return f"+{value}"
    elif value < 0:
        return str(value)
    else:
        return "0"

def generate_markdown_report(version1: str, version2: str, 
                            controllers: Dict, templates: Dict,
                            entities: Dict = None, css_classes: Dict = None) -> str:
    """Generate a markdown comparison report."""
    lines = [
        "# Project Comparison Report",
        "",
        f"Comparing `{version1}` → `{version2}`",
        "",
        "## Summary",
        "",
        "| Category | Before | After | Change |",
        "|----------|--------|-------|--------|"
    ]
    
    # Controllers
    c_before = len(controllers['unchanged']) + len(controllers['removed'])
    c_after = len(controllers['unchanged']) + len(controllers['added'])
    lines.append(f"| Controllers | {c_before} | {c_after} | {format_change(controllers['count_change'])} |")
    lines.append(f"| Endpoints | - | - | {format_change(controllers['endpoint_change'])} |")
    
    # Templates
    t_before = len(templates['unchanged']) + len(templates['removed'])
    t_after = len(templates['unchanged']) + len(templates['added'])
    lines.append(f"| Templates | {t_before} | {t_after} | {format_change(templates['count_change'])} |")
    lines.append(f"| UI Elements | - | - | {format_change(templates['element_change'])} |")
    
    # Entities
    if entities:
        e_before = len(entities['unchanged']) + len(entities['removed'])
        e_after = len(entities['unchanged']) + len(entities['added'])
        lines.append(f"| Entities | {e_before} | {e_after} | {format_change(entities['count_change'])} |")
    
    # CSS Classes
    if css_classes:
        css_before = len(css_classes['unchanged']) + len(css_classes['removed'])
        css_after = len(css_classes['unchanged']) + len(css_classes['added'])
        lines.append(f"| CSS Classes | {css_before} | {css_after} | {format_change(css_classes['count_change'])} |")
    
    # Detailed changes
    lines.extend(["", "## Detailed Changes", ""])
    
    # Controllers
    lines.extend([
        "### Controllers",
        ""
    ])
    
    if controllers['added']:
        lines.append("**Added:**")
        for item in controllers['added']:
            lines.append(f"- ✅ {item}")
        lines.append("")
    
    if controllers['removed']:
        lines.append("**Removed:**")
        for item in controllers['removed']:
            lines.append(f"- ❌ {item}")
        lines.append("")
    
    if not controllers['added'] and not controllers['removed']:
        lines.append("*No changes*")
        lines.append("")
    
    # Templates
    lines.extend([
        "### Templates",
        ""
    ])
    
    if templates['added']:
        lines.append("**Added:**")
        for item in templates['added']:
            lines.append(f"- ✅ {item}")
        lines.append("")
    
    if templates['removed']:
        lines.append("**Removed:**")
        for item in templates['removed']:
            lines.append(f"- ❌ {item}")
        lines.append("")
    
    if not templates['added'] and not templates['removed']:
        lines.append("*No changes*")
        lines.append("")
    
    # Entities
    if entities:
        lines.extend([
            "### Entities",
            ""
        ])
        
        if entities['added']:
            lines.append("**Added:**")
            for item in entities['added']:
                lines.append(f"- ✅ {item}")
            lines.append("")
        
        if entities['removed']:
            lines.append("**Removed:**")
            for item in entities['removed']:
                lines.append(f"- ❌ {item}")
            lines.append("")
        
        if not entities['added'] and not entities['removed']:
            lines.append("*No changes*")
            lines.append("")
    
    # CSS Classes
    if css_classes and (css_classes['added'] or css_classes['removed']):
        lines.extend([
            "### CSS Classes",
            ""
        ])
        
        if css_classes['added']:
            lines.append(f"**Added ({len(css_classes['added'])}):**")
            for item in css_classes['added'][:MAX_COMPARISON_ITEMS]:
                lines.append(f"- ✅ .{item}")
            if len(css_classes['added']) > MAX_COMPARISON_ITEMS:
                lines.append(f"- *...and {len(css_classes['added']) - MAX_COMPARISON_ITEMS} more*")
            lines.append("")
        
        if css_classes['removed']:
            lines.append(f"**Removed ({len(css_classes['removed'])}):**")
            for item in css_classes['removed'][:MAX_COMPARISON_ITEMS]:
                lines.append(f"- ❌ .{item}")
            if len(css_classes['removed']) > MAX_COMPARISON_ITEMS:
                lines.append(f"- *...and {len(css_classes['removed']) - MAX_COMPARISON_ITEMS} more*")
            lines.append("")
    
    return "\n".join(lines)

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
    """Main entry point."""
    parser = argparse.ArgumentParser(
        description='Compare two project statistics files',
        formatter_class=argparse.RawDescriptionHelpFormatter
    )
    
    parser.add_argument('stats1', help='First statistics file (before)')
    parser.add_argument('stats2', help='Second statistics file (after)')
    parser.add_argument('--output', '-o', help='Output markdown report file')
    parser.add_argument('--verbose', '-v', action='store_true',
                       help='Verbose output')
    parser.add_argument('--config',
                       help='Path to configuration YAML file (default: penpot-config.yaml in project root)')
    
    args = parser.parse_args()
    
    # Load configuration from YAML file
    config_root = args.config if args.config else '.'
    config = load_config(config_root)
    
    # Apply configuration defaults (command-line args override config file)
    if config:
        # Determine config path for display
        config_path = Path(config_root).resolve() if args.config and Path(config_root).is_file() else Path(config_root).resolve() / 'penpot-config.yaml'
        if args.verbose:
            print(f"📝 Loaded configuration from {config_path}")
        
        # Apply output defaults from config
        output_config = config.get('output', {})
        if not args.output and 'comparison_file' in output_config:
            args.output = output_config['comparison_file']
        
        # Apply verbose from config if not set on command line
        features = config.get('features', {})
        if not args.verbose and features.get('verbose', False):
            args.verbose = True
    
    try:
        # Load both stats files
        print(f"📊 Loading {args.stats1}...")
        stats1 = load_stats(args.stats1)
        
        print(f"📊 Loading {args.stats2}...")
        stats2 = load_stats(args.stats2)
        
        # Compare
        print("🔍 Comparing...")
        
        controllers = compare_controllers(stats1, stats2)
        templates = compare_templates(stats1, stats2)
        entities = compare_entities(stats1, stats2)
        css_classes = compare_css_classes(stats1, stats2)
        
        # Generate report
        report = generate_markdown_report(
            args.stats1, args.stats2,
            controllers, templates, entities, css_classes
        )
        
        # Output
        if args.output:
            with open(args.output, 'w', encoding='utf-8') as f:
                f.write(report)
            print(f"\n✅ Report written to {args.output}")
        else:
            print("\n" + "="*60)
            print(report)
            print("="*60)
        
    except FileNotFoundError as e:
        print(f"❌ Error: {e}")
        sys.exit(1)
    except json.JSONDecodeError as e:
        print(f"❌ Invalid JSON: {e}")
        sys.exit(1)
    except Exception as e:
        print(f"❌ Error: {e}")
        sys.exit(1)

if __name__ == "__main__":
    main()
