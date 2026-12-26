#!/usr/bin/env python3
"""
SVG Visualization Generator for Spring Boot Applications

This script creates SVG visualizations of Spring Boot project structure
and packages them into a ZIP file for import into Penpot.

Usage:
    python svg.py [--output FILE] [--verbose]
"""
import os
import re
import zipfile
import argparse
import sys
from pathlib import Path
from html.parser import HTMLParser
from typing import Dict, List, Tuple, Optional

try:
    import yaml
    YAML_AVAILABLE = True
except ImportError:
    YAML_AVAILABLE = False

class ThymeleafParser(HTMLParser):
    """Parser for Thymeleaf HTML templates to extract UI elements."""
    
    def __init__(self):
        super().__init__()
        self.elements = []
        self.in_th_block = False
    
    def handle_starttag(self, tag, attrs):
        attrs_dict = dict(attrs)
        if tag in ['div', 'form', 'table', 'input', 'button', 'select', 'a']:
            label = f"{tag}"
            if 'th:text' in attrs_dict or 'name' in attrs_dict:
                label += f": {attrs_dict.get('th:text', attrs_dict.get('name', ''))[:20]}"
            self.elements.append((tag, label, attrs_dict))

def parse_project(root: str = '.', verbose: bool = False) -> Tuple[Dict, Dict]:
    """
    Parse the Spring Boot project structure.
    
    Args:
        root: Root directory of the project
        verbose: Whether to print verbose output
    
    Returns:
        Tuple of (controllers, templates) dictionaries
    """
    controllers = {}
    templates = {}
    
    if verbose:
        print("🔍 Suche Controller...")
    # ALLE Java-Dateien + bessere Regex
    controller_count = 0
    for root_dir, _, files in os.walk(f"{root}/src/main/java"):
        for file in files:
            if file.endswith('.java'):
                path = os.path.join(root_dir, file)
                try:
                    with open(path, 'r', encoding='utf-8') as f:
                        content = f.read()
                        
                        # VERBESSERTE Regex - erfasst ALLE Fälle
                        patterns = [
                            r'[@]GetMapping\s*\(\s*["\']([^"\',\)]+)["\',\s\)]',  # @GetMapping("/path")
                            r'[@]PostMapping\s*\(\s*["\']([^"\',\)]+)["\',\s\)]',
                            r'[@]RequestMapping\s*\(\s*(?:value\s*=\s*)?["\']([^"\',\)]+)["\',\s\)]',
                            r'mapping\s*=\s*\{?"([^"\',\)]+)"',  # value= in RequestMapping
                            r'path\s*=\s*"/([^"\',\)]+)"',  # path="/path"
                        ]
                        
                        all_urls = []
                        for pattern in patterns:
                            urls = re.findall(pattern, content, re.IGNORECASE | re.DOTALL | re.MULTILINE)
                            all_urls.extend(urls)
                        
                        if all_urls:
                            unique_urls = list(set([u.strip() for u in all_urls if u.strip()]))
                            controllers[file] = unique_urls
                            controller_count += 1
                            if verbose:
                                print(f"✅ {file}: {len(unique_urls)} URLs -> {unique_urls[:2]}...")
                            
                except Exception as e:
                    if verbose:
                        print(f"⚠️ {file}: {e}")
    
    if verbose:
        print(f"\n📋 {controller_count} Controller gefunden")
    
    # Templates
    if verbose:
        print("🔍 Templates...")
    template_dir = Path(f"{root}/src/main/resources/templates")
    template_count = 0
    if template_dir.exists():
        parser = ThymeleafParser()
        for html_file in template_dir.rglob("*.html"):
            try:
                content = html_file.read_text()
                parser.elements = []
                parser.feed(content)
                if parser.elements:
                    templates[html_file.name] = parser.elements
                    template_count += 1
                    if verbose:
                        print(f"✅ {html_file.name}: {len(parser.elements)} Elemente")
            except:
                pass
    else:
        if verbose:
            print("❌ Kein /templates/ Ordner gefunden!")
    
    if verbose:
        print(f"\n📊 {controller_count} Controller, {template_count} Templates")
    return controllers, templates

def generate_svg_content(width=1000, height=1200, elements=None, title="Flow", urls=None):
    svg = f'''<svg width="{width}" height="{height}" xmlns="http://www.w3.org/2000/svg">
<rect x="0" y="0" width="100%" height="100%" fill="#fafafa" stroke="#e0e0e0"/>
<rect x="20" y="20" width="{width-40}" height="50" rx="10" fill="#2196F3" stroke="#1976D2"/>
<text x="50" y="52" font-size="20" font-weight="bold" fill="white">{title}</text>'''
    
    if urls:
        y = 100
        for url in urls[:5]:
            svg += f'<rect x="50" y="{y}" width="500" height="40" rx="6" fill="#4CAF50" stroke="#388E3C"/>'
            svg += f'<text x="70" y="{y+28}" font-size="14" fill="white">{url}</text>'
            y += 50
    elif elements:
        y = 100
        for tag, label, attrs in elements[:20]:
            x = 50
            w = max(300, len(label) * 12)
            if tag == 'form': fill = '#E3F2FD'
            elif tag in ['input', 'button']: fill = '#F3E5F5'
            else: fill = '#F5F5F5'
            
            svg += f'<rect x="{x}" y="{y}" width="{w}" height="55" rx="8" fill="{fill}" stroke="#666" stroke-width="2"/>'
            svg += f'<text x="{x+15}" y="{y+35}" font-size="14" font-weight="bold" fill="#333">{label}</text>'
            y += 65
    
    svg += '</svg>'
    return svg

def create_penpot_zip(controllers: Dict, templates: Dict, output_file: str = 'penpot-prototype.zip', verbose: bool = False) -> str:
    """
    Create a ZIP file with SVG visualizations for Penpot.
    
    Args:
        controllers: Dictionary of controllers
        templates: Dictionary of templates
        output_file: Output ZIP file name
        verbose: Whether to print verbose output
    
    Returns:
        Path to created ZIP file
    """
    with zipfile.ZipFile(output_file, 'w') as zf:
        # Flow-Diagramm
        flow_svg = generate_svg_content(1600, 900, None, "Spring MVC Flow")
        y = 120
        for ctrl, urls in controllers.items():
            flow_svg = flow_svg.replace('</svg>', 
                f'<rect x="50" y="{y}" width="450" height="70" rx="12" fill="#FF9800" stroke="#F57C00"/><text x="70" y="{y+25}" font-size="16" font-weight="bold" fill="white">{ctrl}</text><text x="70" y="{y+48}" font-size="13" fill="white">{len(urls)} URLs: {", ".join(urls[:3])}</text></svg>')
            y += 90
        
        zf.writestr('spring-flow.svg', flow_svg)
        
        # Templates
        for tpl, elements in templates.items():
            svg = generate_svg_content(1200, 1400, elements, f"UI: {tpl}")
            zf.writestr(f'templates/{tpl.replace(".html", ".svg")}', svg)
    
    if verbose:
        print(f"\n✅ {output_file} ERSTELLT!")
        print("🚀 Penpot: File → Import → ZIP öffnen")
    
    return output_file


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
    """Main entry point with argument parsing."""
    parser = argparse.ArgumentParser(
        description='Generate SVG visualizations from Spring Boot projects',
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
  %(prog)s                                # Basic usage
  %(prog)s --output my-viz.zip           # Custom output name
  %(prog)s --verbose                     # Verbose output
        """
    )
    
    parser.add_argument('--output', '-o', default='penpot-prototype.zip',
                       help='Output ZIP file name (default: penpot-prototype.zip)')
    parser.add_argument('--verbose', '-v', action='store_true',
                       help='Verbose output')
    parser.add_argument('--root', '-r', default='.',
                       help='Project root directory (default: current directory)')
    parser.add_argument('--config',
                       help='Path to configuration YAML file (default: penpot-config.yaml in project root)')
    
    args = parser.parse_args()
    
    # Load configuration from YAML file
    config_root = args.config if args.config else args.root
    config = load_config(config_root)
    
    # Apply configuration defaults (command-line args override config file)
    if config:
        # Determine config path for display
        config_path = Path(config_root).resolve() if args.config and Path(config_root).is_file() else Path(config_root).resolve() / 'penpot-config.yaml'
        if args.verbose:
            print(f"📝 Loaded configuration from {config_path}")
        
        # Apply output defaults from config
        output_config = config.get('output', {})
        if args.output == 'penpot-prototype.zip' and 'svg_file' in output_config:
            args.output = output_config['svg_file']
        
        # Apply verbose from config if not set on command line
        features = config.get('features', {})
        if not args.verbose and features.get('verbose', False):
            args.verbose = True
    
    try:
        controllers, templates = parse_project(args.root, args.verbose)
        output = create_penpot_zip(controllers, templates, args.output, args.verbose)
        
        if not args.verbose:
            print(f"\n✅ {output} ERSTELLT!")
            print("🚀 Penpot: File → Import → ZIP öffnen")
        
    except Exception as e:
        print(f"\n❌ Error: {e}", file=sys.stderr)
        if args.verbose:
            import traceback
            traceback.print_exc()
        sys.exit(1)


if __name__ == "__main__":
    main()

