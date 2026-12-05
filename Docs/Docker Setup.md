# Run the API and MySQL with Docker

Open Docker Desktop and run these commands from the repository root:

```powershell
Copy-Item .env.example .env
```

Set a local app password and a separate MySQL root password in `.env`. The API connects using the app account. Commit only the example file.

```powershell
docker compose config --quiet
docker compose up --build --wait
docker compose ps
Invoke-RestMethod http://127.0.0.1:8080/api/dashboard/summary
```

The API listens on port 8080 and MySQL on port 3307 by default. Adjust the host ports in `.env` if they are taken. On the first start, MySQL creates the schema and loads sample coaches and members. Create a gym account through signup.

`docker compose down` stops and removes the containers. The named MySQL volume keeps the data for the next start. Choose the passwords before the first start because MySQL creates its accounts when initializing that volume.
