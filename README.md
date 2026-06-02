# Toggl MCP Server

A Quarkus-based MCP server that connects Claude Code (or any MCP client) to your Toggl
Track account. It runs as an HTTP service, supports multiple simultaneous users, and is
designed to be deployed to any cloud environment.

## Tools exposed

| Tool                | Description                            |
| ------------------- | -------------------------------------- |
| `get_current_timer` | Show the currently running time entry  |
| `list_time_entries` | List entries in a date range           |
| `start_timer`       | Start a new running entry              |
| `stop_timer`        | Stop the running entry                 |
| `create_time_entry` | Create a completed entry for a time range |
| `delete_time_entry` | Delete an entry by id                  |
| `list_projects`     | List projects in a workspace           |
| `summary_report`    | Total time grouped by project/user/tag |
| `detailed_report`   | Paginated individual entries           |

## Requirements

- Java 21+
- A Toggl Track account and API token (Settings > Profile in the Toggl web app)

## Build

```bash
./mvnw package -q
```

This produces `target/toggl-mcp-1.0.0-SNAPSHOT-runner.jar`.

## Run the server

```bash
java -jar target/toggl-mcp-1.0.0-SNAPSHOT-runner.jar
```

The server starts on port 8080 by default. Override with:

```bash
java -Dquarkus.http.port=9090 -jar target/toggl-mcp-1.0.0-SNAPSHOT-runner.jar
```

## Authentication

Each connecting user passes their own Toggl API token via a standard HTTP
`Authorization` header:

```
Authorization: Bearer <your-toggl-api-token>
```

The server reads this header on every request. No shared token or server-side
configuration is needed.

## Connect Claude Code

Add the following block to your Claude Code MCP config
(`~/.claude/mcp.json` on macOS/Linux, `%APPDATA%\Claude\mcp.json` on Windows):

```json
{
  "mcpServers": {
    "toggl": {
      "type": "sse",
      "url": "http://localhost:8080/mcp/sse",
      "headers": {
        "Authorization": "Bearer your_toggl_api_token_here"
      }
    }
  }
}
```

Replace `localhost:8080` with your deployed server URL when running in the cloud.

## Deploy to the cloud

The server is a standard Quarkus HTTP application. Any platform that can run a JAR or
container works:

**JVM mode (any server/PaaS):**
```bash
./mvnw package -q
java -jar target/toggl-mcp-1.0.0-SNAPSHOT-runner.jar
```

**Container (Docker/Podman):**
```bash
./mvnw package -Dquarkus.container-image.build=true -q
docker run -p 8080:8080 com.lunatech/toggl-mcp:1.0.0-SNAPSHOT
```

**Native image (fastest startup, lowest memory):**
```bash
./mvnw package -Pnative -q
./target/toggl-mcp-1.0.0-SNAPSHOT-runner
```

## Test with MCP Inspector

Start the inspector:

```bash
npx @modelcontextprotocol/inspector
```

The CLI prints a URL with a session token — open that exact URL (e.g.
`http://localhost:6274/?MCP_PROXY_AUTH_TOKEN=...`). Do not navigate to
`http://localhost:6274` without the token.

In the browser UI:

1. **Transport Type:** SSE
2. **URL:** `http://localhost:8080/mcp/sse`
3. **Connection Type:** Proxy _(required — Direct mode hits browser CORS restrictions that the SSE endpoint does not satisfy)_
4. Expand **Authentication**, click **+ Add**, set header name `Authorization` and value `Bearer <your-toggl-api-token>`
5. Click **Connect**

## Usage examples in Claude

Once connected you can ask Claude things like:

- "Start a timer on the Legacy modernization project for daily standup"
- "What have I tracked today?"
- "Give me a summary report for last week grouped by project"
- "Stop my current timer"
- "Show me the detailed report for May 2024"
