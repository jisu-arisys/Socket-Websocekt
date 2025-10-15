package multi.mulit.server;

import java.io.IOException;
import java.net.ServerSocket;

public class ServerBingo {
    public static void main(String[] args) throws IOException {
        ServerSocket serverPuzzle = new ServerSocket(8080);
        MultiServerPuzzle msp= new MultiServerPuzzle(serverPuzzle);
        msp.serverOpen();
        System.out.println("서버 종료");
    }

}