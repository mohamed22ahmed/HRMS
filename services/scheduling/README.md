# Scheduling service

This service manages work schedules, holidays, shifts, rotations and shift swaps. Other services call it to check if an employee works on a given day and at what time.

The design is in [files/schedule](https://github.com/mohamed22ahmed/HRMS/tree/main/files/schedule) on the main branch.

## Running locally

You need Java 21 and Docker.

Copy `.env.example` to `.env`. It has the ports, it's ignored by Git and it overrides `.env.prod`. Then start the database from the root folder of the project:

```sh
docker compose --env-file .env.prod --env-file services/scheduling/.env up -d --wait scheduling-postgres
```

Run `LocalApplication` in IntelliJ, or this command in the service folder:

```sh
./mvnw spring-boot:test-run
```

The tables are created on startup. To check that it's running, open http://localhost:8084/actuator/health.

The login doesn't send permissions yet, so the service prints two test tokens in the console. Nadia from HR has all the permissions and Karim has none. Both tokens are valid for 8 hours. You can try them with this request:

```http
POST http://localhost:8084/api/v1/special-working-days
Authorization: Bearer <token>
Content-Type: application/json

{"date": "2027-01-16", "name": "Stock count", "startTime": "10:00", "endTime": "14:00"}
```

Nadia gets 201, or 409 if the date is already taken. Karim gets 403, and a request without a token gets 401.

To run the service in Docker, stop the local one first because they use the same port:

```sh
docker compose --env-file .env.prod --env-file services/scheduling/.env up -d --build scheduling-service
```

The same tokens work there. If you get 401 for every request, check `JWT_SECRET` in your `.env`.

## Running the tests

The database must be running.

```sh
./mvnw verify
```

## Schedule priority

An employee can have more than one thing on the same day, for example a shift on a public holiday. We use the first match from this list:

1. Shift for that exact day
2. Rotation (a day off in the rotation counts too)
3. Special working day
4. Holiday
5. Shift for a longer period
6. Weekly work schedule

So an employee with a shift on a public holiday works that day, and someone who only has a weekly schedule is off. If nothing matches, the answer is "no schedule", which is different from a day off.

The design asks for a priority but doesn't define it, so this order is our proposal. We also added these rules:

- A night shift belongs to the day it starts on.
- An employee can have only one shift per day.
- If more than one holiday calendar matches, we use the employee's first, then the department's, then the branch's.

## Validation rules

The database rejects these with a 409, but the message doesn't say what's wrong. Check them in the service too and return a clear message:

- duplicate names, weekdays or rotation days
- two schedules, rotations or shifts for one employee at the same time (a one-day shift inside a longer one is allowed)
- working days without hours, days off with a shift, or an end before the start
- shifts that end the next day without `crossesMidnight`
- data from another company
- deleting something that's in use (set it to `INACTIVE` instead)

These have to be checked in the code:

- the employee still works in the company
- a rotation has all of its days
- breaks are inside the shift and don't overlap
- a night shift doesn't overlap with the next day's shift
- a schedule that was already used is ended and not deleted
- employees only request swaps for themselves (`CurrentUser.employeeId()`)

Before a swap is approved, check that it's still pending, that both employees still have their shifts and that the day hasn't passed. Two people can answer at the same time, so lock the request with `PESSIMISTIC_WRITE` and change both shifts in one transaction.

## Adding a feature

Special working days are finished, so use them as an example. The other features already have their tables, entities and repositories. You add the DTOs, mapper, service, controller and tests. A good first task is to create a holiday calendar and read it back.

- The company comes from the token and Hibernate adds it to every query. Don't take it from the request, and don't write native SQL because the filter isn't applied there.
- Check employees with `EmployeeClient` before you save anything for them. It returns 404 for another company and 503 if the employee service is down. It also has departments and branches.
- Services return DTOs because lists like the days of a schedule can't be loaded in the controller.
- Check permissions with `@PreAuthorize`. All nine are in `StubToken`.
- `BadRequestException`, `ResourceNotFoundException` and `ConflictException` return 400, 404 and 409.
- Use `ApiResponseDto` for responses. It has `status`, `message` and `data` like in the other services (the design says `success`).
- Requests use `startTime` and responses use `start_time`. Times look like `09:00`. Use `ZoneId` for time zones so that an invalid one returns 400.
- Save events with `outbox.save()` in the same transaction as your change.
- Endpoint tests extend `ApiTest`. Mock `EmployeeClient` with `@MockitoBean`.
- Every response has an `X-Correlation-Id` that you can search for in the logs.

## Database migrations

The Flyway scripts are in `src/main/resources/db/migration`. V1 to V7 are for working hours and holidays, V8 to V15 for shifts, rotations and swaps, and V16 for events. The company, user and date columns are in `BaseEntity`.

`holiday_work_schedules` is optional in the design and we didn't add it. An employee who works on a holiday gets a shift for that day.

New scripts start from V20, for example `V20__add_color_to_shifts.sql`. V21 can be merged before V20, but don't change a script after it's merged.

If you change your own script after running it, Flyway fails. Reset your local database and start the service again:

```sh
docker compose --env-file .env.prod exec scheduling-postgres sh -c 'dropdb -f -U $POSTGRES_USER $POSTGRES_DB && createdb -U $POSTGRES_USER $POSTGRES_DB'
```

## Branches

Our branch is `schedule_service`, created from `development`. Create your feature branch from it (`holidays`, `working_hours`, `shifts`, `rotations` or `shift_swaps`) and open a small pull request back to it. GitHub selects `main` by default, so remember to change that.



## To do

- [ ] Work schedules
- [ ] Holiday calendars and holidays
- [ ] Shifts
- [ ] Rotations
- [ ] Shift swaps
- [ ] The 4 internal endpoints for the other services, after everything else
- [ ] Swaps for employees on a rotation. A swap needs two rows in `shift_assignments` and a rotation has none. We have an idea but the project owner has to agree first
- [ ] Using the real login. It's only on the `identify-service` branch and its token doesn't have the employee, roles or permissions yet, so it gets 403. To try it, start the identity service with the same `JWT_SECRET`. Our code won't need to change
- [ ] Sending the events from `outbox_events` 
