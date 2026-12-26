use anyhow::{Context, Result};
use clap::Parser;
use serde::{Deserialize, Serialize};
use std::collections::HashSet;
use std::fs;

/// Compare two architecture statistics files and generate a report
#[derive(Parser, Debug)]
#[command(author, version, about, long_about = None)]
struct Args {
    /// Path to the first (before) statistics file
    before: String,

    /// Path to the second (after) statistics file
    after: String,

    /// Output file path for the comparison report
    #[arg(short = 'o', long, default_value = "comparison.md")]
    output: String,

    /// Output format
    #[arg(short = 'f', long, value_enum, default_value = "markdown")]
    format: OutputFormat,
}

#[derive(Debug, Clone, clap::ValueEnum)]
enum OutputFormat {
    /// Markdown format
    Markdown,
    /// JSON format
    Json,
}

#[derive(Debug, Serialize, Deserialize)]
struct Statistics {
    controllers: Vec<ControllerStats>,
    html_files: Vec<HtmlFileStats>,
    services: Vec<ServiceStats>,
    summary: Summary,
}

#[derive(Debug, Serialize, Deserialize)]
struct ControllerStats {
    file: String,
    class_name: String,
    base_mapping: Option<String>,
    methods_count: usize,
    endpoints: Vec<EndpointInfo>,
}

#[derive(Debug, Serialize, Deserialize)]
struct EndpointInfo {
    path: String,
    http_method: String,
    view: Option<String>,
    response_body: bool,
    services_used: Vec<String>,
}

#[derive(Debug, Serialize, Deserialize)]
struct HtmlFileStats {
    file: String,
    targets: Vec<String>,
}

#[derive(Debug, Serialize, Deserialize)]
struct ServiceStats {
    name: String,
    used_by: Vec<String>,
}

#[derive(Debug, Serialize, Deserialize)]
struct Summary {
    total_controllers: usize,
    total_endpoints: usize,
    total_html_files: usize,
    total_services: usize,
    total_links: usize,
}

#[derive(Debug, Serialize)]
struct Comparison {
    summary: SummaryComparison,
    controllers: ControllerComparison,
    endpoints: EndpointComparison,
    html_files: HtmlFileComparison,
    services: ServiceComparison,
}

#[derive(Debug, Serialize)]
struct SummaryComparison {
    before: Summary,
    after: Summary,
    changes: SummaryChanges,
}

#[derive(Debug, Serialize)]
struct SummaryChanges {
    controllers: i32,
    endpoints: i32,
    html_files: i32,
    services: i32,
    links: i32,
}

#[derive(Debug, Serialize)]
struct ControllerComparison {
    added: Vec<String>,
    removed: Vec<String>,
    modified: Vec<String>,
}

#[derive(Debug, Serialize)]
struct EndpointComparison {
    added: Vec<String>,
    removed: Vec<String>,
}

#[derive(Debug, Serialize)]
struct HtmlFileComparison {
    added: Vec<String>,
    removed: Vec<String>,
}

#[derive(Debug, Serialize)]
struct ServiceComparison {
    added: Vec<String>,
    removed: Vec<String>,
}

fn load_statistics(path: &str) -> Result<Statistics> {
    let content = fs::read_to_string(path)
        .with_context(|| format!("Failed to read statistics file: {}", path))?;
    let stats: Statistics = serde_json::from_str(&content)
        .with_context(|| format!("Failed to parse statistics file: {}", path))?;
    Ok(stats)
}

fn compare_statistics(before: &Statistics, after: &Statistics) -> Comparison {
    // Summary comparison
    let summary = SummaryComparison {
        before: Summary {
            total_controllers: before.summary.total_controllers,
            total_endpoints: before.summary.total_endpoints,
            total_html_files: before.summary.total_html_files,
            total_services: before.summary.total_services,
            total_links: before.summary.total_links,
        },
        after: Summary {
            total_controllers: after.summary.total_controllers,
            total_endpoints: after.summary.total_endpoints,
            total_html_files: after.summary.total_html_files,
            total_services: after.summary.total_services,
            total_links: after.summary.total_links,
        },
        changes: SummaryChanges {
            controllers: after.summary.total_controllers as i32 - before.summary.total_controllers as i32,
            endpoints: after.summary.total_endpoints as i32 - before.summary.total_endpoints as i32,
            html_files: after.summary.total_html_files as i32 - before.summary.total_html_files as i32,
            services: after.summary.total_services as i32 - before.summary.total_services as i32,
            links: after.summary.total_links as i32 - before.summary.total_links as i32,
        },
    };

    // Controller comparison
    let before_controllers: HashSet<String> = before.controllers.iter()
        .map(|c| c.class_name.clone())
        .collect();
    let after_controllers: HashSet<String> = after.controllers.iter()
        .map(|c| c.class_name.clone())
        .collect();

    let added_controllers: Vec<String> = after_controllers.difference(&before_controllers)
        .cloned()
        .collect();
    let removed_controllers: Vec<String> = before_controllers.difference(&after_controllers)
        .cloned()
        .collect();

    // Find modified controllers (same name but different endpoints)
    let mut modified_controllers = Vec::new();
    for ctrl_before in &before.controllers {
        if let Some(ctrl_after) = after.controllers.iter().find(|c| c.class_name == ctrl_before.class_name) {
            if ctrl_before.methods_count != ctrl_after.methods_count ||
               ctrl_before.endpoints.len() != ctrl_after.endpoints.len() {
                modified_controllers.push(ctrl_before.class_name.clone());
            }
        }
    }

    let controllers = ControllerComparison {
        added: added_controllers,
        removed: removed_controllers,
        modified: modified_controllers,
    };

    // Endpoint comparison
    let before_endpoints: HashSet<String> = before.controllers.iter()
        .flat_map(|c| c.endpoints.iter())
        .map(|e| format!("{} {}", e.http_method, e.path))
        .collect();
    let after_endpoints: HashSet<String> = after.controllers.iter()
        .flat_map(|c| c.endpoints.iter())
        .map(|e| format!("{} {}", e.http_method, e.path))
        .collect();

    let endpoints = EndpointComparison {
        added: after_endpoints.difference(&before_endpoints).cloned().collect(),
        removed: before_endpoints.difference(&after_endpoints).cloned().collect(),
    };

    // HTML file comparison
    let before_html: HashSet<String> = before.html_files.iter()
        .map(|h| h.file.clone())
        .collect();
    let after_html: HashSet<String> = after.html_files.iter()
        .map(|h| h.file.clone())
        .collect();

    let html_files = HtmlFileComparison {
        added: after_html.difference(&before_html).cloned().collect(),
        removed: before_html.difference(&after_html).cloned().collect(),
    };

    // Service comparison
    let before_services: HashSet<String> = before.services.iter()
        .map(|s| s.name.clone())
        .collect();
    let after_services: HashSet<String> = after.services.iter()
        .map(|s| s.name.clone())
        .collect();

    let services = ServiceComparison {
        added: after_services.difference(&before_services).cloned().collect(),
        removed: before_services.difference(&after_services).cloned().collect(),
    };

    Comparison {
        summary,
        controllers,
        endpoints,
        html_files,
        services,
    }
}

fn format_change(value: i32) -> String {
    if value > 0 {
        format!("+{}", value)
    } else if value < 0 {
        format!("{}", value)
    } else {
        "0".to_string()
    }
}

fn write_markdown(comparison: &Comparison, output_path: &str) -> Result<()> {
    let mut content = String::new();

    content.push_str("# Architecture Comparison Report\n\n");
    content.push_str("## Summary Changes\n\n");
    content.push_str("| Metric | Before | After | Change |\n");
    content.push_str("|--------|--------|-------|--------|\n");
    content.push_str(&format!(
        "| Controllers | {} | {} | {} |\n",
        comparison.summary.before.total_controllers,
        comparison.summary.after.total_controllers,
        format_change(comparison.summary.changes.controllers)
    ));
    content.push_str(&format!(
        "| Endpoints | {} | {} | {} |\n",
        comparison.summary.before.total_endpoints,
        comparison.summary.after.total_endpoints,
        format_change(comparison.summary.changes.endpoints)
    ));
    content.push_str(&format!(
        "| HTML Files | {} | {} | {} |\n",
        comparison.summary.before.total_html_files,
        comparison.summary.after.total_html_files,
        format_change(comparison.summary.changes.html_files)
    ));
    content.push_str(&format!(
        "| Services | {} | {} | {} |\n",
        comparison.summary.before.total_services,
        comparison.summary.after.total_services,
        format_change(comparison.summary.changes.services)
    ));
    content.push_str(&format!(
        "| HTML Links | {} | {} | {} |\n",
        comparison.summary.before.total_links,
        comparison.summary.after.total_links,
        format_change(comparison.summary.changes.links)
    ));
    content.push('\n');

    // Controllers
    if !comparison.controllers.added.is_empty() || !comparison.controllers.removed.is_empty() || !comparison.controllers.modified.is_empty() {
        content.push_str("## Controller Changes\n\n");

        if !comparison.controllers.added.is_empty() {
            content.push_str("### ✅ Added Controllers\n\n");
            for controller in &comparison.controllers.added {
                content.push_str(&format!("- {}\n", controller));
            }
            content.push('\n');
        }

        if !comparison.controllers.removed.is_empty() {
            content.push_str("### ❌ Removed Controllers\n\n");
            for controller in &comparison.controllers.removed {
                content.push_str(&format!("- {}\n", controller));
            }
            content.push('\n');
        }

        if !comparison.controllers.modified.is_empty() {
            content.push_str("### 🔄 Modified Controllers\n\n");
            for controller in &comparison.controllers.modified {
                content.push_str(&format!("- {}\n", controller));
            }
            content.push('\n');
        }
    }

    // Endpoints
    if !comparison.endpoints.added.is_empty() || !comparison.endpoints.removed.is_empty() {
        content.push_str("## Endpoint Changes\n\n");

        if !comparison.endpoints.added.is_empty() {
            content.push_str("### ✅ Added Endpoints\n\n");
            for endpoint in &comparison.endpoints.added {
                content.push_str(&format!("- `{}`\n", endpoint));
            }
            content.push('\n');
        }

        if !comparison.endpoints.removed.is_empty() {
            content.push_str("### ❌ Removed Endpoints\n\n");
            for endpoint in &comparison.endpoints.removed {
                content.push_str(&format!("- `{}`\n", endpoint));
            }
            content.push('\n');
        }
    }

    // HTML Files
    if !comparison.html_files.added.is_empty() || !comparison.html_files.removed.is_empty() {
        content.push_str("## HTML Template Changes\n\n");

        if !comparison.html_files.added.is_empty() {
            content.push_str("### ✅ Added Templates\n\n");
            for file in &comparison.html_files.added {
                content.push_str(&format!("- {}\n", file));
            }
            content.push('\n');
        }

        if !comparison.html_files.removed.is_empty() {
            content.push_str("### ❌ Removed Templates\n\n");
            for file in &comparison.html_files.removed {
                content.push_str(&format!("- {}\n", file));
            }
            content.push('\n');
        }
    }

    // Services
    if !comparison.services.added.is_empty() || !comparison.services.removed.is_empty() {
        content.push_str("## Service Changes\n\n");

        if !comparison.services.added.is_empty() {
            content.push_str("### ✅ Added Services\n\n");
            for service in &comparison.services.added {
                content.push_str(&format!("- {}\n", service));
            }
            content.push('\n');
        }

        if !comparison.services.removed.is_empty() {
            content.push_str("### ❌ Removed Services\n\n");
            for service in &comparison.services.removed {
                content.push_str(&format!("- {}\n", service));
            }
            content.push('\n');
        }
    }

    // Conclusion
    content.push_str("## Conclusion\n\n");
    let total_changes = comparison.summary.changes.controllers.abs() +
                       comparison.summary.changes.endpoints.abs() +
                       comparison.summary.changes.html_files.abs() +
                       comparison.summary.changes.services.abs();

    if total_changes == 0 {
        content.push_str("No significant changes detected in the architecture.\n");
    } else {
        content.push_str(&format!("Total architectural changes: {}\n", total_changes));
    }

    fs::write(output_path, content)
        .with_context(|| format!("Failed to write comparison report to {}", output_path))?;

    println!("Comparison report written to: {}", output_path);
    Ok(())
}

fn write_json(comparison: &Comparison, output_path: &str) -> Result<()> {
    let json = serde_json::to_string_pretty(comparison)
        .context("Failed to serialize comparison to JSON")?;
    fs::write(output_path, json)
        .with_context(|| format!("Failed to write JSON to {}", output_path))?;
    println!("Comparison JSON written to: {}", output_path);
    Ok(())
}

fn main() -> Result<()> {
    let args = Args::parse();

    println!("Loading statistics...");
    let before = load_statistics(&args.before)
        .context("Failed to load 'before' statistics")?;
    let after = load_statistics(&args.after)
        .context("Failed to load 'after' statistics")?;

    println!("Comparing statistics...");
    let comparison = compare_statistics(&before, &after);

    println!("Summary:");
    println!("  Controllers: {} → {} ({})",
        comparison.summary.before.total_controllers,
        comparison.summary.after.total_controllers,
        format_change(comparison.summary.changes.controllers)
    );
    println!("  Endpoints: {} → {} ({})",
        comparison.summary.before.total_endpoints,
        comparison.summary.after.total_endpoints,
        format_change(comparison.summary.changes.endpoints)
    );
    println!("  HTML Files: {} → {} ({})",
        comparison.summary.before.total_html_files,
        comparison.summary.after.total_html_files,
        format_change(comparison.summary.changes.html_files)
    );

    match args.format {
        OutputFormat::Markdown => write_markdown(&comparison, &args.output)?,
        OutputFormat::Json => write_json(&comparison, &args.output)?,
    }

    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    fn create_test_statistics(controllers: usize, endpoints: usize, html: usize, services: usize) -> Statistics {
        Statistics {
            controllers: vec![],
            html_files: vec![],
            services: vec![],
            summary: Summary {
                total_controllers: controllers,
                total_endpoints: endpoints,
                total_html_files: html,
                total_services: services,
                total_links: 0,
            },
        }
    }

    #[test]
    fn test_format_change_positive() {
        assert_eq!(format_change(5), "+5");
        assert_eq!(format_change(1), "+1");
    }

    #[test]
    fn test_format_change_negative() {
        assert_eq!(format_change(-3), "-3");
        assert_eq!(format_change(-10), "-10");
    }

    #[test]
    fn test_format_change_zero() {
        assert_eq!(format_change(0), "0");
    }

    #[test]
    fn test_compare_statistics_no_changes() {
        let before = create_test_statistics(5, 10, 3, 2);
        let after = create_test_statistics(5, 10, 3, 2);
        
        let comparison = compare_statistics(&before, &after);
        
        assert_eq!(comparison.summary.changes.controllers, 0);
        assert_eq!(comparison.summary.changes.endpoints, 0);
        assert_eq!(comparison.summary.changes.html_files, 0);
        assert_eq!(comparison.summary.changes.services, 0);
    }

    #[test]
    fn test_compare_statistics_with_increases() {
        let before = create_test_statistics(5, 10, 3, 2);
        let after = create_test_statistics(7, 15, 4, 3);
        
        let comparison = compare_statistics(&before, &after);
        
        assert_eq!(comparison.summary.changes.controllers, 2);
        assert_eq!(comparison.summary.changes.endpoints, 5);
        assert_eq!(comparison.summary.changes.html_files, 1);
        assert_eq!(comparison.summary.changes.services, 1);
    }

    #[test]
    fn test_compare_statistics_with_decreases() {
        let before = create_test_statistics(10, 20, 5, 4);
        let after = create_test_statistics(8, 15, 3, 2);
        
        let comparison = compare_statistics(&before, &after);
        
        assert_eq!(comparison.summary.changes.controllers, -2);
        assert_eq!(comparison.summary.changes.endpoints, -5);
        assert_eq!(comparison.summary.changes.html_files, -2);
        assert_eq!(comparison.summary.changes.services, -2);
    }

    #[test]
    fn test_compare_statistics_with_controllers() {
        let mut before = create_test_statistics(2, 4, 1, 1);
        before.controllers = vec![
            ControllerStats {
                file: "UserController.java".to_string(),
                class_name: "UserController".to_string(),
                base_mapping: Some("/users".to_string()),
                methods_count: 2,
                endpoints: vec![],
            },
            ControllerStats {
                file: "ProductController.java".to_string(),
                class_name: "ProductController".to_string(),
                base_mapping: Some("/products".to_string()),
                methods_count: 2,
                endpoints: vec![],
            },
        ];

        let mut after = create_test_statistics(2, 4, 1, 1);
        after.controllers = vec![
            ControllerStats {
                file: "ProductController.java".to_string(),
                class_name: "ProductController".to_string(),
                base_mapping: Some("/products".to_string()),
                methods_count: 2,
                endpoints: vec![],
            },
            ControllerStats {
                file: "OrderController.java".to_string(),
                class_name: "OrderController".to_string(),
                base_mapping: Some("/orders".to_string()),
                methods_count: 2,
                endpoints: vec![],
            },
        ];

        let comparison = compare_statistics(&before, &after);
        
        assert_eq!(comparison.controllers.added.len(), 1);
        assert_eq!(comparison.controllers.removed.len(), 1);
        assert!(comparison.controllers.added.contains(&"OrderController".to_string()));
        assert!(comparison.controllers.removed.contains(&"UserController".to_string()));
    }

    #[test]
    fn test_compare_statistics_modified_controllers() {
        let mut before = create_test_statistics(1, 2, 1, 1);
        before.controllers = vec![
            ControllerStats {
                file: "UserController.java".to_string(),
                class_name: "UserController".to_string(),
                base_mapping: Some("/users".to_string()),
                methods_count: 2,
                endpoints: vec![],
            },
        ];

        let mut after = create_test_statistics(1, 3, 1, 1);
        after.controllers = vec![
            ControllerStats {
                file: "UserController.java".to_string(),
                class_name: "UserController".to_string(),
                base_mapping: Some("/users".to_string()),
                methods_count: 3,
                endpoints: vec![EndpointInfo {
                    path: "/users/new".to_string(),
                    http_method: "GET".to_string(),
                    view: None,
                    response_body: false,
                    services_used: vec![],
                }],
            },
        ];

        let comparison = compare_statistics(&before, &after);
        
        assert_eq!(comparison.controllers.modified.len(), 1);
        assert!(comparison.controllers.modified.contains(&"UserController".to_string()));
    }

    #[test]
    fn test_compare_statistics_endpoints() {
        let mut before = create_test_statistics(1, 2, 1, 1);
        before.controllers = vec![
            ControllerStats {
                file: "UserController.java".to_string(),
                class_name: "UserController".to_string(),
                base_mapping: Some("/users".to_string()),
                methods_count: 2,
                endpoints: vec![
                    EndpointInfo {
                        path: "/users".to_string(),
                        http_method: "GET".to_string(),
                        view: Some("user-list".to_string()),
                        response_body: false,
                        services_used: vec![],
                    },
                    EndpointInfo {
                        path: "/users".to_string(),
                        http_method: "POST".to_string(),
                        view: None,
                        response_body: true,
                        services_used: vec![],
                    },
                ],
            },
        ];

        let mut after = create_test_statistics(1, 2, 1, 1);
        after.controllers = vec![
            ControllerStats {
                file: "UserController.java".to_string(),
                class_name: "UserController".to_string(),
                base_mapping: Some("/users".to_string()),
                methods_count: 2,
                endpoints: vec![
                    EndpointInfo {
                        path: "/users".to_string(),
                        http_method: "GET".to_string(),
                        view: Some("user-list".to_string()),
                        response_body: false,
                        services_used: vec![],
                    },
                    EndpointInfo {
                        path: "/users/{id}".to_string(),
                        http_method: "DELETE".to_string(),
                        view: None,
                        response_body: true,
                        services_used: vec![],
                    },
                ],
            },
        ];

        let comparison = compare_statistics(&before, &after);
        
        assert_eq!(comparison.endpoints.added.len(), 1);
        assert_eq!(comparison.endpoints.removed.len(), 1);
        assert!(comparison.endpoints.added.contains(&"DELETE /users/{id}".to_string()));
        assert!(comparison.endpoints.removed.contains(&"POST /users".to_string()));
    }
}
