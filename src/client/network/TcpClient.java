package client.network;

import common.request.ExitRequest;
import common.request.Request;
import common.response.Response;
import java.io.*;
import java.net.Socket;

public class TcpClient {
    private final String host;
    private final int port;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public TcpClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws IOException {
        socket = new Socket(host, port);
        socket.setReceiveBufferSize(65536);
        socket.setSendBufferSize(65536);

        // Важен порядок: сначала OutputStream, потом InputStream
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
        System.out.println("Соединение установлено");
    }

    public Response sendRequest(Request request) throws IOException, ClassNotFoundException {
        System.out.println("Отправка команды: " + request.getCommandType());
        out.writeObject(request);
        out.flush();
        System.out.println("Команда отправлена, ожидание ответа...");
        Response response = (Response) in.readObject();
        System.out.println("Ответ получен");
        return response;
    }

    public void disconnect() {
        try {
            if (out != null) {
                out.writeObject(new ExitRequest());
                out.flush();
            }
        } catch (IOException e) {
        }
        try { if (in != null) in.close(); } catch (IOException e) {}
        try { if (out != null) out.close(); } catch (IOException e) {}
        try { if (socket != null) socket.close(); } catch (IOException e) {}
    }

    public String getHost() { return host; }
    public int getPort() { return port; }
}