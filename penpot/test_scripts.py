#!/usr/bin/env python3
"""
Simple test script for penpot.py and svg.py

This script validates that the Python scripts work correctly
by running them with various options and checking the output.
"""
import os
import sys
import subprocess
import json
from pathlib import Path

def run_command(cmd, description):
    """Run a command and check if it succeeds."""
    print(f"\n{'='*60}")
    print(f"Test: {description}")
    print(f"Command: {' '.join(cmd)}")
    print('='*60)
    
    result = subprocess.run(cmd, capture_output=True, text=True)
    
    if result.returncode == 0:
        print("✅ PASSED")
        if result.stdout:
            print(f"Output:\n{result.stdout[:200]}...")
        return True
    else:
        print("❌ FAILED")
        print(f"Error:\n{result.stderr}")
        return False

def test_help_commands():
    """Test that help commands work."""
    tests = [
        (['python3', 'penpot/penpot.py', '--help'], "penpot.py --help"),
        (['python3', 'penpot/svg.py', '--help'], "svg.py --help"),
    ]
    
    results = []
    for cmd, desc in tests:
        results.append(run_command(cmd, desc))
    
    return all(results)

def test_basic_execution():
    """Test basic script execution."""
    tests = [
        (['python3', 'penpot/penpot.py', '--output', 'test-output.penpot'], 
         "penpot.py basic execution"),
        (['python3', 'penpot/svg.py', '--output', 'test-output.zip'], 
         "svg.py basic execution"),
    ]
    
    results = []
    for cmd, desc in tests:
        results.append(run_command(cmd, desc))
    
    # Check if files were created
    if Path('test-output.penpot').exists():
        print("✅ test-output.penpot was created")
        Path('test-output.penpot').unlink()
    else:
        print("❌ test-output.penpot was NOT created")
        results.append(False)
    
    if Path('test-output.zip').exists():
        print("✅ test-output.zip was created")
        Path('test-output.zip').unlink()
    else:
        print("❌ test-output.zip was NOT created")
        results.append(False)
    
    return all(results)

def test_advanced_features():
    """Test advanced features."""
    cmd = [
        'python3', 'penpot/penpot.py',
        '--include-entities',
        '--include-css',
        '--export-stats',
        '--stats-file', 'test-stats.json',
        '--output', 'test-advanced.penpot',
        '--verbose'
    ]
    
    result = run_command(cmd, "penpot.py with all features")
    
    if not result:
        return False
    
    # Check if files were created
    checks = []
    
    if Path('test-advanced.penpot').exists():
        print("✅ test-advanced.penpot was created")
        Path('test-advanced.penpot').unlink()
        checks.append(True)
    else:
        print("❌ test-advanced.penpot was NOT created")
        checks.append(False)
    
    if Path('test-stats.json').exists():
        print("✅ test-stats.json was created")
        
        # Validate JSON structure
        try:
            with open('test-stats.json', 'r') as f:
                stats = json.load(f)
            
            required_keys = ['controllers', 'templates']
            if all(key in stats for key in required_keys):
                print("✅ Statistics JSON has correct structure")
                checks.append(True)
            else:
                print("❌ Statistics JSON missing required keys")
                checks.append(False)
            
            print(f"   - Controllers: {stats.get('controllers', {}).get('count', 0)}")
            print(f"   - Templates: {stats.get('templates', {}).get('count', 0)}")
            
        except json.JSONDecodeError as e:
            print(f"❌ Invalid JSON: {e}")
            checks.append(False)
        
        Path('test-stats.json').unlink()
    else:
        print("❌ test-stats.json was NOT created")
        checks.append(False)
    
    return all(checks)

def main():
    """Run all tests."""
    print("="*60)
    print("Python Script Test Suite")
    print("="*60)
    
    # Change to repository root (parent of penpot directory)
    script_dir = Path(__file__).parent.parent
    os.chdir(script_dir)
    print(f"Working directory: {Path.cwd()}")
    
    tests = [
        ("Help Commands", test_help_commands),
        ("Basic Execution", test_basic_execution),
        ("Advanced Features", test_advanced_features),
    ]
    
    results = []
    for name, test_func in tests:
        print(f"\n{'#'*60}")
        print(f"# Test Suite: {name}")
        print(f"{'#'*60}")
        results.append(test_func())
    
    # Summary
    print(f"\n{'='*60}")
    print("TEST SUMMARY")
    print('='*60)
    
    for (name, _), result in zip(tests, results):
        status = "✅ PASSED" if result else "❌ FAILED"
        print(f"{name}: {status}")
    
    print('='*60)
    
    if all(results):
        print("\n🎉 All tests passed!")
        return 0
    else:
        print("\n❌ Some tests failed")
        return 1

if __name__ == "__main__":
    sys.exit(main())
