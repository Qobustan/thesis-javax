/**
 * Domain Layer - The core of the Onion Architecture.
 *
 * <p>This layer contains: - Domain entities and value objects (pure POJOs, no framework
 * dependencies) - Domain services (business logic that doesn't belong to a single entity)
 *
 * <p>Rules: - NO dependencies on outer layers - NO Spring Framework annotations
 * (@Component, @Service, @Repository, @Entity, etc.) - Only depends on Java core libraries and
 * domain-specific libraries - Contains pure business logic
 *
 * <p>Dependencies: This layer has NO outward dependencies - it is the center of the onion.
 */
package de.hhu.javax.gameofadvistors.domain;
