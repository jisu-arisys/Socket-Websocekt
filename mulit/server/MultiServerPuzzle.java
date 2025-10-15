package multi.mulit.server;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.LinkedHashMap;

//빙고 서버
//주의!! try-with-resource 사용금지!
public class MultiServerPuzzle {
    private int threadNumber = 1;
    private ServerSocket serverSocket;

    public MultiServerPuzzle(ServerSocket serverSocket) {
        this.serverSocket = serverSocket;
    }

    public void serverOpen(){
            while (!serverSocket.isClosed()) {
                try{
                    Socket playerSocket = serverSocket.accept();
                    System.out.println("[info] 플레이어 입장 : c" + threadNumber + "_" + playerSocket.getLocalPort());

                    AcceptPlayer player = new AcceptPlayer(playerSocket, threadNumber++);

                    Thread thread = new Thread(player);
                    thread.start();

                } catch (IOException e) {
                    e.printStackTrace();
                    System.out.println("[error] player socket connection is failed \n close All socket.Player Socket connection");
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

    public class AcceptPlayer implements Runnable {
        //main : server socket 실행, accept되는 player socket Thread 관리
        public static ArrayList<AcceptPlayer> players = new ArrayList<AcceptPlayer>();
        public static LinkedHashMap<String,String> turn = new LinkedHashMap<String,String>();
        private int threadNumber = -1;
        private String playerID = "undefined";

        private Socket socket = null;
        private BufferedWriter out;
        private BufferedReader in;

        private StringBuilder sb= new StringBuilder();



        public AcceptPlayer(Socket socket, int threadNumber) {
            this.threadNumber = threadNumber;
            try {
                this.socket = socket;
                in = new BufferedReader(new InputStreamReader(socket.getInputStream(),"UTF-8"));
                out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
//                    System.out.println("AcceptPlayer _ socket connected" + threadNumber);
                playerID = in.readLine().split(" : ")[1];
                players.add(this);
                String hostAddr = java.net.InetAddress.getLocalHost().getHostAddress();
                System.out.println(hostAddr);
                writeMsg("\n[server]" + playerID + "가 입장하였습니다. 총 인원 " + players.size() + "명");

            } catch (IOException io) {
                io.printStackTrace();
                System.out.println("[error] in out Stream creating is failed" + threadNumber);
                closeEveryThing(socket, in, out);
            }
        }

        private void closeEveryThing(Socket socket, BufferedReader in, BufferedWriter out) {
            removePlayer();
            plugOffPlayer();
            try {
                if (in != null) {
                    in.close();
                }
                if (out != null) {
                    out.close();
                }
                if (socket != null) {
                    socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Override
        public void run() {
            String inMsg = null;

                try {
                    while (socket.isConnected()) {
                        inMsg = in.readLine();

                        if (inMsg.equals("bye")){
                            removePlayer();
                            break;
                        }

                        if (inMsg.length() > 0) {
                            checkMsg(inMsg);
                        }
                    }

                    closeEveryThing(socket, in, out);
                } catch (IOException e) {
                    System.out.println("[error] AcceptPlayer run " + threadNumber);
                    closeEveryThing(socket, in, out);
                }

            System.out.println("\n[server] " + playerID + " 연결 종료");
        }

        public void allMsg(String serverMsg){
            for(AcceptPlayer player : players){
                try {
                        player.out.write("\n"+serverMsg);
                        player.out.newLine();
                        player.out.flush();
                } catch (IOException e) {
                    closeEveryThing(socket, in, out);
                }
            }
            System.out.println(serverMsg);

        }

        public void oneMsg(String one, String serverMsg){
            for(AcceptPlayer player : players){
                if(player.playerID.equals(one)){
                    try {
                        player.out.write("\n"+serverMsg);
                        player.out.newLine();
                        player.out.flush();
                    } catch (IOException e) {
                        closeEveryThing(socket, in, out);
                    }
                }
            }
            System.out.println("[one]" + this.playerID +">" + one + ":" + serverMsg);
        }
        public void writeMsg(String inMsg) {
            for (AcceptPlayer player : players) {
                try {
                    if (!player.playerID.equals(this.playerID)) {
                        player.out.write("\n"+inMsg);
                        player.out.newLine();
                        player.out.flush();
                    } else {
                        System.out.println("[chat]" + inMsg);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    System.out.println("[error] writeMsg " + threadNumber + " : " + playerID);
                    closeEveryThing(socket, in, out);
                }
            }
        }

        public void removePlayer() {
            players.remove(this);
            writeMsg("\n[server] 플레이어 " + playerID + "가 게임을 퇴장하였습니다.");
        }

        public void plugInPlayer(){
            turn.put(playerID,"");
            writeMsg("\n[server]" + playerID + "가 준비되었습니다." + turn.size() + "/" + players.size());
            if(turn.size()>1 && turn.size() == players.size()){
                allMsg("\n[server] 모든 플레이어 준비되었습니다. 게임을 시작합니다.");
                System.out.println(turn.toString());
                passTurn(true);
            }
        }
        public void plugOffPlayer(){
            turn.remove(playerID);
        }

        public void checkMsg(String inMsg) {
            //k : clientID : keyword
            String op = inMsg.split(" : ")[0];
            String keywordOrBingoOrPrint = inMsg.split(" : ",2)[1];
            char option = op.charAt(0);

            if(keywordOrBingoOrPrint.length()>0){
                switch (option){
                    case 's': plugInPlayer(); break;
                    case 'k': writeMsg("k : " + playerID + " : "+ keywordOrBingoOrPrint);
                        passTurn(false); break;
                    case 'b': writeMsg(playerID + " : "+ keywordOrBingoOrPrint); break;
                    case 'p': writeMsg(putBingoPrinting(keywordOrBingoOrPrint)); break;
                    case 'o': plugOffPlayer(); break;
                    default : writeMsg(keywordOrBingoOrPrint);
                }
            }
        }

        public String putBingoPrinting(String printing){
            //한명의 빙고 변경
            turn.put(playerID,printing);

            //모든 플레이어 빙고 출력
            for(String value : turn.values()){
            sb.append(value);
            }

            return sb.toString();
        }

        public void passTurn(boolean first) {

            //본인 다음차례 플레이를 찾음
            String nextTurn = "";
            boolean next = false;

            //첫번째
            if(first){
                nextTurn = turn.keySet().toArray()[0].toString();
                next=true;
            }

            while (next==false) {
                for (String player : turn.keySet()) {
                    if (next) {
                        nextTurn = player;
                        break;
                    }
                    if (player.equals(playerID)) {
                        next = true;
                    }
                }
            }
            System.out.println("turn is " + nextTurn + "'s");
            //해당 플레이어에게 turn 을 알림
            oneMsg(nextTurn, "t : ");
        }

    }

}
