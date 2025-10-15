package multi.mulit.client;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Scanner;

public class PuzzleDone {
    //출력을 위한 순서유지를 위해 LinkedHashMap 사용
    //keyword 중복을 막기위해 key에 저장, keyword = 변경불가
    private Scanner sc = new Scanner(System.in);
    private LinkedHashMap<String, String> keywordBinding = new LinkedHashMap<String, String>(9);
    private int printCount = 1;
    private int bingoCount = 0; //빙고누적
    private int[]rows = {0,0,0}; //가로
    private int[]cols = {0,0,0}; //세로
    private int[]cross = {0,0}; //우하향, 좌하향
    private boolean threeBingo = false;

    public PuzzleDone() {
    }

    public void readyBingo() {
        String changeKeyword = "";
        String selectedKeyword;

        System.out.println("빙고게임을 준비합니다");
        printBingo();
        System.out.println("순서대로 키워드를 입력하세요. 예시[good] 공백은 인식하지 않습니다.");

        //입력 : 순차적으로 keyword 채우고, 9칸이 찰때 멈춤
        while (keywordBinding.size() < 9) {
            selectedKeyword = setKeyword();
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

        System.out.println("게임방에 입장하셨습니다. 2인 이상의 방에서 마지막 입장자가 Go를 외치면 게임이 시작됩니다.");
//        System.out.print("do you want to start? : ");
//        if(sc.nextLine().equalsIgnoreCase("GO")){
//
//        }
        System.out.println("game start!");
        while (threeBingo==false) {
            selectedKeyword = validSelectedKey();
            changeOK(selectedKeyword);
            System.out.println("test)" + selectedKeyword);
            int checkIndex = findCheckedNumber(selectedKeyword);
            System.out.println("test)" + checkIndex);
            threeBingo = bingoCheck(checkIndex);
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
    public boolean bingoCheck(int checkIndex) {
        rowAndColCheck(checkIndex);
        crossCheck(checkIndex);

        if(this.bingoCount>2){
            return true;
        }
        return false;
    }

    //가로 세로 누적
    public void rowAndColCheck(int checkIndex){
        //8 / 3의 몫은 2 나머지는 1 : row2 면서 col1
        int row = checkIndex / 3;
        rows[row]++;
        if(rows[row] == 3){
            System.out.println("가로 빙고!");
            bingoCount++;
        }

        int col = checkIndex % 3;
        cols[col]++;
        if(cols[col] == 3){
            System.out.println("세로 빙고!");
            bingoCount++;
        }
    }
    //대각선 누적 : 빙고가 아닐때 만
    public void crossCheck(int checkIndex) {
        int k = checkIndex / 3;
        int i = checkIndex % 3;
        int[] ex = {1,2,3};

        if(cross[0]<3){ //우하향
            if (i == k){
                cross[0]++;
            }
            if(cross[0] ==3){
                System.out.println("대각선 빙고!");
                bingoCount++;
            }
        }

        if(cross[1]<3) { //좌하향
            if (ex[i] == k){
                cross[1]++;
            }
            if(cross[1] ==3){
                System.out.println("대각선 빙고!");
                bingoCount++;
            }
        }
    }

    //keyword 위치 찾기
    public int findCheckedNumber(String selectedKeyword){
        int checkIndex= 0;
        System.out.println("test)" + selectedKeyword);

        for(String key : keywordBinding.keySet()){
            if(key.equalsIgnoreCase(selectedKeyword)){
                return checkIndex;
            }
            checkIndex++;
        }

        return checkIndex;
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
            System.out.println("test)" + splitString);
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
                System.out.println("test)"+keywordBinding.entrySet());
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
        System.out.print("키워드 : ");
        keyword = sc.nextLine();
        return keyword;
    }

    //빙고판 출력
    public void printBingo(){
        keywordBinding.forEach((key, value) -> {
            if(value.length()>0){
                System.out.print("|" + value + "\t");
            }else {
                System.out.print("|" + key + "\t");
            }

            if (printCount % 3 == 0 || printCount == keywordBinding.size()) {
                System.out.println("|");
            }
            printCount++;
        });

        printCount=1;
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

    public static void main(String[] args) {
        PuzzleDone pz = new PuzzleDone();
        pz.readyBingo();
    }



}
