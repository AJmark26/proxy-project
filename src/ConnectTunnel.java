import java.io.*;
import java.net.*;

public class ConnectTunnel extends Thread {

    private Socket client;
    private String host;
    private int port;

    public ConnectTunnel(Socket client, String host, int port) {
        this.client = client;
        this.host = host;
        this.port = port;
    }

    @Override
    public void run() {
        try {
            Socket server = new Socket(host, port);

            OutputStream clientOut = client.getOutputStream();
            InputStream clientIn = client.getInputStream();
            OutputStream serverOut = server.getOutputStream();
            InputStream serverIn = server.getInputStream();

            clientOut.write(
                    "HTTP/1.1 200 Connection Established\r\n\r\n".getBytes());
            clientOut.flush();

            Thread t1 = new Thread(() -> forward(clientIn, serverOut));
            Thread t2 = new Thread(() -> forward(serverIn, clientOut));

            t1.start();
            t2.start();

            t1.join();
            t2.join();

            client.close();
            server.close();

        } catch (Exception ignored) {
        }
    }

    private void forward(InputStream in, OutputStream out) {
        try {
            byte[] buffer = new byte[4096];
            int bytes;
            while ((bytes = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytes);
                out.flush();
            }
        } catch (Exception ignored) {
        }
    }
}
