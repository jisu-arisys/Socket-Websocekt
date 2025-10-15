package multi.mulit.client;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        System.out.print("ID를 입력하세요");
        String id = sc.nextLine();

        Socket cSocket = new Socket("localhost",8778);
        System.out.println("[info] " + InetAddress.getLocalHost().getHostAddress());
        System.out.println("[server] hello " + id + ", Welcome chat");

        MultiClient mc = new MultiClient(id, cSocket);
            mc.listenForMessage(); //thread
            mc.sendMessage(); //함수


//        Socket cSocket = new Socket("localhost",8080);
//        System.out.println("[info] " + InetAddress.getLocalHost().getHostAddress());
//        System.out.println("[server] hello " + id + ", Welcome chat");
//        System.out.println("[server] if you want bingo game, send me /bingo");
//        MultiClientPuzzle mcp = new MultiClientPuzzle(id, cSocket);
//        mcp.sendText(id);
//        mcp.listenForMessage(); //thread
//        mcp.sendMessage(); //함수

    }

}