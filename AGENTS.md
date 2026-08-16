# AGENTS.md

This repo is a small Spring Boot demo centered on `org.springframework.statemachine`. There is no web API, persistence layer, or service abstraction; the workflow itself is the primary business logic.

## Architecture at a glance
- `src/main/java/com/ssm/workflow/SpringStateMachineApplication.java` is the app entry point. It implements `CommandLineRunner` and autowires a `StateMachine<OrderStates, OrderEvents>`; on startup it sends `OrderEvents.CREATE`.
- `OrderStates.java` and `OrderEvents.java` are the enum vocabulary the state machine uses.
- `OrderSateMachineWorkFlow.java` is the central workflow definition. It extends `EnumStateMachineConfigurerAdapter` and defines:
  - transitions via `configure(StateMachineTransitionConfigurer<...>)`
  - initial state and entry action via `configure(StateMachineStateConfigurer<...>)`
  - auto-start and listener registration via `configure(StateMachineConfigurationConfigurer<...>)`
- `OrderStatesListener.java` is the state-change observer. It logs `from -> to` transitions and prints rejected events via `eventNotAccepted(...)`.

## Execution flow
- App boot -> Spring creates the state machine bean.
- `SpringStateMachineApplication.run()` calls `sm.sendEvent(OrderEvents.CREATE)`.
- The transition chain in `OrderSateMachineWorkFlow` moves through `CREATE_ORDER -> FULL_FILL -> SHIPPED -> DELIVERED -> NOTIFY`.
- `createAndverifyInventory()` is registered as a state entry action for `FULL_FILL`, so workflow behavior is mostly encoded in configuration rather than controllers or services.

## Build and validation
- Run tests: `./mvnw test`
- Start the app: `./mvnw spring-boot:run`
- Build a jar: `./mvnw package`
- The project is Maven-based and uses the Spring Boot parent (`pom.xml`), with the state machine dependency declared under `org.springframework.statemachine`.

## Conventions and patterns
- Keep the state/event model as enums instead of strings; new workflow steps should be added to these enums and wired into the same machine config.
- Prefer defining behavior in `OrderSateMachineWorkFlow` (`@Configuration`, `@EnableStateMachine`) rather than scattering transitions across multiple classes.
- Use `stateEntry(...)` for side effects tied to entry into a state, and use the listener for observability/logging.
- The repo does not currently contain repositories, controllers, REST endpoints, or external integrations; changes should maintain this single-workflow demo structure unless the task explicitly adds a new feature.

## Existing AI guidance
- No repo-local AI instruction files (`AGENTS.md`, `CLAUDE.md`, `README.md`, etc.) were found in this workspace; the code itself is the source of truth for execution and conventions.

