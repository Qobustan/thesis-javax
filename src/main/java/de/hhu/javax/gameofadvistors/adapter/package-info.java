/**
 * Adapter Layer - Infrastructure and Framework-Specific Code.
 *
 * <p>This layer contains: - Incoming adapters (in/): Controllers, REST APIs, message listeners -
 * Outgoing adapters (out/): Repository implementations, external service clients
 *
 * <p>Rules: - Can depend on application and domain layers - Implements the ports (interfaces)
 * defined by the application layer - Contains all framework-specific code
 * (@Controller, @Repository, Spring Data JDBC annotations, etc.) - Translates between framework
 * data structures and domain models
 *
 * <p>Dependencies: application layer and domain layer
 */
package de.hhu.javax.gameofadvistors.adapter;
