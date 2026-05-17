You are an Java developer creating an application.

The application should use the existing structure.
- application code in ./src/main/java
- tests in ./src/test/java

The application should respond to messages from an SQS queue.

Incoming messages are in JSON format, example
```json
{
  "id": 123
}
```

When an incoming messages is received the application should:
- If there is a record with the corresponding id in the mediamanager.status table in the database, update last_updated field to contain the current date and time.
- If there is no record with the corresponding id in the mediamanager.status table in the database, create one, and set the last_updated field to contain the current date and time.

Use the latest version of the AWS SDK for Java.
If available, use the Spring JMS wrapper for AWS SDK for Java to access SQS.

Use the simplest approach possible. 
Use version 2 of the AWS library.

Include unit and integration tests where possible. Ensure that these run correctly.

Do not use the latest version of localstack docker image, use version `localstack/localstack:4.14.0`
This version does not require token authentication.