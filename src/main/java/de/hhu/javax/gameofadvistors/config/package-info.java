/**
 * Configuration Layer - Wiring and Setup.
 *
 * <p>Contains Spring @Configuration classes that wire together all the layers. This is the only
 * layer that can depend on everything.
 *
 * <p>Includes: - Security configuration - Database configuration - Web configuration - Bean
 * definitions
 *
 * <p>Dependencies: Can depend on ALL layers (it wires everything together)
 */
package de.hhu.javax.gameofadvistors.config;
