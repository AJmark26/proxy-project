import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ProxyHandler implements Runnable {

    private Socket clientSocket;
    private Set<String> blockedDomains;

    public ProxyHandler(Socket client, Set<String> blocked) {
        this.clientSocket = client;
        this.blockedDomains = blocked;
    }

    @Override
    public void run() {
        try {
            BufferedInputStream clientIn = new BufferedInputStream(clientSocket.getInputStream());
            BufferedOutputStream clientOut = new BufferedOutputStream(clientSocket.getOutputStream());

            String request = readHeaders(clientIn);
            if (request.isEmpty())
                return;

            String[] lines = request.split("\r\n");
            String requestLine = lines[0];
            String[] parts = requestLine.split(" ");

            String method = parts[0];
            String target = parts[1];

            String host = "";
            for (String line : lines) {
                if (line.toLowerCase().startsWith("host:")) {
                    host = line.substring(5).trim().toLowerCase();
                    break;
                }
            }

            log(clientSocket.getInetAddress().getHostAddress(), host,
                    blockedDomains.contains(host) ? "BLOCKED" : "ALLOWED");

            if (blockedDomains.contains(host)) {
                String response = "HTTP/1.1 403 Forbidden\r\n" +
                        "Content-Length: 0\r\n\r\n";
                clientOut.write(response.getBytes());
                clientOut.flush();
                clientSocket.close();
                return;
            }

            if (method.equalsIgnoreCase("CONNECT")) {
                String[] hp = target.split(":");
                new ConnectTunnel(clientSocket, hp[0], Integer.parseInt(hp[1])).start();
                return;
            }

            forwardHttp(request, host, clientIn, clientOut);

        } catch (Exception e) {
            try {
                clientSocket.close();
            } catch (Exception ignored) {
            }
        }
    }

    private void forwardHttp(String request, String host,
            InputStream clientIn,
            OutputStream clientOut) throws Exception {

        Socket serverSocket = new Socket(host, 80);
        OutputStream serverOut = serverSocket.getOutputStream();
        InputStream serverIn = serverSocket.getInputStream();

        serverOut.write(request.getBytes());
        serverOut.flush();

        byte[] buffer = new byte[4096];
        int bytes;
        while ((bytes = serverIn.read(buffer)) != -1) {
            clientOut.write(buffer, 0, bytes);
            clientOut.flush();
        }

        serverSocket.close();
        clientSocket.close();
    }

    private String readHeaders(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
            buffer.write(b);
            if (buffer.toString().contains("\r\n\r\n"))
                break;
        }
        return buffer.toString();
    }

    private synchronized void log(String clientIP, String host, String action)
            throws IOException {

        BufferedWriter bw = new BufferedWriter(
                new FileWriter("logs/proxy.log", true));

        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new Date());

        bw.write(time + " | " + clientIP + " | " + host + " | " + action);
        bw.newLine();
        bw.close();
    }
}
