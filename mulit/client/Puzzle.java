package multi.mulit.client;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Scanner;

public class Puzzle {
    //출력을 위한 순서유지를 위해 LinkedHashMap 사용
    //keyword 중복을 막기위해 key에 저장, keyword = 변경불가
    private Scanner sc = new Scanner(System.in);
    private int printCount = 1;
    private int[]rows = {0,0,0}; //가로
    private int[]cols = {0,0,0}; //세로
    private int[]cross = {0,0}; //우하향, 좌하향
    private String changeKeyword = "";
    private String selectedKeyword;


    LinkedHashMap<String, String> keywordBinding = new LinkedHashMap<String, String>(9);
    int bingoCount = 0; //빙고누적
    boolean threeBingo = false;

    public Puzzle() {

    }

    public boolean readyBingo(Scanner sc) {
        System.out.println("빙고게임을 준비합니다");
        printBingo();
        System.out.println("순서대로 키워드를 입력하세요. 예시[good] 공백은 인식하지 않습니다.");

        //입력 : 순차적으로 keyword 채우고, 9칸이 찰때 멈춤
        while (keywordBinding.size() < 9) {
            selectedKeyword = setKeyword();
            //기본값
            if(selectedKeyword.equals("/R")){
                setRandom();
                break;
            }

            if (!duplicateKeyword(selectedKeyword)) {
                inBordKeyword(selectedKeyword, "");
            } else {
                System.out.println("중복된 키워드 입니다.");
            }
            printBingo();
        }

        //삭제 후 재입력 : keyword or number 입력, 변경할 keyword 입력
        while (startOrReturn()) {
            System.out.println("삭제할 칸을 선택하고, 맨 뒤에 추가될 키워드를 입력하세요");
            selectedKeyword = validSelectedKey();
            changeKeyword = setKeyword();
            removeAndInBordKeyword(selectedKeyword, changeKeyword);
        }
        return true;
    }

    public void startBingo(){
        StringBuilder sb = new StringBuilder();

//        System.out.println("게임방에 입장하셨습니다. 2인 이상의 방에서 마지막 입장자가 Go를 외치면 게임이 시작됩니다."
//                + "\n 채팅을 원하시면 /c 와 함께 입력하세요");
//        System.out.print("do you want to start? : ");
//        if(sc.nextLine().equalsIgnoreCase("GO")){
//        }
        System.out.println("game start!");
        while (threeBingo==false) {
            selectedKeyword = validSelectedKey();
            changeOK(selectedKeyword);
            int checkIndex = findCheckedNumber(selectedKeyword);
            sb.append(bingoCheck(checkIndex));
            printBingo();
            System.out.println("나의 빙고 갯수 :" + bingoCount);
        }

        System.out.println("complete bingo! 게임을 종료합니다");

    }

    //재입력 여부
    public boolean startOrReturn() {
        printBingo();
        System.out.println("다시 입력하려면 R, 게임을 시작하려면 S를 입력하세요");
        boolean starting = false;
        String in = sc.nextLine();

        if (in.equalsIgnoreCase("S")) {
            starting = false;
        } else {
            starting = true;
        }
        return starting;
    }

    //빙고 여부
    public String bingoCheck(int checkIndex) {
        StringBuilder sb = new StringBuilder();

        rowAndColCheck(checkIndex, sb);
        crossCheck(checkIndex, sb);

        if(this.bingoCount>2){
            threeBingo =  true;
            sb.append("3빙고 달성!");
        }

        String text = sb.toString();
        System.out.println(text);
        return text;
    }

    //가로 세로 누적
    public String rowAndColCheck(int checkIndex, StringBuilder sb){
        //8 / 3의 몫은 2 나머지는 1 : row2 면서 col1
        int row = checkIndex / 3;
        rows[row]++;
        if(rows[row] == 3){
            bingoCount++;
            sb.append("가로 빙고!");
        }

        int col = checkIndex % 3;
        cols[col]++;
        if(cols[col] == 3){
            sb.append("세로 빙고!");
            bingoCount++;
        }
        return sb.toString();
    }

    //대각선 누적 : 빙고가 아닐때 만
    public void crossCheck(int checkIndex, StringBuilder sb) {
        int k = checkIndex / 3;
        int i = checkIndex % 3;
        int[] ex = {2,1,0};

        if(cross[0]<3){ //우하향
            if (i == k){
                cross[0]++;
            }
            if(cross[0] ==3){
                sb.append("대각선 빙고!");
                bingoCount++;
            }
        }

        if(cross[1]<3) { //좌하향
            if (ex[i] == k){
                cross[1]++;
            }
            if(cross[1] ==3){
                sb.append("대각선 빙고!");
                bingoCount++;
            }
        }
    }

    //keyword 위치 찾기
    public int findCheckedNumber(String selectedKeyword){
        int checkIndex= 0;
        for(String key : keywordBinding.keySet()){
            if(key.equalsIgnoreCase(selectedKeyword)){
                return checkIndex;
            }
            checkIndex++;
        }

        return checkIndex;
    }

    //check
    public boolean checkMatch(String input){
        Iterator<String> keyIterator = keywordBinding.keySet().iterator();
        String selectedKey = "";
        boolean match = false;


        String splitString =input.replaceAll("[^0-9]", "");

        if(splitString.length()>0){
            Integer splitNumber = Integer.parseInt(splitString);
            //1. 칸번호 1~9 사이 숫자 입력인 경우 일치하는 key 찾기
            if(splitNumber >0 && splitNumber<10){
                for(int i=1; i<=splitNumber; i++){
                    selectedKey = keyIterator.next();
                    match = true;
                }
            }else{
                //숫자 키워드인 경우 key 일치여부
                System.out.println("test)" + input);
                if(keywordBinding.containsKey(input)) {
                    selectedKey = input;
                    match = true;
                }
            }

        } else if (splitString.length()==0){
//                System.out.println("test)"+keywordBinding.entrySet());
            //키워드 일치여부
            if(keywordBinding.containsKey(input)) {
                selectedKey = input;
                match = true;
            }
        }

        if(match == false){
            System.out.println("un Match.");
        }
        return match;
    }

    //위치선택
    public String validSelectedKey(){
        String input;
        String splitString;
        Integer splitNumber;
        String selectedKey = null;
        Iterator<String> keyIterator = keywordBinding.keySet().iterator();

        boolean running = true;
        while (running == true) {
            System.out.print("칸 번호 or 키워드 : ");
            input = sc.nextLine();

            splitString =input.replaceAll("[^0-9]", "");
            if(splitString.length()>0){
                splitNumber = Integer.parseInt(splitString);
                //1. 칸번호 1~9 사이 숫자 입력인 경우 일치하는 key 찾기
                if(splitNumber >0 && splitNumber<10){
                    for(int i=1; i<=splitNumber; i++){
                            selectedKey = keyIterator.next();
                            running = false;
                    }
                }else{
                //숫자 키워드인 경우 key 일치여부
                    System.out.println("test)" + input);
                    if(keywordBinding.containsKey(input)) {
                        selectedKey = input;
                        running = false;
                    }
                }

            } else if (splitString.length()==0){
//                System.out.println("test)"+keywordBinding.entrySet());
                //키워드 일치여부
                if(keywordBinding.containsKey(input)) {
                    selectedKey = input;
                    running = false;
                }
            }

            if(running == true){
            System.out.println("칸번호 혹은 키워드가 존재하지 않습니다.");
            }
        }
        return selectedKey;
    }

    //키워드입력
    public String setKeyword(){
        String keyword = "";
        do{
        System.out.print("키워드 : ");
        keyword = sc.nextLine();
        }while (keyword.length()==0);
        return keyword;
    }

    //빙고판 출력
    public void printBingo( ){
        StringBuilder sb= new StringBuilder();
        keywordBinding.forEach((key, value) -> {
            if(value.length()>0){
                sb.append("|" + value + "\t");
            }else {
                sb.append("|" + key + "\t");
            }

            if (printCount % 3 == 0 || printCount == keywordBinding.size()) {
                sb.append("|\n");
            }
            printCount++;
        });

        printCount=1;
        System.out.println(sb);
    }
    //빙고판 전송
    public String sendBingo(){
        StringBuilder sb= new StringBuilder();
        sb.append("빙고 갯수 : " + bingoCount + "\n");
        keywordBinding.forEach((key, value) -> {
            if(value.length()>0){
                sb.append("|" + key + "\t");
            }else {
                sb.append("|" + "*" + "\t");
            }

            if (printCount % 3 == 0 || printCount == keywordBinding.size()) {
                sb.append("|\n");
            }
            printCount++;
        });
        printCount=1;

        sb.append("\n\n");
        return sb.toString();
    }

    //입력
    public void inBordKeyword(String keyword, String checkOK){
        if(duplicateKeyword(keyword)){
            System.out.println("이미 존재하는 키워드 입니다.");
        }
        keywordBinding.put(keyword,checkOK);
    }
    //key 삭제 후 뒷편에 추가
    public void removeAndInBordKeyword(String selectKey, String changeKeyword ){
        keywordBinding.remove(selectKey);
        inBordKeyword(changeKeyword,"");
    }
    //OK
    public void changeOK(String selectKey){
        if(keywordBinding.replace(selectKey,"OK") ==null){
            System.out.println("칸번호 혹은 키워드가 존재하지 않습니다.");
        }else{
        }
    }

    //키워드 중복체크
    public boolean duplicateKeyword(String in){
        boolean duplicated = false;
        if(keywordBinding.containsKey(in)){
            duplicated = true;
        }
        return duplicated;
    }

    public void setRandom(){
        String[] random = {"a","b","c","d","e","f","g","h","i"};
        for(String key : random){
        keywordBinding.put(key,"");
        }
    }

    public static void main(String[] args) {
        Puzzle pz = new Puzzle();
        if(pz.readyBingo(pz.sc)){
            pz.startBingo();
        }
    }



}
