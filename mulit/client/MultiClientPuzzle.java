package multi.mulit.client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class MultiClientPuzzle {
    //volatile 키워드를 추가하게 되면 Main Memory에 저장하고 읽어오기 때문에 변수 값 불일치 문제를 해결 할 수 있습니다.
    //여러 Thread가 write하는 동시작업 상황이라면?
    //synchronized를 통해 변수 read & write의 원자성(atomic)을 보장해야 합니다.
    private volatile boolean stopClient = false;

    private String clientID;
    private Socket cSocket;
    private BufferedReader in;
    private BufferedWriter out;
    private Boolean modeBingo = false;

    private boolean myTurn = false;
    private Puzzle pz;
    private Scanner sc = new Scanner(System.in);


    public MultiClientPuzzle(String id, Socket cSocket){
        try{
            this.cSocket = cSocket;
            this.in = new BufferedReader(new InputStreamReader(cSocket.getInputStream(), "UTF-8"));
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

    public synchronized void sendMessage(){
        try {
            while (cSocket.isConnected() && stopClient == false) {
                String messageToSend;
                synchronized (sc) {
                    System.out.print("[chat]");
                    messageToSend = sc.nextLine();

                    //빙고시작
                    if (messageToSend.equalsIgnoreCase("/bingo")) {
    //                    System.out.println("빙고게임을 하시겠습니까?[yes]");
    //                        String answer = sc.nextLine();
    //                        if (messageToSend.equalsIgnoreCase("yes")) {
                        pz = new multi.mulit.client.Puzzle();
                        if(pz.readyBingo(sc)){
                            sendServerStart();
                        }
    //                        }
                        continue;
                    }
                }
                //채팅
                sendText(messageToSend);
                //종료
                if (messageToSend.equals("bye")) {
                    System.out.println("채팅창을 종료합니다.");
                    closeEveryThing(cSocket, in, out);
                    break;
                }

            }
        } catch(IOException e){
            e.printStackTrace();
            closeEveryThing(cSocket, in, out);
        }
    }
    public synchronized void yourTurn(String keyword){
        StringBuilder sb = new StringBuilder();
        try {
            if(pz.threeBingo == false){
                System.out.println("check keyword...");
                if(pz.checkMatch(keyword)){
                    pz.changeOK(keyword);
                    int checkIndex = pz.findCheckedNumber(keyword);
                    sb.append(pz.bingoCheck(checkIndex));
                    sendServerBingo(sb.toString());

                    pz.printBingo();
                    sendServerPrint(pz.sendBingo());
                    System.out.println("나의 빙고 갯수 :" + pz.bingoCount);

                    if(pz.threeBingo){
                        sendServerOver();
                    }
                }else{
                    System.out.println("un match");
                }
            }else{
                System.out.println("already three bingo");
            }
        }catch (IOException io){
            closeEveryThing(cSocket, in, out);
            System.out.println("\n[server] 연결이 종료되었습니다.");
        }

        System.out.println("complete bingo! 게임을 종료합니다");
    }

    public synchronized void myTurn(){
        StringBuilder sb = new StringBuilder();
        String selectedKeyword;
        System.out.println("myTurn, enter");
            try {
                //턴 확인
                if(pz.threeBingo == false){
                    synchronized (sc) {
                        selectedKeyword = pz.validSelectedKey();
                        pz.changeOK(selectedKeyword);
                        sendServerKeyword(selectedKeyword);
                        int checkIndex = pz.findCheckedNumber(selectedKeyword);
                        sb.append(pz.bingoCheck(checkIndex));
                        sendServerBingo(sb.toString());

                        pz.printBingo();
                        sendServerPrint(pz.sendBingo());
                        System.out.println("나의 빙고 갯수 :" + pz.bingoCount);
                        myTurn = false;
                    }

                    if(pz.threeBingo){
                        sendServerOver();
                    }
                }else{
                    System.out.println("already three bingo");
                    sendServerKeyword("e");
                }

            }catch (IOException io){
                closeEveryThing(cSocket, in, out);
                System.out.println("\n[server] 연결이 종료되었습니다.");

            }

            System.out.println("complete bingo! 게임을 종료합니다");

    }

    public void listenForMessage(){
        new Thread(new Runnable() {
            @Override
            public void run() {
                String msgFromGropChat;

                    try {
                        while (cSocket.isConnected() && stopClient == false) {
                        msgFromGropChat = in.readLine();
                            if(msgFromGropChat.length()>0){
                                if(checkMsg(msgFromGropChat)){
                                System.out.println(msgFromGropChat);
                                }
                            }
                        }
                    } catch (IOException e) {
                        closeEveryThing(cSocket, in, out);
                    }
            }
        }).start();
    }

    public boolean checkMsg(String msgFromGropChat) {
        boolean send = false;
        String op = msgFromGropChat.split(" : ")[0];
        char option = op.charAt(0);
        System.out.println(option);
            switch (option) {
                case'k':
                    String keyword = msgFromGropChat.split(" : ", 2)[1];
                    System.out.println(keyword);
                    yourTurn(keyword);
                    break;
                case 't':
                    System.out.println("my turn...");
                    myTurn();
                    System.out.println("turn off");
                    break;
                case '[' : break;
                default : send = true;

            }
        return send;
    }

    //일반채팅
    public void sendText(String messageToSend) throws IOException {
        out.write("c : " +clientID + " : " + messageToSend);
        out.newLine();
        out.flush();
    }

    //빙고게임
    public void sendServerStart() throws IOException {
        out.write( "s : ");
        out.newLine();
        out.flush();
    }
    public void sendServerKeyword(String keyword) throws IOException {
        out.write( "k : " + keyword);
        out.newLine();
        out.flush();
    }
    public void sendServerBingo(String keyword) throws IOException {
        out.write( "b : " + keyword);
        out.newLine();
        out.flush();
    }
    public void sendServerPrint(String keyword) throws IOException {
        out.write("p" + " : " + clientID + "의 " + keyword);
        out.newLine();
        out.flush();
    }
    public void sendServerOver() throws IOException {
        out.write("o : ");
        out.newLine();
        out.flush();
    }

}
