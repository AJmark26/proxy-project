Custom Network Proxy Server (Java)
📌 Project Overview

This project implements a forward HTTP proxy server using Java socket programming.
The proxy accepts client TCP connections, forwards HTTP requests to destination servers, relays responses back to clients, and supports domain-based access control.
An HTTPS CONNECT tunneling mechanism is implemented as an optional extension.

Demo Video Link : https://drive.google.com/drive/folders/1WFjF5C2-5M0zuCZQToTuSSmPI0WPypfs?usp=sharing

✨ Features

TCP-based client–proxy–server communication

Concurrent handling of multiple clients (thread-per-connection)

HTTP request parsing and forwarding

Domain-based blocking using a configurable blocklist

Streaming response forwarding (no full buffering)

Request logging with timestamps

HTTPS CONNECT tunneling (full-duplex)

📁 Project Structure
proxy-project/
├── src/
│   ├── Main.java
│   ├── ProxyHandler.java
│   └── ConnectTunnel.java
│
├── config/
│   └── blocked_domains.txt
│
├── logs/
│   └── proxy.log
│
├── docs/
│   └── design.md
│
└── README.md

⚙️ How It Works

The proxy listens on a configurable port (default: 8888)

Each client connection is handled in a separate thread

HTTP headers are read safely until \r\n\r\n

The Host header is extracted and normalized

If the domain is blocked → 403 Forbidden is returned

Otherwise, the request is forwarded to the target server

Server responses are streamed back to the client

For HTTPS requests, the CONNECT method establishes a TCP tunnel

🚫 Domain Blocking

Blocked domains are listed in:

config/blocked_domains.txt


One domain per line

Case-insensitive

Changes take effect after restarting the proxy

Example:

example.com
www.example.com

📝 Logging

All requests are logged in:

logs/proxy.log


Log format:

YYYY-MM-DD HH:MM:SS | Client_IP | Host | ALLOWED/BLOCKED


Example:

2026-01-08 16:53:19 | ::1 | www.google.com:443 | ALLOWED

▶️ How to Compile and Run
1️⃣ Compile

From the project root:

javac src/*.java

2️⃣ Run
java -cp src Main


Expected output:

[+] Proxy listening on port 8888

🧪 Testing
HTTP Test
curl.exe -x http://localhost:8888 http://example.com

Blocking Test
curl.exe -v -x http://localhost:8888 http://example.com


Expected:

HTTP/1.1 403 Forbidden

HTTPS Test (CONNECT)
curl.exe -x http://localhost:8888 https://www.google.com

🔐 HTTPS CONNECT Support

The proxy supports HTTPS using the CONNECT method:

Establishes a TCP tunnel to the destination server

Forwards encrypted data bidirectionally

Does not inspect or modify encrypted traffic

This is implemented as an optional extension.

⚠️ Limitations

No HTTP caching

No authentication

No HTTP/2 support

No subdomain wildcard blocking

Configuration reload requires restart

🎓 Academic Relevance

This project demonstrates:

Socket programming

TCP networking

HTTP protocol fundamentals

Concurrent server design

Real-world proxy behavior

✅ Conclusion

The proxy server successfully fulfills all required specifications, supports concurrent HTTP traffic forwarding, enforces domain-based filtering, and includes HTTPS tunneling as an advanced feature.

👨‍💻 Author
Anuj Kumar
B.Tech (ECE), IIT Roorkee
