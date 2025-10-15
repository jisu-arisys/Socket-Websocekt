package multi.mulit.server;

import java.io.IOException;
import java.net.ServerSocket;

public class Server {
    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(8778);
        MultiServer ms= new MultiServer(server);
        ms.serverOpen();

        System.out.println("서버 종료");
    }

}