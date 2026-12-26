#!/bin/bash

# Mapping: ALTES_RELATIV_PATH : NEUES_PAKET
declare -A mapping=(
  ["jsoup_html_tests/frontend_tests/frontend_element_content_test/dashboard"]="tests/frontend/jsoup_html/frontend_element_content/dashboard"
  ["jsoup_html_tests/frontend_tests/frontend_element_content_test/login_register"]="tests/frontend/jsoup_html/frontend_element_content/login_register"
  ["jsoup_html_tests/frontend_tests/presence_tests"]="tests/frontend/jsoup_html/presence"
  ["jsoup_html_tests/presence_loader_resources"]="tests/frontend/jsoup_html/presence_loader"
  ["architecture_tests"]="tests/architecture"
  ["authentification/login"]="tests/authentication/login"
  ["controller_tests"]="tests/controller"
  ["security_tests"]="tests/security"
  ["test_annotations/display_name_repeatable"]="tests/test_annotations/display_name_repeatable"
  ["test_annotations/example"]="tests/test_annotations/example"
  ["test_annotations"]="tests/test_annotations"
)

# Einzeldateien im Top-Level
TOPLEVEL=("AllTestsSuite.java" "GameOfAdvistorsApplicationTests.java" "TestClassLoggingExtension.java")

# Hilfsfunktion zum Anpassen des package-Statements
update_package() {
  local file="$1"
  local new_package="$2"
  if [[ -f "$file" ]]; then
    # Paket-Zeile ersetzen (nur die erste innerhalb der Datei)
    sed -i "1s/^.*package .*\;/package $new_package;/" "$file"
  fi
}

# Hauptdurchlauf für Directory-basiertes Mapping
for src_dir in "${!mapping[@]}"; do
  dest_dir="${mapping[$src_dir]}"
  # Erstelle Zielverzeichnis
  mkdir -p "$dest_dir"
  # Durchlaufe alle .java-Dateien im Source
  find "$src_dir" -type f -name "*.java" | while read -r file; do
    fname=$(basename "$file")
    mv "$file" "$dest_dir/$fname"
    # Paketname ableiten (Pfad → package-Format)
    pkg_name=$(echo "$dest_dir" | sed 's/\//\./g')
    update_package "$dest_dir/$fname" "$pkg_name"
    echo "✔ $fname nach $dest_dir/ → package $pkg_name"
  done
done

# Bearbeite Top-Level-Dateien
for base in "${TOPLEVEL[@]}"; do
  if [[ -f "$base" ]]; then
    mkdir -p "tests"
    mv "$base" "tests/$base"
    update_package "tests/$base" "tests"
    echo "✔ $base nach tests/ → package tests"
  fi
done

echo "Fertig! Bitte prüfe ggf. manuelle Einzelfälle, README etc."