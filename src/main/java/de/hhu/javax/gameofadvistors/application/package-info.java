/**
 * Application Layer - Use Cases and Ports (Interfaces).
 *
 * <p>This layer contains: - Application services (orchestrate use cases) - Ports: interfaces that
 * define contracts for communication with outer layers - Input ports: interfaces for incoming
 * requests (called by adapters) - Output ports: interfaces for outgoing requests (implemented by
 * adapters)
 *
 * <p>Rules: - Can depend on domain layer - Defines interfaces (ports) but doesn't implement
 * infrastructure concerns - Contains @Service annotations for application services - NO direct
 * dependencies on adapter layer (uses interfaces/ports instead)
 *
 * <p>Dependencies: domain layer only
 */
package de.hhu.javax.gameofadvistors.application;
