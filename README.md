# Jobs Scheduler — Product Usage Guide

This guide explains how to install, configure, and use the Jobs Scheduler accelerator to manage Quartz-based jobs and triggers, and to view execution history via REST APIs.

Contents

- [Introduction](#introduction)
- [Quick Start](#quick-start)
- [Getting Started](#getting-started)
- [Installation and Setup](#installation-and-setup)
- [Database and Liquibase](#database-and-liquibase)
- [Configuration (properties)](#configuration-properties)
- [Using the Accelerator](#using-the-accelerator)
- [API Reference](#api-reference)

# Introduction

Overview of the Software


The Jobs Scheduler module provides REST endpoints to create, update, pause, resume, and delete Quartz jobs and triggers, as well as to view currently executing jobs and historical executions. It includes a Spring Boot auto-configuration to wire repositories and services, and supports JDBC-backed Quartz stores for reliability and clustering readiness.

Purpose of the Guide

This guide helps developers integrate the Jobs Scheduler module into a Spring Boot application and configure Quartz with a JDBC job store.

# Quick Start

1. Add the Scheduler module (dependency or multi-module approach). See “Installation and Setup”.
2. Configure Quartz properties and database access. See “Configuration”.
3. Apply database changes using Liquibase or the provided SQL. See “Database and Liquibase”.
4. Start your app and create a test job and trigger via `/scheduler/jobs` and `/scheduler/triggers` endpoints.
5. Verify execution history via `/scheduler/jobs/jobExecutionHistory`.

# Getting Started

System Requirements

To set up the environment, you need:

- Hardware: CPU i5 (or equivalent), 8GB+ RAM, SSD recommended
- OS: Windows, macOS, or Linux with Java and Maven
- Software: Java 17, Maven 3.8.x+
- Optional: Eclipse (EE) or IntelliJ IDEA

# Installation and Setup

This section explains multiple ways to include and configure the Scheduler module in your application.

## Method 1: Directly Using a JAR File

### 1) Add the JAR File

- Place `scheduler-0.0.1.jar` in your main Spring Boot app’s root folder.
- If you don't already have the `scheduler-0.0.1.jar` file, build it from the Scheduler module:

```bash
mvn clean package install -Dmaven.test.skip=true
```

After successful compilation, locate `scheduler-0.0.1.jar` in the Scheduler module’s `target/` folder and copy it to your main application.

### 2) Add plugin in your app `pom.xml` and install

Add the following plugin configuration to install the JAR into the local Maven repository:

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-install-plugin</artifactId>
  <version>2.5.2</version>
  <executions>
    <execution>
      <id>install-scheduler-jar</id>
      <phase>validate</phase>
      <goals>
        <goal>install-file</goal>
      </goals>
      <configuration>
        <file>${project.basedir}/scheduler-0.0.1.jar</file>
        <groupId>com.smartcode</groupId>
        <artifactId>scheduler</artifactId>
        <version>0.0.1</version>
        <packaging>jar</packaging>
      </configuration>
    </execution>
  </executions>
</plugin>
```

Run in your app directory:

```bash
mvn clean install
```

### 3) Add dependency in your app `pom.xml`

```xml
<dependency>
  <groupId>com.smartcode</groupId>
  <artifactId>scheduler</artifactId>
  <version>0.0.1</version>
</dependency>
```

## Method 2: Using a Multi-Module Project

### 1) Create project structure

- Create a root folder (e.g., `accelerator`) and place modules inside it: `scheduler/` and your app (e.g., `demo/`).
- Create your app using Spring Boot version compatible with the parent (see parent `pom.xml`).

### 2) Create parent `pom.xml` in the root folder

Use the parent `pom.xml` pattern from the accelerators root, then run `mvn clean install` at the root.


#### 3) Create accelerators/pom.xml

Inside the accelerators folder, create a `pom.xml`:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
   <modelVersion>4.0.0</modelVersion>
   <groupId>com.smartcode</groupId>
   <artifactId>accelerators</artifactId>
   <version>1.0.0</version>
   <packaging>pom</packaging>
   <modules>
       <module>scheduler</module>
   </modules>
</project>
```

### 4) Add module dependency in your app `pom.xml`

```xml
<dependency>
  <groupId>com.smartcode</groupId>
  <artifactId>scheduler</artifactId>
  <version>0.0.1</version>
</dependency>
```

# Database and Liquibase

Quartz JDBC tables and the module’s `job_history` table are required when using a JDBC job store.

### Existing Liquibase master changelog

Include the Scheduler changelog (which includes Quartz tables) in your master file:

```xml
<include file="db/changelog/db.quartzTables.xml" relativeToChangelogFile="false"/>
```

### New Liquibase application

Add Liquibase properties (example for Postgres):

```properties
spring.liquibase.default-schema=yourschemaname
spring.liquibase.change-log=classpath:/db/changelog/db.quartzTables.xml
```

Create a `liquibase.properties` file (example):

```properties
url=jdbc:postgresql://localhost:5432/demo?stringtype=unspecified&currentSchema=sample
username=postgres
password=root
driver=org.postgresql.Driver
defaultSchemaName=sample
outputChangeLogFile=src/main/resources/db/changelog/db.changelog-0.1.xml
```

Tables created include (abbreviated):

- QRTZ_JOB_DETAILS, QRTZ_TRIGGERS, QRTZ_CRON_TRIGGERS, QRTZ_SIMPLE_TRIGGERS, QRTZ_FIRED_TRIGGERS, QRTZ_CALENDARS, QRTZ_LOCKS, QRTZ_SCHEDULER_STATE, QRTZ_SIMPROP_TRIGGERS, QRTZ_BLOB_TRIGGERS
- JOB_HISTORY (module table for execution history)

Alternatively, you may apply the SQL directly (for non-Liquibase setups):

```
scheduler-create-table.sql
```

# Configuration (properties)

Minimal configuration (adjust for your environment):

```properties
# Pagination defaults used by list endpoints
smartcode.offset.default=0
smartcode.limit.default=10
smartcode.sort.direction.default=ASC

# Default package to scan for job classes when creating jobs
smartcode.jobs.default=com.smartcode.scheduler.samplejobs

# Quartz JDBC store configuration (Postgres example)
org.quartz.scheduler.instanceId=AUTO
org.quartz.scheduler.skipUpdateCheck=true
org.quartz.threadPool.class=org.quartz.simpl.SimpleThreadPool
org.quartz.threadPool.threadCount=20
org.quartz.jobStore.class=org.quartz.impl.jdbcjobstore.JobStoreTX
org.quartz.jobStore.driverDelegateClass=org.quartz.impl.jdbcjobstore.PostgreSQLDelegate
org.quartz.jobStore.dataSource=quartzDataSource
org.quartz.jobStore.tablePrefix=QRTZ_
org.quartz.jobStore.isClustered=false
org.quartz.job-store-type=jdbc

# Quartz DataSource
org.quartz.dataSource.quartzDataSource.URL=jdbc:postgresql://localhost:5432/yourdb?stringtype=unspecified&currentSchema=public
org.quartz.dataSource.quartzDataSource.driver=org.postgresql.Driver
org.quartz.dataSource.quartzDataSource.user=postgres
org.quartz.dataSource.quartzDataSource.password=change-me
org.quartz.dataSource.quartzDataSource.maxConnections=15
```


# Using the Accelerator

1.	View the list of Schedule Jobs and filter by name, group and class.
      ![1 example](media/i1a.png)
      ![1 example](media/i1b.png)
2.	If creating a new Job, specify the details such as Job name, group, description, select job class that you want to execute and add job data by key and value.
      ![2 example](media/i2.png)
3.	View and Edit Jobs details.
      ![3 example](media/i3.png)
4.	View the list of Executing Jobs.
      ![4 example](media/i4.png)
5.	View the list of Triggers and filter by name, type, group etc.
      ![5 example](media/i5.png)
6.	If creating a new Trigger, specify the details such as trigger name, group, description, start time, end time, select trigger type (cron/simple) and add job data by key and value.
      ![6 example](media/i6a.png)
      ![6 example](media/i6b.png)
7.	View and Edit Trigger details.
      ![7 example](media/i7.png)
8.	View the list of Executing History and filter the list by job name, group, status, time.
      ![8 example](media/i8.png)


Useful endpoints

- Jobs: `/scheduler/jobs`, `/scheduler/jobs/{jobName}/{jobGroup}`, `/scheduler/jobs/executingJobs`, `/scheduler/jobs/getJobGroups`, `/scheduler/jobs/getJobClasses`, `/scheduler/jobs/{jobName}/{jobGroup}/triggers`, `/scheduler/jobs/{jobName}/{jobGroup}/jobExecutionHistory`, `/scheduler/jobs/jobExecutionHistory`, `/scheduler/jobs/pauseJob/{jobName}/{jobGroup}`, `/scheduler/jobs/resumeJob/{jobName}/{jobGroup}`
- Triggers: `/scheduler/triggers`, `/scheduler/triggers/{triggerName}/{triggerGroup}`, `/scheduler/triggers/getTriggerGroups`, `/scheduler/triggers/pauseTrigger/{triggerName}/{triggerGroup}`, `/scheduler/triggers/resumeTrigger/{triggerName}/{triggerGroup}`, `/scheduler/triggers/{triggerName}/{triggerGroup}/jobExecutionHistory`
- Swagger UI (if enabled by your app): `/swagger-ui.html`
- Actuator (if enabled by your app): `/actuator/*`

# API Reference

Job Endpoints

1. Create Job — `POST /scheduler/jobs`

   Request body (example):

   ```json
   {
     "jobName": "string",
     "jobGroup": "string",
     "jobClass": "com.example.jobs.YourJobClass",
     "description": "optional"
   }
   ```

2. Get Job — `GET /scheduler/jobs/{jobName}/{jobGroup}`

3. Update Job — `PUT /scheduler/jobs/{jobName}/{jobGroup}`

4. Delete Job — `DELETE /scheduler/jobs/{jobName}/{jobGroup}`

5. List Jobs — `GET /scheduler/jobs?search=...&offset=0&limit=10&sort=...`

6. Get Job Groups — `GET /scheduler/jobs/getJobGroups`

7. Get Job Classes — `GET /scheduler/jobs/getJobClasses`

8. Currently Executing Jobs — `GET /scheduler/jobs/executingJobs`

9. Triggers for Job — `GET /scheduler/jobs/{jobName}/{jobGroup}/triggers`

10. Job Execution History (by job) — `GET /scheduler/jobs/{jobName}/{jobGroup}/jobExecutionHistory`

11. Job Execution History (paginated) — `GET /scheduler/jobs/jobExecutionHistory?offset=0&limit=10`

Trigger Endpoints

1. Create Trigger — `POST /scheduler/triggers`

   Request body (example):

   ```json
   {
     "jobName": "string",
     "jobGroup": "string",
     "triggerName": "string",
     "triggerGroup": "string",
     "cronExpression": "0/30 * * * * ?"
   }
   ```

2. Get Trigger — `GET /scheduler/triggers/{triggerName}/{triggerGroup}`

3. Update Trigger — `PUT /scheduler/triggers/{triggerName}/{triggerGroup}`

4. Delete Trigger — `DELETE /scheduler/triggers/{triggerName}/{triggerGroup}`

5. List Triggers — `GET /scheduler/triggers?search=...&offset=0&limit=10&sort=...`

6. Get Trigger Groups — `GET /scheduler/triggers/getTriggerGroups`

7. Pause Trigger — `GET /scheduler/triggers/pauseTrigger/{triggerName}/{triggerGroup}`

8. Resume Trigger — `GET /scheduler/triggers/resumeTrigger/{triggerName}/{triggerGroup}`

9. Execution History (by trigger) — `GET /scheduler/triggers/{triggerName}/{triggerGroup}/jobExecutionHistory`


