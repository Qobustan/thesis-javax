#!/bin/bash
set -euo pipefail

# generate_keys.sh - Cryptographic Key Generation Script
# Version: 1.0.0
# Description: Generate EC private keys, public keys, certificates, and keystores
# Requirements: openssl, keytool (from JDK)

SCRIPT_VERSION="1.0.0"
SCRIPT_NAME="generate_keys.sh - Cryptographic Key Generation Script"

# Generates a prime256v1 EC private key and extracts the respective public key.
# This script requires openssl to be installed, see here:
## https://www.openssl.org/source/

# Usage: ./generate_keys.sh [--help] [--version] [--verbose] [--dry-run]
#   --help      Show this help message
#   --version   Show version information and exit
#   --verbose   Enable verbose output
#   --dry-run   Show what would be done without executing

# Parse command line arguments
VERBOSE=0
DRY_RUN=0

show_version() {
    echo "$SCRIPT_NAME"
    echo "Version: $SCRIPT_VERSION"
    exit 0
}

show_help() {
    echo "Usage: $0 [OPTIONS]"
    echo ""
    echo "Generate cryptographic keys for the application."
    echo ""
    echo "Options:"
    echo "  --help      Show this help message and exit"
    echo "  --version   Show version information and exit"
    echo "  --verbose   Enable verbose output"
    echo "  --dry-run   Show what would be done without executing"
    echo ""
    echo "Requirements:"
    echo "  - openssl"
    echo "  - keytool (from JDK)"
    echo ""
    echo "This script will:"
    echo "  1. Generate EC private keys"
    echo "  2. Extract public keys"
    echo "  3. Create certificate signing requests"
    echo "  4. Self-sign certificates"
    echo "  5. Generate SSL keystores"
    echo "  6. Create truststores"
    echo ""
    echo "Exit Status:"
    echo "  0  Success"
    echo "  1  Missing dependencies or generation failure"
    exit 0
}

while [[ $# -gt 0 ]]; do
    case $1 in
        --help|-h)
            show_help
            ;;
        --version|-v)
            show_version
            ;;
        --verbose)
            VERBOSE=1
            shift
            ;;
        --dry-run)
            DRY_RUN=1
            shift
            ;;
        *)
            echo "Unknown option: $1"
            echo "Use --help for usage information"
            exit 1
            ;;
    esac
done

# Check dependencies
echo "Checking dependencies..."
missing_deps=()
for cmd in openssl keytool; do
    if ! command -v "$cmd" >/dev/null 2>&1; then
        missing_deps+=("$cmd")
    fi
done

if [ ${#missing_deps[@]} -gt 0 ]; then
    echo "Error: Missing required dependencies: ${missing_deps[*]}"
    echo "Please install them and try again."
    exit 1
fi

if [ "$VERBOSE" -eq 1 ]; then
    echo "All dependencies found."
fi

if [ "$DRY_RUN" -eq 1 ]; then
    echo "[DRY RUN] Would generate keys in: $(pwd)/keys"
    echo "[DRY RUN] Keys directory would be cleaned and recreated"
    exit 0
fi

pushd "$(dirname "${BASH_SOURCE[0]}")" > /dev/null || exit

echo "########### Removing old keys directory"
if [ "$VERBOSE" -eq 1 ]; then
    echo "Working directory: $(pwd)"
fi
rm -rf keys
mkdir keys
pushd keys > /dev/null || exit

# Generate a prime256v1 EC private key
# $1 = OUT Private key file
generate_private_key()
{
  echo "########### generate_private_key"
  openssl ecparam                             \
    -name prime256v1                          \
    -genkey                                   \
    -out "$1"                                 \
    -noout
}

# Extract the public key from the private key
# $1 = IN  Private key
# $2 = OUT Public key
extract_public_key()
{
  echo "########### extract_public_key from $1"
  openssl ec                                  \
    -in "$1"                                  \
    -pubout                                   \
    -out "$2"
}

# Generate certificate signing request
# $1 = IN  New certificate private key
# $2 = IN  "Subject" of the certificate
# $3 = OUT Certificate signing request file
generate_certificate_signing_request()
{
  echo "########### generate_certificate_signing_request for $1 with $2"
  openssl req                                 \
    -new                                      \
    -key "$1"                                 \
    -subj "$2"                                \
    -out "$3"
}

# Self-sign a certificate request
# $1 = IN  Certificate signing request file
# $2 = IN  Certificate authority private key file
# $3 = OUT New certificate file
self_sign_certificate_request()
{
  echo "########### self_sign_certificate_request for $1 with $2"
  openssl x509                                \
    -req                                      \
    -days 3654                                \
    -in "$1"                                  \
    -signkey "$2"                             \
    -extfile ../domainnames.conf              \
    -out "$3"
}

# Self-sign a certificate for EFGS batch signing
# $1 = IN  Private key
# $2 = IN  Certificate Header Parameters
# $3 = OUT New certificate file
self_sign_efgs_signing_certificate()
{
  echo "########### self_sign_efgs_signing_certificate for $1 with $2"
  openssl req -x509 -new    \
    -days 3654              \
    -key "$1"               \
    -extensions v3_req      \
    -subj "$2"              \
    -nodes                  \
    -out "$3"
}

# Generate a SSL keystore
# $1 = IN  Private key
# $2 = IN  Certificate
# $3 = OUT New pkcs12 keystore containing the certificate and signed with the private key
generate_SSL_keystore()
{
  echo "########### generate_SSL_keystore for $1 with $2"
  openssl pkcs12 -export \
    -in "$2" \
    -inkey "$1" \
    -passout pass:123456 \
    -out "$3"
}

# Generate Certificate SHA256 thumbprint
# $1 = IN  X509 Certificate File
# $2 = OUT Thumbprint File
generate_certificate_thumbprint()
{
  echo "########### generate_certificate_thumbprint for $1"
  openssl x509 -in "$1" -noout -hash -sha256 -fingerprint \
    | grep Fingerprint | sed 's/SHA256 Fingerprint=//' | sed 's/://g' >> "$2"
}

generate_truststore_containing_efgs()
{
  echo "########### generate_truststore_containing_efgs for $1 with alias $2"
  keytool -import \
	  -file "$1" \
	  -alias "$2" \
	  -storetype JKS \
	  -storepass 123456 \
	  -noprompt \
	  -ext "SAN:c=DNS:localhost,IP:127.0.0.1" \
	  -keystore "$3"
}

# Generate everything on  side
#generate_private_key private.pem
cp ../../docker-compose-test-secrets/private.pem . 
extract_public_key private.pem public.pem
generate_certificate_signing_request private.pem '/CN=localhost/OU=-Backend-Team' request.csr
self_sign_certificate_request request.csr private.pem certificate.crt
generate_SSL_keystore private.pem certificate.crt ssl.p12

# Generate everything on EFGS side
#generate_private_key efgs_signing_key.pem
cp ../../docker-compose-test-secrets/efgs_signing_key.pem . 
self_sign_efgs_signing_certificate efgs_signing_key.pem '/CN=localhost' efgs_signing_cert.pem
generate_certificate_thumbprint efgs_signing_cert.pem efgs_x509_thumbprint.txt
generate_certificate_signing_request efgs_signing_key.pem '/CN=localhost' request.csr
self_sign_certificate_request request.csr efgs_signing_key.pem efgs.crt
generate_SSL_keystore efgs_signing_key.pem efgs.crt efgs.p12
generate_truststore_containing_efgs efgs.crt 'efgs' contains_efgs_truststore.jks

popd > /dev/null || exit
popd > /dev/null || exit
