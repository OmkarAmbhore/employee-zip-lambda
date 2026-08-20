# Employee ZIP Lambda

AWS Lambda function written in Java 17 that automatically extracts ZIP files uploaded to an Amazon S3 bucket and uploads the extracted files back to S3.

## Architecture

```text
User
  |
  | Upload ZIP
  v
Amazon S3
  |
  | S3 ObjectCreated Event
  v
AWS Lambda
  |
  | Download ZIP
  v
Extract ZIP
  |
  | Upload extracted files
  v
Amazon S3
  |
  +-- extracted/file1.txt
  +-- extracted/file2.csv
  +-- extracted/file3.pdf
```

## Project Purpose

This project demonstrates how to:

* Create an AWS Lambda function using Java 17
* Configure an S3 event trigger
* Read S3 event information inside Lambda
* Download an object from S3
* Extract files from a ZIP archive
* Upload extracted files back to S3
* Use AWS SDK for Java 2.x
* Package the Lambda as a fat/uber JAR using Maven Shade Plugin

## Technologies

* Java 17
* AWS Lambda
* Amazon S3
* AWS SDK for Java 2.x
* Maven
* Maven Shade Plugin
* Eclipse

## Project Structure

```text
employee-zip-lambda/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── omkar/
│   │   │           └── lambda/
│   │   │               └── ZipExtractionLambda.java
│   │   │
│   │   └── resources/
│   │
│   └── test/
│
├── .gitignore
├── pom.xml
├── README.md
└── target/
```

## Lambda Handler

The Lambda handler is:

```text
com.omkar.lambda.ZipExtractionLambda::handleRequest
```

## How It Works

### 1. Upload ZIP to S3

A ZIP file is uploaded to the configured S3 bucket.

Example:

```text
employees.zip
```

### 2. S3 Generates an Event

The S3 bucket sends an `ObjectCreated` event to AWS Lambda.

The Lambda receives information such as:

* Bucket name
* Object key
* Uploaded file name

### 3. Lambda Downloads the ZIP

The Lambda uses the AWS SDK for Java to download the ZIP file from S3.

### 4. Lambda Extracts the ZIP

The Lambda reads the ZIP using Java's `ZipInputStream`.

Each file inside the ZIP is processed individually.

### 5. Extracted Files Are Uploaded to S3

Extracted files are uploaded using the following prefix:

```text
extracted/
```

For example, if the ZIP contains:

```text
employees.csv
employees.json
employee-report.pdf
```

The Lambda uploads:

```text
extracted/employees.csv
extracted/employees.json
extracted/employee-report.pdf
```

## AWS Configuration

The Lambda requires an IAM execution role with permission to access the S3 bucket.

The Lambda needs permissions similar to:

```text
s3:GetObject
s3:PutObject
```

The S3 bucket also needs permission to invoke the Lambda function when an object is created.

## S3 Event Flow

The expected event flow is:

```text
S3 Object Created
       |
       v
Lambda Trigger
       |
       v
Read Bucket + Object Key
       |
       v
Download ZIP
       |
       v
Extract Files
       |
       v
Upload Files
       |
       v
S3 extracted/ folder
```

## Build

The project uses Maven and the Maven Shade Plugin to create a fat JAR containing the Lambda dependencies.

Run:

```bash
mvn clean package
```

The build should finish with:

```text
BUILD SUCCESS
```

The generated JAR is located inside:

```text
target/
```

Example:

```text
target/employee-lambda-api-1.0.0.jar
```

The shaded JAR contains the AWS Lambda Java Core library and AWS SDK dependencies required by the Lambda.

## Deployment

The generated JAR can be uploaded to AWS Lambda.

In AWS Lambda, configure the handler as:

```text
com.omkar.lambda.ZipExtractionLambda::handleRequest
```

Use:

```text
Java 17
```

as the Lambda runtime.

## Important Security Notes

Do not commit:

* AWS access keys
* AWS secret keys
* Database passwords
* Other sensitive credentials

AWS IAM roles should be used for Lambda permissions.

The Lambda should receive only the minimum S3 permissions required for its operation.

## Current Scope

This Lambda project is focused on:

```text
S3 + Lambda + ZIP extraction
```

It does **not** require an `application.properties` file or an RDS/MySQL database.

RDS belongs to the separate Spring Boot Employee Management API project.

## Future Improvements

Possible improvements include:

* Process multiple S3 records in one Lambda invocation
* Validate ZIP file type
* Protect against ZIP path traversal
* Handle large ZIP files using S3 streaming
* Add structured logging
* Add unit tests
* Add CloudWatch monitoring
* Add error handling and retry strategy
* Move extracted files to a separate S3 bucket
