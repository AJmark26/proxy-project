# Design and Implementation of a Custom Network Proxy Server

## 1. Overview
This project implements a forward HTTP proxy server using Java sockets.  
The proxy accepts client connections, forwards HTTP requests to destination
servers, and relays responses back to clients. Domain-based traffic filtering
and logging are supported. HTTPS CONNECT tunneling is implemented as an
optional extension.

---

## 2. Architecture
The proxy follows a thread-per-connection architecture.

Components:
- Main: Initializes server socket and accepts client connections
- ProxyHandler: Parses requests, applies filtering, and forwards traffic
- ConnectTunnel: Handles HTTPS CONNECT tunneling

---

## 3. Concurrency Model
A thread-per-connection model is used.  
Each incoming client connection is handled by a separate thread, allowing
multiple clients to be served concurrently. This approach is simple and
suitable for moderate workloads.

---

## 4. Request Handling Flow
1. Client connects to proxy
2. HTTP request is read until header terminator (`\r\n\r\n`)
3. Request line and Host header are parsed
4. Host is checked against the blocklist
5. If blocked → return `403 Forbidden`
6. If allowed → forward request to destination server
7. Server response is streamed back to client

---

## 5. Filtering Mechanism
Blocked domains are listed in a plain text file (`blocked_domains.txt`),
one domain per line.  
Domains are normalized to lowercase before comparison.

---

## 6. Logging
For each request, the following information is logged:
- Timestamp
- Client IP address
- Requested host
- Action taken (ALLOWED or BLOCKED)

Logs are written to `logs/proxy.log`.

---

## 7. HTTPS CONNECT Tunneling (Optional Extension)
The proxy supports HTTPS tunneling using the CONNECT method.
After establishing a TCP connection to the target host, the proxy forwards
encrypted data bidirectionally without inspecting it.

---

## 8. Limitations
- No HTTP caching
- No authentication
- No HTTP/2 support
- Connections are closed after a single request

---

## 9. Testing
The proxy was tested using `curl` with explicit proxy configuration.
Both allowed and blocked domains were verified, and concurrent client
requests were tested successfully.
