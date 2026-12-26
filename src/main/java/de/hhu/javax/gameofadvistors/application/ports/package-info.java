/**
 * Application Ports - Interfaces for Dependency Inversion.
 *
 * <p>Contains interfaces that define contracts between layers: - Input ports (in/): Called by outer
 * layers to trigger use cases - Output ports (out/): Implemented by outer layers to provide
 * services (repositories, external APIs)
 *
 * <p>This enables Dependency Inversion: the application layer defines the interfaces, and the
 * adapter layer provides the implementations.
 */
package de.hhu.javax.gameofadvistors.application.ports;
