import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class Main {

    public static final int PORT = 8888;
    public static Set<String> blockedDomains = new HashSet<>();

    public static void main(String[] args) throws Exception {
        loadBlockedDomains();

        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("[+] Proxy listening on port " + PORT);

        while (true) {
            Socket client = serverSocket.accept();
            new Thread(new ProxyHandler(client, blockedDomains)).start();
        }
    }

    private static void loadBlockedDomains() throws IOException {
        BufferedReader br = new BufferedReader(
                new FileReader("config/blocked_domains.txt"));
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim().toLowerCase();
            if (!line.isEmpty()) {
                blockedDomains.add(line);
            }
        }
        br.close();
    }
}
