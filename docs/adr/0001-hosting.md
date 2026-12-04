# ADR-0001: Hosting

## 1. Context

The first MVP is one Quarkus backend, a PostgreSQL database under 1 GB, and a React PWA, used by two people. It is idle most of the day. The phone needs an HTTPS address for camera access and installation. After the switch from Cal AI, the same backend will serve MCP over long-lived streaming HTTP.

What matters, in order: a steady cost near zero, a plain container that runs the same locally and in production, standard PostgreSQL with backups, an EU region, and a way to limit spending.

Figures were read from the vendors' own pages on 2026-12-03. The full comparison with sources is in issue #4.

## 2. Decision

Run the backend as a container on **Google Cloud Run**, with **Neon** as the PostgreSQL database.

- **Cloud Run:** request-based billing, scale to zero, in an EU region in pricing tier 1. Expected cost at this load is $0, inside the monthly free tier.
- **Neon:** start on the Free plan in Frankfurt (`aws-eu-central-1`). Move to the Launch plan before the switch from Cal AI, when losing diary data starts to matter. Estimated cost on Launch is about $3.50 a month.
- **Region:** place the Cloud Run service in the tier 1 region closest to the database, not closest to the users, because every request makes several database calls.
- **Spending:** set a Cloud Run spend cap budget on the project, and a budget alert on the billing account.

The decision is made now and applied at the first deployment. Until then the application runs locally.

## 3. Alternatives considered

- **Fly.io with Neon.** Comparable cost: an auto-stopped machine is about $0.30 to $0.40 a month, inside Fly's $5 free allowance. Rejected because there is no hard spending cap, the idle timeout for streaming HTTP is not documented, and exceeding the $5 allowance bills the whole month from the first cent. Fly's own managed PostgreSQL is not offered in Stockholm, and its cheapest plan keeps one daily backup for one day.
- **AWS Lambda.** Lambda itself is free at this load. Rejected because standard PostgreSQL on AWS (RDS or Aurora) puts the function in a VPC, which needs a NAT gateway at about $37 a month to call an external AI API. Aurora DSQL avoids that but is not standard PostgreSQL: one DDL statement per transaction, no triggers, and no documented Flyway support. The managed Java runtime does not stream responses, and the Quarkus Lambda HTTP extension is marked as preview.
- **Cloud SQL as the database.** Standard PostgreSQL with seven days of backups, but a fixed cost of about $10 a month because the instance cannot scale to zero. Kept as the fallback if Neon stops fitting.

## 4. Consequences

- The backend stays a normal Quarkus application with settings from environment variables. Nothing in the code is specific to Cloud Run.
- Cold starts happen: the first request after an idle period waits for the container and the JVM to start. Startup CPU boost is the first remedy. A minimum instance would cost about $10 a month and is not planned.
- Neon Free keeps only six hours of restore history and one manual snapshot, with no scheduled backups. Until the move to Launch, data loss older than six hours is not recoverable.
- Neon has no Nordic region. Data is stored in Frankfurt.
- Neon deletes Free plan projects that have been inactive for 90 days.
- A spend cap pauses Cloud Run when the budget is reached. It is not instant, and it does not cover Neon.
- A custom domain is not needed at first: the `run.app` address has HTTPS. Mapping a custom domain later needs a load balancer or a preview feature, and its cost has not been checked.

Revisit this decision if any of these happen:

- The monthly bill for hosting and database passes $10.
- Cold starts make daily logging on the phone annoying after startup CPU boost has been tried.
- The MCP spike (#1) shows that streaming connections do not work well on Cloud Run.
- Neon changes its Free or Launch plan so that the estimate above no longer holds.

## 5. Status

Accepted 2026-12-04.
