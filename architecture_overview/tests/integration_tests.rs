use std::fs;
use std::path::Path;
use std::process::Command;

// Version constant to avoid hardcoding in multiple places
const EXPECTED_VERSION: &str = "0.2.0";

#[test]
fn test_architecture_overview_help() {
    let output = Command::new("cargo")
        .args(["run", "--bin", "architecture_overview", "--", "--help"])
        .output()
        .expect("Failed to execute command");

    assert!(output.status.success());
    let stdout = String::from_utf8_lossy(&output.stdout);
    assert!(stdout.contains("Spring Web Architecture Analyzer"));
    assert!(stdout.contains("--java-path"));
    assert!(stdout.contains("--html-path"));
    assert!(stdout.contains("--output"));
    assert!(stdout.contains("--format"));
}

#[test]
fn test_architecture_overview_version() {
    let output = Command::new("cargo")
        .args(["run", "--bin", "architecture_overview", "--", "--version"])
        .output()
        .expect("Failed to execute command");

    assert!(output.status.success());
    let stdout = String::from_utf8_lossy(&output.stdout);
    assert!(stdout.contains(EXPECTED_VERSION));
}

#[test]
fn test_compare_help() {
    let output = Command::new("cargo")
        .args(["run", "--bin", "compare", "--", "--help"])
        .output()
        .expect("Failed to execute command");

    assert!(output.status.success());
    let stdout = String::from_utf8_lossy(&output.stdout);
    assert!(stdout.contains("Compare two architecture statistics files"));
}

#[test]
fn test_compare_version() {
    let output = Command::new("cargo")
        .args(["run", "--bin", "compare", "--", "--version"])
        .output()
        .expect("Failed to execute command");

    assert!(output.status.success());
    let stdout = String::from_utf8_lossy(&output.stdout);
    assert!(stdout.contains(EXPECTED_VERSION));
}

#[test]
fn test_architecture_analysis_with_test_data() {
    // Create a temporary directory with test Java and HTML files
    let temp_dir = tempfile::tempdir().expect("Failed to create temp dir");
    let java_dir = temp_dir.path().join("java");
    let html_dir = temp_dir.path().join("html");
    
    fs::create_dir_all(&java_dir).expect("Failed to create java dir");
    fs::create_dir_all(&html_dir).expect("Failed to create html dir");

    // Create a simple test controller
    let controller_content = r#"
package com.example;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/test")
public class TestController {
    
    @GetMapping("/hello")
    public String hello() {
        return "hello";
    }
}
"#;
    
    fs::write(java_dir.join("TestController.java"), controller_content)
        .expect("Failed to write controller");

    // Create a simple HTML template
    let html_content = r#"
<!DOCTYPE html>
<html>
<head><title>Test</title></head>
<body>
    <a href="/test/hello">Hello</a>
</body>
</html>
"#;
    
    fs::write(html_dir.join("index.html"), html_content)
        .expect("Failed to write HTML");

    // Run the analyzer
    let output_path = temp_dir.path().join("test-output");
    let output = Command::new("cargo")
        .args([
            "run",
            "--bin",
            "architecture_overview",
            "--",
            "--java-path",
            java_dir.to_str().unwrap(),
            "--html-path",
            html_dir.to_str().unwrap(),
            "--output",
            output_path.to_str().unwrap(),
            "--format",
            "all",
            "--export-stats",
            "--stats-file",
            temp_dir.path().join("stats.json").to_str().unwrap(),
        ])
        .output()
        .expect("Failed to execute command");

    assert!(output.status.success(), "Command failed: {}", String::from_utf8_lossy(&output.stderr));

    // Check that all output files were created
    let puml_file = format!("{}.puml", output_path.display());
    let json_file = format!("{}.json", output_path.display());
    let md_file = format!("{}.md", output_path.display());
    let stats_file = temp_dir.path().join("stats.json");

    assert!(Path::new(&puml_file).exists(), "PlantUML file not created");
    assert!(Path::new(&json_file).exists(), "JSON file not created");
    assert!(Path::new(&md_file).exists(), "Markdown file not created");
    assert!(stats_file.exists(), "Stats file not created");

    // Verify PlantUML content
    let puml_content = fs::read_to_string(&puml_file).expect("Failed to read PlantUML file");
    assert!(puml_content.contains("@startuml"));
    assert!(puml_content.contains("@enduml"));

    // Verify JSON content
    let json_content = fs::read_to_string(&json_file).expect("Failed to read JSON file");
    assert!(json_content.contains("\"controllers\""));
    assert!(json_content.contains("\"summary\""));

    // Verify Markdown content
    let md_content = fs::read_to_string(&md_file).expect("Failed to read Markdown file");
    assert!(md_content.contains("# Spring Boot Architecture Analysis"));
    assert!(md_content.contains("## Summary"));

    // Verify stats file
    let stats_content = fs::read_to_string(&stats_file).expect("Failed to read stats file");
    assert!(stats_content.contains("\"total_controllers\""));
}

#[test]
fn test_comparison_workflow() {
    // Create temporary directory for test files
    let temp_dir = tempfile::tempdir().expect("Failed to create temp dir");
    
    // Create two simple statistics files
    let before_stats = r#"{
  "controllers": [
    {
      "file": "UserController.java",
      "class_name": "UserController",
      "base_mapping": "/users",
      "methods_count": 2,
      "endpoints": [
        {
          "path": "/users",
          "http_method": "GET",
          "view": "user-list",
          "response_body": false,
          "services_used": []
        }
      ]
    }
  ],
  "html_files": [],
  "services": [],
  "summary": {
    "total_controllers": 1,
    "total_endpoints": 1,
    "total_html_files": 0,
    "total_services": 0,
    "total_links": 0
  }
}"#;

    let after_stats = r#"{
  "controllers": [
    {
      "file": "UserController.java",
      "class_name": "UserController",
      "base_mapping": "/users",
      "methods_count": 3,
      "endpoints": [
        {
          "path": "/users",
          "http_method": "GET",
          "view": "user-list",
          "response_body": false,
          "services_used": []
        },
        {
          "path": "/users",
          "http_method": "POST",
          "view": null,
          "response_body": true,
          "services_used": []
        }
      ]
    }
  ],
  "html_files": [],
  "services": [],
  "summary": {
    "total_controllers": 1,
    "total_endpoints": 2,
    "total_html_files": 0,
    "total_services": 0,
    "total_links": 0
  }
}"#;

    let before_file = temp_dir.path().join("before.json");
    let after_file = temp_dir.path().join("after.json");
    let output_file = temp_dir.path().join("comparison.md");

    fs::write(&before_file, before_stats).expect("Failed to write before stats");
    fs::write(&after_file, after_stats).expect("Failed to write after stats");

    // Run the comparison
    let output = Command::new("cargo")
        .args([
            "run",
            "--bin",
            "compare",
            "--",
            before_file.to_str().unwrap(),
            after_file.to_str().unwrap(),
            "--output",
            output_file.to_str().unwrap(),
        ])
        .output()
        .expect("Failed to execute command");

    assert!(output.status.success(), "Comparison command failed: {}", String::from_utf8_lossy(&output.stderr));
    assert!(output_file.exists(), "Comparison report not created");

    // Verify comparison content
    let comparison_content = fs::read_to_string(&output_file).expect("Failed to read comparison file");
    assert!(comparison_content.contains("# Architecture Comparison Report"));
    assert!(comparison_content.contains("## Summary Changes"));
    assert!(comparison_content.contains("Endpoints"));
}

#[test]
fn test_empty_directory_analysis() {
    let temp_dir = tempfile::tempdir().expect("Failed to create temp dir");
    let java_dir = temp_dir.path().join("empty_java");
    let html_dir = temp_dir.path().join("empty_html");
    
    fs::create_dir_all(&java_dir).expect("Failed to create java dir");
    fs::create_dir_all(&html_dir).expect("Failed to create html dir");

    let output_path = temp_dir.path().join("empty-output");
    let output = Command::new("cargo")
        .args([
            "run",
            "--bin",
            "architecture_overview",
            "--",
            "--java-path",
            java_dir.to_str().unwrap(),
            "--html-path",
            html_dir.to_str().unwrap(),
            "--output",
            output_path.to_str().unwrap(),
            "--format",
            "json",
        ])
        .output()
        .expect("Failed to execute command");

    assert!(output.status.success());

    let json_file = format!("{}.json", output_path.display());
    assert!(Path::new(&json_file).exists());

    let json_content = fs::read_to_string(&json_file).expect("Failed to read JSON");
    assert!(json_content.contains("\"total_controllers\": 0"));
}
