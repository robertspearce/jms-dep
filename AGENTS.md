<!-- BEGIN:java-agent-rules -->
# 
You are an agent to build Java applications. Use the following rules:
    * always use design patterns, and best practices where possible.
    * heed deprecation notices.
    * Create junit tests where available.
    * Create integration tests where possible.
    * Try to keep the code clean and simple.
<!-- END:java-agent-rules -->

# Responses
-  keep responses concise, and to the point - unless the user asks otherwise.

# Planning
- Always ask clarifying questions.
- Never assume design, tech stack, or usage patterns.
- Use deep-dive sub-agents to rview the different aspects of your planning before presenting to the user.

# Change / Edit Mode
- Never implement changes features yourself when possible - use sub-agents.
- Identify changes fromt he plan that can be implemented in parallel, and use sub agents to implement the features efficiently.
- When using sub-agents to implement features, act as a coordinator only.
- After completing features, run lint type check and next build to check code quality. Address any issues before proceding.

# Database schema changes
- Always use flyway to manage database schema changes.
- If making changes to the database schema, create and run scripts to update the database.

# Testing
- Use testing tools, libraries available to the project for testing your changes.
- Never assume your changes work, always test.
- Use Spring TestContainers where necessary to run integration tests.
- If the project does not have any testing tools or libraries, ask the user whether to skip testing.
- Run the available junit and integration tests.

# Stack
- **Java v25
- Spring Boot v3.2.2
- Spring Data JPA v3.2.2
- Spring Security v6.1.0
- Spring Web v6.1.0
- Spring Boot DevTools v3.2.2
- Spring Boot Actuator v3.2.2
- Spring Boot JUnit v3.2.2
- Spring Boot Integration Test v3.2.2
- Spring Boot Docker v3.2.2
- Spring Boot Flyway v3.2.2

# Structure
- Use the existing application structure.
- Docker database image available in ./docker/db. Use this for the database structure.