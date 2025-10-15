package multi.mulit.client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class MultiClient {
    //volatile 키워드를 추가하게 되면 Main Memory에 저장하고 읽어오기 때문에 변수 값 불일치 문제를 해결 할 수 있습니다.
    //여러 Thread가 write하는 동시작업 상황이라면?
    //synchronized를 통해 변수 read & write의 원자성(atomic)을 보장해야 합니다.
    private volatile boolean stopClient = false;

    private String clientID;
    private Socket cSocket;
    private BufferedReader in;
    private BufferedWriter out;
    private Boolean modeBingo = false;


    public MultiClient(String id, Socket cSocket){
        try{
            this.cSocket = cSocket;
            this.in = new BufferedReader(new InputStreamReader(cSocket.getInputStream()));
            this.out = new BufferedWriter(new OutputStreamWriter(cSocket.getOutputStream()));
            this.clientID = id;

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("[error] MultiClient id & cSocket & creating IO");
            closeEveryThing(cSocket, in, out);
        }

    }

    public void closeEveryThing(Socket socket, BufferedReader in, BufferedWriter out) {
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

            stopClient = true; //send와 read 하나라도 멈추면 같이 종료
        }catch (IOException e){
            System.out.println("[server] closed server");
        }
    }

    public void sendMessage(){
        try {
            out.write(clientID);
            out.newLine();
            out.flush();

            Scanner sc = new Scanner(System.in);

            while (cSocket.isConnected() && stopClient == false) {
                String messageToSend = sc.nextLine();
                out.write(clientID + " : " + messageToSend);
                out.newLine();
                out.flush();

                if(messageToSend.equals("bye")){
                    System.out.println("채팅창을 종료합니다.");
                    closeEveryThing(cSocket,in,out);
                    break;
                }

                if(messageToSend.equalsIgnoreCase("bingo")){
                    System.out.println("빙고게임을 하시겠습니까?");
                    String answer = sc.nextLine();
                    if(answer.equalsIgnoreCase("yes")){


                    }
                }
            }
        } catch(IOException e){
            e.printStackTrace();
            closeEveryThing(cSocket, in, out);
        }
    }

    public void listenForMessage(){
        new Thread(new Runnable() {
            @Override
            public void run() {
                String msgFromGropChat;

                    try {
                        while (cSocket.isConnected() && stopClient == false) {
                        msgFromGropChat = in.readLine();
                        System.out.println(msgFromGropChat);
                        }
                    } catch (IOException e) {
                        closeEveryThing(cSocket, in, out);
                    }
            }
        }).start();
    }
}
