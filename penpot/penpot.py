#!/usr/bin/env python3
"""
Penpot Project Generator for Spring Boot Applications

This script analyzes Spring Boot projects and generates Penpot design files
that visualize the application architecture, including controllers, templates,
entities, and their relationships.

Usage:
    python penpot.py [--output FILE] [--include-entities] [--include-css] [--verbose]
"""
import os
import re
import zipfile
import json
import argparse
import sys
from pathlib import Path
from html.parser import HTMLParser
import uuid
from typing import Dict, List, Tuple, Optional

try:
    import yaml
    YAML_AVAILABLE = True
except ImportError:
    YAML_AVAILABLE = False

# Configuration constants
MAX_ENTITIES_TO_SHOW = 20
MAX_CSS_CLASSES_TO_SHOW = 50
MAX_COMPARISON_ITEMS = 20


class ThymeleafParser(HTMLParser):
    """Parser for Thymeleaf HTML templates to extract UI elements."""
    
    def __init__(self):
        super().__init__()
        self.elements = []
        self.css_classes = set()
    
    def handle_starttag(self, tag, attrs):
        """Extract HTML tags and their attributes, including CSS classes."""
        attrs_dict = dict(attrs)
        
        # Collect CSS classes
        if 'class' in attrs_dict:
            classes = attrs_dict['class'].split()
            self.css_classes.update(classes)
        
        # Extract significant UI elements
        if tag in ['div', 'form', 'table', 'input', 'button', 'select', 'a', 'textarea', 'label']:
            label = f"{tag}"
            if 'th:text' in attrs_dict or 'name' in attrs_dict:
                label += f": {attrs_dict.get('th:text', attrs_dict.get('name', ''))[:20]}"
            elif 'id' in attrs_dict:
                label += f": #{attrs_dict['id']}"
            self.elements.append((tag, label, attrs_dict))

def parse_entities(root: str = '.', verbose: bool = False) -> Dict[str, List[str]]:
    """
    Parse Java entity classes from the project.
    
    Args:
        root: Root directory of the project
        verbose: Whether to print verbose output
    
    Returns:
        Dictionary mapping entity class names to their fields
    """
    entities = {}
    
    if verbose:
        print("🔍 Parsing Entities...")
    
    entity_patterns = [
        r'@Entity',
        r'@Table',
        r'@Document',  # MongoDB
    ]
    
    field_pattern = r'private\s+(\w+(?:<[\w,\s]+>)?)\s+(\w+)\s*;'
    
    for root_dir, _, files in os.walk(f"{root}/src/main/java"):
        for file in files:
            if file.endswith('.java'):
                path = os.path.join(root_dir, file)
                try:
                    with open(path, 'r', encoding='utf-8') as f:
                        content = f.read()
                        
                        # Check if it's an entity
                        is_entity = any(re.search(pattern, content) for pattern in entity_patterns)
                        
                        if is_entity:
                            # Extract fields
                            fields = re.findall(field_pattern, content)
                            if fields:
                                class_name = file.replace('.java', '')
                                entities[class_name] = [f"{field_type} {field_name}" for field_type, field_name in fields]
                                if verbose:
                                    print(f"✅ Entity: {class_name} ({len(fields)} fields)")
                except Exception as e:
                    if verbose:
                        print(f"⚠️  Error reading {file}: {e}")
    
    return entities


def parse_static_resources(root: str = '.', verbose: bool = False) -> Dict[str, List[str]]:
    """
    Parse static resources (CSS, JS files) from the project.
    
    Args:
        root: Root directory of the project
        verbose: Whether to print verbose output
    
    Returns:
        Dictionary with CSS and JS file lists
    """
    resources = {'css': [], 'js': []}
    
    static_dir = Path(f"{root}/src/main/resources/static")
    
    if static_dir.exists():
        # Find CSS files
        for css_file in static_dir.rglob("*.css"):
            resources['css'].append(str(css_file.relative_to(static_dir)))
            
        # Find JS files
        for js_file in static_dir.rglob("*.js"):
            resources['js'].append(str(js_file.relative_to(static_dir)))
    
    if verbose and (resources['css'] or resources['js']):
        print(f"📦 Static Resources: {len(resources['css'])} CSS, {len(resources['js'])} JS")
    
    return resources

def parse_project(root: str = '.', verbose: bool = False) -> Tuple[Dict, Dict, Dict]:
    """
    Parse the Spring Boot project structure.
    
    Args:
        root: Root directory of the project
        verbose: Whether to print verbose output
    
    Returns:
        Tuple of (controllers, templates, css_classes) dictionaries
    """
    controllers = {}
    templates = {}
    all_css_classes = set()
    
    if verbose:
        print("🔍 Controller & Templates...")
    controller_count = 0
    
    # Controllers (wie vorher)
    for root_dir, _, files in os.walk(f"{root}/src/main/java"):
        for file in files:
            if file.endswith('.java'):
                path = os.path.join(root_dir, file)
                try:
                    with open(path, 'r', encoding='utf-8') as f:
                        content = f.read()
                        patterns = [
                            r'[@]GetMapping\s*\(\s*["\']([^"\',\)]+)["\',\s\)]',
                            r'[@]PostMapping\s*\(\s*["\']([^"\',\)]+)["\',\s\)]',
                            r'[@]RequestMapping\s*\(\s*(?:value\s*=\s*)?["\']([^"\',\)]+)["\',\s\)]',
                        ]
                        all_urls = []
                        for pattern in patterns:
                            urls = re.findall(pattern, content, re.IGNORECASE | re.MULTILINE)
                            all_urls.extend(urls)
                        
                        if all_urls:
                            controllers[file] = list(set([u.strip() for u in all_urls]))
                            controller_count += 1
                            if verbose:
                                print(f"  ✓ {file}: {len(controllers[file])} endpoints")
                except Exception as e:
                    if verbose:
                        print(f"  ⚠️  {file}: {e}")
                    continue
    
    # Templates
    template_dir = Path(f"{root}/src/main/resources/templates")
    template_count = 0
    if template_dir.exists():
        parser = ThymeleafParser()
        for html_file in template_dir.rglob("*.html"):
            try:
                parser.elements = []
                parser.css_classes = set()
                parser.feed(html_file.read_text())
                if parser.elements:
                    templates[html_file.name] = parser.elements
                    all_css_classes.update(parser.css_classes)
                    template_count += 1
                    if verbose:
                        print(f"  ✓ {html_file.name}: {len(parser.elements)} elements, {len(parser.css_classes)} CSS classes")
            except Exception as e:
                if verbose:
                    print(f"  ⚠️  {html_file.name}: {e}")
                pass
    
    if verbose:
        print(f"\n📊 Summary: {controller_count} Controllers, {template_count} Templates, {len(all_css_classes)} unique CSS classes")
    
    return controllers, templates, all_css_classes

def create_penpot_project(controllers: Dict, templates: Dict, entities: Optional[Dict] = None, 
                         css_classes: Optional[set] = None, static_resources: Optional[Dict] = None,
                         project_name: str = "Spring-Prototyp") -> str:
    """
    Create a Penpot project file with visualizations.
    
    Args:
        controllers: Dictionary of controller files and their URLs
        templates: Dictionary of template files and their elements
        entities: Optional dictionary of entity classes and fields
        css_classes: Optional set of CSS classes found in templates
        static_resources: Optional dictionary of static resources
        project_name: Name for the Penpot project
    
    Returns:
        Path to the created Penpot file
    """
    project_id = str(uuid.uuid4())
    pages = []
    
    # Seite 1: Controller Flow
    flow_page = {
        "id": str(uuid.uuid4()),
        "name": "🏗️ Controller Flow",
        "shapes": []
    }
    
    # Controller Shapes
    y = 150
    for i, (ctrl, urls) in enumerate(controllers.items()):
        shape_id = str(uuid.uuid4())
        flow_page["shapes"].append({
            "id": shape_id,
            "type": "rect",
            "x": 100 + (i % 3) * 500,
            "y": y,
            "width": 400,
            "height": 80,
            "rx": 12,
            "fill": "#4CAF50",
            "stroke": "#388E3C",
            "stroke-width": 3,
            "metadata": {
                "name": f"{ctrl} ({len(urls)} URLs)"
            }
        })
        y += 100 if i % 3 == 2 else 0
        flow_page["shapes"].append({
            "id": str(uuid.uuid4()),
            "type": "text",
            "x": 120 + (i % 3) * 500,
            "y": y + 25,
            "width": 360,
            "height": 25,
            "content": ctrl,
            "font-size": 16,
            "fill": "white",
            "font-weight": "bold"
        })
    
    pages.append(flow_page)
    
    # Seiten für Templates
    for tpl_name, elements in templates.items():
        page_id = str(uuid.uuid4())
        pages.append({
            "id": page_id,
            "name": f"🎨 {tpl_name}",
            "shapes": [{
                "id": str(uuid.uuid4()),
                "type": "text",
                "x": 50,
                "y": 50,
                "width": 800,
                "height": 40,
                "content": f"Template: {tpl_name}",
                "font-size": 24,
                "font-weight": "bold",
                "fill": "#2196F3"
            }]
        })
        
        # UI Elements
        y_pos = 120
        for elem in elements[:12]:
            tag, label, attrs = elem
            shape_id = str(uuid.uuid4())
            pages[-1]["shapes"].append({
                "id": shape_id,
                "type": "rect",
                "x": 80,
                "y": y_pos,
                "width": 600,
                "height": 60,
                "rx": 8,
                "fill": "#F5F5F5" if tag not in ['form', 'input', 'button'] else "#E3F2FD",
                "stroke": "#666",
                "stroke-width": 2,
                "metadata": {"name": label}
            })
            pages[-1]["shapes"].append({
                "id": str(uuid.uuid4()),
                "type": "text",
                "x": 100,
                "y": y_pos + 35,
                "width": 550,
                "height": 25,
                "content": label,
                "font-size": 14,
                "fill": "#333"
            })
            y_pos += 75
    
    # Page for Entities (if provided)
    if entities:
        entity_page = {
            "id": str(uuid.uuid4()),
            "name": "📦 Data Entities",
            "shapes": []
        }
        
        entity_page["shapes"].append({
            "id": str(uuid.uuid4()),
            "type": "text",
            "x": 50,
            "y": 50,
            "width": 800,
            "height": 40,
            "content": f"Data Entities ({len(entities)} classes)",
            "font-size": 24,
            "font-weight": "bold",
            "fill": "#9C27B0"
        })
        
        y_pos = 120
        x_pos = 80
        col = 0
        for entity_name, fields in list(entities.items())[:MAX_ENTITIES_TO_SHOW]:
            shape_id = str(uuid.uuid4())
            entity_page["shapes"].append({
                "id": shape_id,
                "type": "rect",
                "x": x_pos + (col * 320),
                "y": y_pos,
                "width": 280,
                "height": min(200, 80 + len(fields[:8]) * 20),
                "rx": 8,
                "fill": "#E1BEE7",
                "stroke": "#9C27B0",
                "stroke-width": 2,
                "metadata": {"name": entity_name}
            })
            entity_page["shapes"].append({
                "id": str(uuid.uuid4()),
                "type": "text",
                "x": x_pos + 10 + (col * 320),
                "y": y_pos + 20,
                "width": 260,
                "height": 25,
                "content": entity_name,
                "font-size": 16,
                "font-weight": "bold",
                "fill": "#4A148C"
            })
            
            # Show first few fields
            field_y = y_pos + 50
            for field in fields[:8]:
                entity_page["shapes"].append({
                    "id": str(uuid.uuid4()),
                    "type": "text",
                    "x": x_pos + 10 + (col * 320),
                    "y": field_y,
                    "width": 260,
                    "height": 18,
                    "content": field[:35],
                    "font-size": 11,
                    "fill": "#666"
                })
                field_y += 18
            
            col += 1
            if col >= 3:
                col = 0
                y_pos += 220
        
        pages.append(entity_page)
    
    # Page for CSS Classes and Static Resources
    if css_classes or static_resources:
        resources_page = {
            "id": str(uuid.uuid4()),
            "name": "🎨 Styles & Assets",
            "shapes": []
        }
        
        y_pos = 50
        
        if css_classes:
            resources_page["shapes"].append({
                "id": str(uuid.uuid4()),
                "type": "text",
                "x": 50,
                "y": y_pos,
                "width": 800,
                "height": 30,
                "content": f"CSS Classes ({len(css_classes)} total)",
                "font-size": 20,
                "font-weight": "bold",
                "fill": "#FF5722"
            })
            
            y_pos += 50
            # Show CSS classes in a grid
            x_pos = 80
            col = 0
            for css_class in sorted(list(css_classes))[:MAX_CSS_CLASSES_TO_SHOW]:
                resources_page["shapes"].append({
                    "id": str(uuid.uuid4()),
                    "type": "rect",
                    "x": x_pos + (col * 180),
                    "y": y_pos,
                    "width": 160,
                    "height": 35,
                    "rx": 6,
                    "fill": "#FFCCBC",
                    "stroke": "#FF5722",
                    "stroke-width": 1
                })
                resources_page["shapes"].append({
                    "id": str(uuid.uuid4()),
                    "type": "text",
                    "x": x_pos + 10 + (col * 180),
                    "y": y_pos + 22,
                    "width": 140,
                    "height": 20,
                    "content": f".{css_class}"[:18],
                    "font-size": 12,
                    "fill": "#BF360C"
                })
                
                col += 1
                if col >= 5:
                    col = 0
                    y_pos += 45
        
        if static_resources:
            y_pos += 80
            resources_page["shapes"].append({
                "id": str(uuid.uuid4()),
                "type": "text",
                "x": 50,
                "y": y_pos,
                "width": 800,
                "height": 30,
                "content": f"Static Resources: {len(static_resources.get('css', []))} CSS, {len(static_resources.get('js', []))} JS",
                "font-size": 18,
                "font-weight": "bold",
                "fill": "#607D8B"
            })
            
            y_pos += 50
            for resource_type, files in static_resources.items():
                for file in files[:10]:
                    resources_page["shapes"].append({
                        "id": str(uuid.uuid4()),
                        "type": "rect",
                        "x": 80,
                        "y": y_pos,
                        "width": 600,
                        "height": 30,
                        "rx": 5,
                        "fill": "#CFD8DC",
                        "stroke": "#607D8B",
                        "stroke-width": 1
                    })
                    resources_page["shapes"].append({
                        "id": str(uuid.uuid4()),
                        "type": "text",
                        "x": 95,
                        "y": y_pos + 20,
                        "width": 570,
                        "height": 20,
                        "content": f"{resource_type.upper()}: {file}",
                        "font-size": 12,
                        "fill": "#37474F"
                    })
                    y_pos += 35
        
        pages.append(resources_page)
    
    # Penpot File Format
    penpot_data = {
        "type": "penpot/file",
        "version": 2,
        "id": project_id,
        "name": f"{project_name}.penpot",
        "pages": pages
    }
    
    # Als ZIP speichern (.penpot = ZIP)
    project_filename = f"{project_name}.penpot"
    with zipfile.ZipFile(project_filename, 'w', zipfile.ZIP_DEFLATED) as zf:
        zf.writestr('data.json', json.dumps(penpot_data, indent=2))
        zf.writestr('version.json', json.dumps({"schema-version": 2}))
    
    return project_filename


def export_statistics(controllers: Dict, templates: Dict, entities: Optional[Dict] = None, 
                      css_classes: Optional[set] = None, static_resources: Optional[Dict] = None,
                      output_file: str = "project-stats.json") -> None:
    """
    Export project statistics to JSON file.
    
    Args:
        controllers: Dictionary of controllers
        templates: Dictionary of templates
        entities: Optional dictionary of entities
        css_classes: Optional set of CSS classes
        static_resources: Optional dictionary of static resources
        output_file: Output file path
    """
    stats = {
        "controllers": {
            "count": len(controllers),
            "total_endpoints": sum(len(urls) for urls in controllers.values()),
            "files": list(controllers.keys())
        },
        "templates": {
            "count": len(templates),
            "total_elements": sum(len(elements) for elements in templates.values()),
            "files": list(templates.keys())
        }
    }
    
    if entities:
        stats["entities"] = {
            "count": len(entities),
            "total_fields": sum(len(fields) for fields in entities.values()),
            "classes": list(entities.keys())
        }
    
    if css_classes:
        stats["css_classes"] = {
            "count": len(css_classes),
            "classes": sorted(list(css_classes))
        }
    
    if static_resources:
        stats["static_resources"] = static_resources
    
    with open(output_file, 'w', encoding='utf-8') as f:
        json.dump(stats, f, indent=2)
    
    print(f"📊 Statistics exported to {output_file}")


def export_html(
    controllers: Dict[str, List[str]],
    templates: Dict[str, List[Tuple[str, str, Dict]]],
    entities: Optional[Dict[str, List[str]]] = None,
    css_classes: Optional[set] = None,
    static_resources: Optional[Dict[str, List[str]]] = None,
    output_file: str = 'project-analysis.html'
):
    """
    Export project analysis as an HTML report.
    
    Args:
        controllers: Dictionary of controllers with their endpoint paths
        templates: Dictionary of templates with their elements (tag, label, attrs tuples)
        entities: Optional dictionary of entities
        css_classes: Optional set of CSS classes
        static_resources: Optional dictionary of static resources
        output_file: Output HTML file path
    """
    from datetime import datetime
    
    html = []
    html.append('<!DOCTYPE html>')
    html.append('<html lang="en">')
    html.append('<head>')
    html.append('    <meta charset="UTF-8">')
    html.append('    <meta name="viewport" content="width=device-width, initial-scale=1.0">')
    html.append('    <title>Spring Boot Project Analysis</title>')
    html.append('    <style>')
    html.append('        body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Oxygen, Ubuntu, Cantarell, sans-serif; max-width: 1200px; margin: 0 auto; padding: 20px; line-height: 1.6; background: #f5f5f5; }')
    html.append('        h1 { color: #2c3e50; border-bottom: 3px solid #3498db; padding-bottom: 10px; }')
    html.append('        h2 { color: #34495e; margin-top: 30px; border-bottom: 2px solid #95a5a6; padding-bottom: 5px; }')
    html.append('        h3 { color: #7f8c8d; }')
    html.append('        .summary { background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); margin: 20px 0; }')
    html.append('        .summary-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 15px; }')
    html.append('        .summary-item { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 15px; border-radius: 6px; text-align: center; }')
    html.append('        .summary-item.pink { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }')
    html.append('        .summary-item.blue { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }')
    html.append('        .summary-item.orange { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }')
    html.append('        .summary-item.purple { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); }')
    html.append('        .summary-label { font-size: 14px; opacity: 0.9; }')
    html.append('        .summary-value { font-size: 32px; font-weight: bold; margin: 5px 0; }')
    html.append('        .section { background: #fff; margin: 15px 0; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }')
    html.append('        table { width: 100%; border-collapse: collapse; margin: 15px 0; }')
    html.append('        th { background: #34495e; color: white; padding: 12px; text-align: left; }')
    html.append('        td { padding: 10px; border-bottom: 1px solid #ecf0f1; }')
    html.append('        tr:hover { background: #f8f9fa; }')
    html.append('        code { background: #ecf0f1; padding: 2px 6px; border-radius: 3px; font-family: "Courier New", monospace; }')
    html.append('        .badge { display: inline-block; padding: 4px 8px; border-radius: 3px; font-size: 12px; font-weight: bold; margin: 2px; }')
    html.append('        .badge-endpoint { background: #3498db; color: white; }')
    html.append('        .badge-element { background: #2ecc71; color: white; }')
    html.append('        .badge-field { background: #f39c12; color: white; }')
    html.append('        ul { list-style-type: none; padding-left: 0; }')
    html.append('        li:before { content: "→ "; color: #3498db; font-weight: bold; }')
    html.append('        .timestamp { color: #7f8c8d; font-size: 14px; text-align: right; margin-top: 30px; }')
    html.append('    </style>')
    html.append('</head>')
    html.append('<body>')
    
    # Title
    html.append('    <h1>🚀 Project Architecture Analysis</h1>')
    
    # Summary
    total_endpoints = sum(len(urls) for urls in controllers.values())
    total_elements = sum(len(elements) for elements in templates.values())
    
    html.append('    <div class="summary">')
    html.append('        <h2>📊 Summary</h2>')
    html.append('        <div class="summary-grid">')
    html.append(f'            <div class="summary-item"><div class="summary-label">Controllers</div><div class="summary-value">{len(controllers)}</div></div>')
    html.append(f'            <div class="summary-item pink"><div class="summary-label">Endpoints</div><div class="summary-value">{total_endpoints}</div></div>')
    html.append(f'            <div class="summary-item blue"><div class="summary-label">Templates</div><div class="summary-value">{len(templates)}</div></div>')
    
    if entities:
        total_fields = sum(len(fields) for fields in entities.values())
        html.append(f'            <div class="summary-item orange"><div class="summary-label">Entities</div><div class="summary-value">{len(entities)}</div></div>')
        html.append(f'            <div class="summary-item purple"><div class="summary-label">Entity Fields</div><div class="summary-value">{total_fields}</div></div>')
    
    html.append('        </div>')
    html.append('    </div>')
    
    # Controllers
    html.append('    <h2>🎮 Controllers</h2>')
    for ctrl_name, endpoints in sorted(controllers.items()):
        html.append('    <div class="section">')
        html.append(f'        <h3>{ctrl_name}</h3>')
        html.append(f'        <p><strong>Endpoints:</strong> {len(endpoints)}</p>')
        html.append('        <ul>')
        for path in endpoints:
            html.append(f'            <li><code>{path}</code></li>')
        html.append('        </ul>')
        html.append('    </div>')
    
    # Templates
    html.append('    <h2>🎨 Templates</h2>')
    for template_name, elements in sorted(templates.items()):
        html.append('    <div class="section">')
        html.append(f'        <h3>{template_name}</h3>')
        html.append(f'        <p><strong>Elements:</strong> {len(elements)}</p>')
        if elements:
            element_summary = {}
            for tag, label, attrs in elements:
                element_summary[tag] = element_summary.get(tag, 0) + 1
            html.append('        <p>')
            for tag, count in sorted(element_summary.items()):
                html.append(f'<span class="badge badge-element">{tag}: {count}</span> ')
            html.append('</p>')
        html.append('    </div>')
    
    # Entities
    if entities:
        html.append('    <h2>📦 Entities</h2>')
        for entity_name, fields in sorted(entities.items()):
            html.append('    <div class="section">')
            html.append(f'        <h3>{entity_name}</h3>')
            html.append('        <p><strong>Fields:</strong></p>')
            html.append('        <p>')
            for field in fields:
                html.append(f'<span class="badge badge-field">{field}</span> ')
            html.append('</p>')
            html.append('    </div>')
    
    # CSS Classes
    if css_classes:
        html.append('    <h2>🎨 CSS Classes</h2>')
        html.append('    <div class="section">')
        html.append(f'        <p><strong>Total:</strong> {len(css_classes)} unique CSS classes</p>')
        html.append('        <p>')
        for css_class in sorted(list(css_classes))[:50]:  # Show first 50
            html.append(f'<code>{css_class}</code> ')
        if len(css_classes) > 50:
            html.append(f'<em>... and {len(css_classes) - 50} more</em>')
        html.append('</p>')
        html.append('    </div>')
    
    # Static Resources
    if static_resources:
        html.append('    <h2>📁 Static Resources</h2>')
        html.append('    <div class="section">')
        if 'css' in static_resources and static_resources['css']:
            html.append('        <h3>CSS Files</h3>')
            html.append('        <ul>')
            for css_file in static_resources['css']:
                html.append(f'            <li><code>{css_file}</code></li>')
            html.append('        </ul>')
        if 'js' in static_resources and static_resources['js']:
            html.append('        <h3>JavaScript Files</h3>')
            html.append('        <ul>')
            for js_file in static_resources['js']:
                html.append(f'            <li><code>{js_file}</code></li>')
            html.append('        </ul>')
        html.append('    </div>')
    
    # Footer
    timestamp = datetime.now().strftime('%Y-%m-%d %H:%M:%S')
    html.append(f'    <div class="timestamp">Generated on: {timestamp}</div>')
    
    html.append('</body>')
    html.append('</html>')
    
    # Write to file
    with open(output_file, 'w', encoding='utf-8') as f:
        f.write('\n'.join(html))
    
    print(f"📄 HTML report exported to {output_file}")


def load_config(path: str = '.') -> Dict:
    """
    Load configuration from penpot-config.yaml if it exists.
    
    Args:
        path: Either a directory (looks for penpot-config.yaml inside) or a direct path to a YAML file
    
    Returns:
        Dictionary with configuration settings, or empty dict if no config file
    """
    path_obj = Path(path)
    
    # If path is a file, use it directly
    if path_obj.is_file():
        config_path = path_obj
    # If path is a directory, look for penpot-config.yaml inside
    else:
        config_path = path_obj / 'penpot-config.yaml'
    
    if not config_path.exists():
        return {}
    
    if not YAML_AVAILABLE:
        print("⚠️  Warning: penpot-config.yaml found but PyYAML not available. Install with: pip install pyyaml")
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
        description='Generate Penpot design files from Spring Boot projects',
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
  %(prog)s                                    # Basic usage
  %(prog)s --output my-project.penpot         # Custom output name
  %(prog)s --include-entities --verbose       # Include entities with verbose output
  %(prog)s --export-stats --stats-file stats.json  # Export statistics
        """
    )
    
    parser.add_argument('--output', '-o', 
                       help='Output Penpot file name (default: <project-name>.penpot)')
    parser.add_argument('--include-entities', '-e', action='store_true',
                       help='Include entity/model classes in the visualization')
    parser.add_argument('--include-css', '-c', action='store_true',
                       help='Include CSS classes and static resources')
    parser.add_argument('--export-stats', '-s', action='store_true',
                       help='Export project statistics to JSON')
    parser.add_argument('--export-html', action='store_true',
                       help='Export analysis as HTML report')
    parser.add_argument('--html-file', default='project-analysis.html',
                       help='HTML output file (default: project-analysis.html)')
    parser.add_argument('--stats-file', default='project-stats.json',
                       help='Statistics output file (default: project-stats.json)')
    parser.add_argument('--verbose', '-v', action='store_true',
                       help='Verbose output')
    parser.add_argument('--root', '-r', default='.',
                       help='Project root directory (default: current directory)')
    parser.add_argument('--config', 
                       help='Path to configuration YAML file (default: penpot-config.yaml in project root)')
    
    args = parser.parse_args()
    
    # Load configuration from YAML file
    config_root = args.config if hasattr(args, 'config') and args.config else args.root
    config = load_config(config_root)
    
    # Apply configuration defaults (command-line args override config file)
    if config:
        # Apply feature defaults from config (before we check verbose mode)
        features = config.get('features', {})
        if not args.include_entities and features.get('include_entities', False):
            args.include_entities = True
        if not args.include_css and features.get('include_css', False):
            args.include_css = True
        if not args.export_stats and features.get('export_stats', False):
            args.export_stats = True
        if not args.export_html and features.get('export_html', False):
            args.export_html = True
        if not args.verbose and features.get('verbose', False):
            args.verbose = True
        
        # Now show config loaded message if verbose
        if args.verbose:
            if args.config:
                config_file_path = args.config
            else:
                config_file_path = str(Path(args.root).resolve() / 'penpot-config.yaml')
            print(f"📝 Loaded configuration from {config_file_path}")
        
        # Apply output defaults from config
        output_config = config.get('output', {})
        if args.output is None and 'default_name' in output_config:
            args.output = output_config['default_name']
        if args.html_file == 'project-analysis.html' and 'html_file' in output_config:
            args.html_file = output_config['html_file']
        if args.stats_file == 'project-stats.json' and 'stats_file' in output_config:
            args.stats_file = output_config['stats_file']
    
    # Parse project
    try:
        controllers, templates, css_classes = parse_project(args.root, args.verbose)
        
        entities = None
        static_resources = None
        
        if args.include_entities:
            entities = parse_entities(args.root, args.verbose)
        
        if args.include_css:
            static_resources = parse_static_resources(args.root, args.verbose)
        
        # Determine project name
        if args.output:
            project_name = args.output.replace('.penpot', '')
        else:
            project_name = Path.cwd().name
        
        # Create Penpot file
        filename = create_penpot_project(
            controllers, 
            templates, 
            entities if args.include_entities else None,
            css_classes if args.include_css else None,
            static_resources if args.include_css else None,
            project_name
        )
        
        print(f"\n🎉 {filename} ERSTELLT!")
        print(f"📊 {len(controllers)} Controller, {len(templates)} Templates", end="")
        if entities:
            print(f", {len(entities)} Entities", end="")
        print()
        print(f"🚀 Penpot: File → Open → {filename} öffnen")
        
        # Export statistics if requested
        if args.export_stats:
            export_statistics(
                controllers, 
                templates, 
                entities,
                css_classes if args.include_css else None,
                static_resources if args.include_css else None,
                args.stats_file
            )
        
        # Export HTML report if requested
        if args.export_html:
            export_html(
                controllers,
                templates,
                entities,
                css_classes if args.include_css else None,
                static_resources if args.include_css else None,
                args.html_file
            )
        
        print("\n✨ Vollständiges Projekt mit Seiten + Shapes!")
        
    except Exception as e:
        print(f"\n❌ Error: {e}", file=sys.stderr)
        if args.verbose:
            import traceback
            traceback.print_exc()
        sys.exit(1)



if __name__ == "__main__":
    main()
