package multi.mulit.server;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;


//주의!! try-with-resource 사용금지!
public class MultiServer {
    private int threadNumber = 1;
    private ServerSocket serverSocket;

    public MultiServer(ServerSocket serverSocket) {
        this.serverSocket = serverSocket;
    }

    public void serverOpen(){
            while (!serverSocket.isClosed()) {
                System.out.println("start accept " + threadNumber);
//                try (Socket clientSocket = serverSocket.accept()) {
                try{
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("[info] clientSocket started on Thread " + threadNumber
                            + " : " + clientSocket.getLocalPort());
//                    clients.add(clientSocket);

                    AcceptClient client = new AcceptClient(clientSocket, threadNumber);

//                    client.start();
                    Thread thread = new Thread(client);
                    thread.start();

                    System.out.println("done accept " + threadNumber++);

                } catch (IOException e) {
                    e.printStackTrace();
                    System.out.println("[error] client socket connection is failed \n close All socket.Client Socket connection");
                    closeServerSocket();

                }
            }
    }

    public void closeServerSocket(){
            try {
                if(serverSocket !=null){
                    serverSocket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
    }

    public class AcceptClient implements Runnable{
        //main : server socket 실행, accept되는 client socket Thread 관리
        public static ArrayList<AcceptClient> clients = new ArrayList<AcceptClient>();
        private int threadNumber = -1;
        private String clientID = "undefined";

        private Socket socket = null;
        private BufferedWriter out;
        private BufferedReader in;


        public AcceptClient(Socket socket, int threadNumber){
            this.threadNumber = threadNumber;
             try {
                    this.socket = socket;
                    in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
                    System.out.println("AcceptClient _ socket connected" + threadNumber);
                    clientID = in.readLine();
                    clients.add(this);
                    String hostAddr = java.net.InetAddress.getLocalHost().getHostAddress();
                    System.out.println(hostAddr);
                    writeMsg("[server] client " + clientID + " has entered the chat");

                }catch (IOException io){
                    io.printStackTrace();
                    System.out.println("[error] in out Stream creating is failed" + threadNumber);
                    closeEveryThing(socket, in, out);
                }
        }

        private void closeEveryThing(Socket socket, BufferedReader in, BufferedWriter out) {
            removeClient();

            try {
                if(in != null){
                    in.close();
                }
                if(out != null){
                    out.close();
                }
                if(socket != null){
                    socket.close();
                }
            }catch (IOException e){
                e.printStackTrace();
            }
        }

        @Override
        public void run(){
            String inMsg;

            while (socket.isConnected()) {
                try {
                        inMsg = in.readLine();

                        if(inMsg.equals("bye")) removeClient();

                        if(inMsg.length() > 0) writeMsg(inMsg);

                } catch (IOException e) {
                    System.out.println("[error] AcceptClient run " + threadNumber);
                    closeEveryThing(socket, in, out);
                    break;
                }
            }

            System.out.println("[server] " + clientID + " 연결 종료");
        }

        public void writeMsg(String inMsg){
            for(AcceptClient client : clients) {
                try {
                    if (!client.clientID.equals(this.clientID)) {
                        client.out.write(inMsg);
                        client.out.newLine();
                        client.out.flush();
                    } else {
                        System.out.println("[chat]" + inMsg);
                    }
                }catch (IOException e){
                    e.printStackTrace();
                    System.out.println("[error] writeMsg " + threadNumber + " : " + clientID);
                    closeEveryThing(socket, in, out);
                }
            }
        }

        public void removeClient(){
            clients.remove(this);
            writeMsg("[server] client " + clientID + " has left the chat");
        }

    }



}
