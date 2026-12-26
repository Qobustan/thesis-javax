#!/usr/bin/env node
/**
 * Usage:
 *   node tools/generate_languages_html.js languages.json templates/languages-visualization-template.html languages-visualization.html
 *
 * This script reads languages.json (from GitHub API), reads the HTML template,
 * replaces the placeholder %%LANGUAGES_JSON%% with the JSON string, and writes the output file.
 */

const fs = require('fs');
const path = require('path');

if (process.argv.length < 5) {
  console.error('Usage: node tools/generate_languages_html.js <languages.json> <template.html> <out.html>');
  process.exit(2);
}

const [,, languagesFile, templateFile, outFile] = process.argv;

function safeJsonEmbed(obj) {
  // produce a JSON string that is safe to embed inside a <script> block
  return JSON.stringify(obj).replace(/<\/script>/gi, '<\\/script>');
}

try {
  const langRaw = fs.existsSync(languagesFile) ? fs.readFileSync(languagesFile, 'utf8') : '{}';
  const langObj = JSON.parse(langRaw || '{}');

  const tpl = fs.readFileSync(templateFile, 'utf8');

  const embedded = safeJsonEmbed(langObj);

  const out = tpl.replace('%%LANGUAGES_JSON%%', embedded);

  fs.writeFileSync(outFile, out, 'utf8');
  console.log('Wrote', outFile);
} catch (err) {
  console.error('Error:', err);
  process.exit(1);
}
