package multi.mulit.client;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Scanner;
import java.util.Set;

public class PuzzleLinked {
    //출력을 위한 순서유지를 위해 LinkedHashMap 사용
    private Scanner sc = new Scanner(System.in);
    private LinkedHashMap<String,String> keywordBinding = defaultBord();
    int max = 9;
    int count;

    public PuzzleLinked(){
    }

    public void readyBingo() {
        String selectedBlock;
        String selectedKeyword;
        String send;

        System.out.println("빙고게임을 준비합니다");
        printBingo();
        System.out.println("칸의 번호와 키워드를 입력하세요. 예시 [3] [good] 공백은 인식하지 않습니다.");

        do{
            for(int i=0; i < max; i++){
            selectedBlock = setNumber(i);
            selectedKeyword = setKeyword();
            send = selectedBlock + " : " + selectedKeyword;
            System.out.println("입력 내용 : " + send);
            changeBordKeywordFromNumber(selectedBlock, selectedKeyword);
            printBingo();
            }

        System.out.println("다시 입력하려면 R, 게임을 시작하려면 S를 입력하세요");
        }while(startOrReturn());

    }

    public boolean startOrReturn(){
        boolean starting = false;
        String in = sc.nextLine();

        if(in.equalsIgnoreCase("R")){
            starting = true;
            this.max = 1;
        }else{
            starting = false;
        }
        return starting;
    }

    public String setNumber(int forIndex){
        boolean running = true;
        String input;
        String splitNumber;
        String blockNumber = String.valueOf(forIndex);

        while (running == true) {
            System.out.print("칸 번호 : ");
            input = sc.nextLine();

            splitNumber = input.replaceAll("[^0-9]", "");

//            try {
//                blockNumber = Integer.parseInt(splitNumber);
                blockNumber = splitNumber;

//                if(blockNumber >0 && blockNumber<10){
                if(blockNumber.length()==1){
                    running = false;
                }else{
                    System.out.print( splitNumber + "번을 입력하셨습니다. 다시 입력하세요.");
                }
//            } catch (NumberFormatException n) {
//                //"the string does not contain a parsable integer."
//            }
        }
        return blockNumber;
    }

    public String setKeyword(){
        String keyword = "";
        System.out.print("키워드 : ");
        keyword = sc.nextLine();
        return keyword;
    }

    public void printBingo(){
//        Iterator<String> keyIterator = keywordBinding.keySet().iterator();
//        Iterator<String> valueIterator = keywordBinding.values().iterator();
        count = 1;

//        while (keyIterator.hasNext()) {
//            String index = keyIterator.next();
//            String keywordCheckedOK = valueIterator.next();
//        }

        keywordBinding.forEach((key, value) -> {
            if(value.length()>0){
                System.out.print("|" + value + "\t");
            }else {
                System.out.print("|" + key + "\t");
            }

            if (count++ % 3 == 0) {
                System.out.println("|");
            }
        });
    }

    public LinkedHashMap<String, String> defaultBord(){
        //index , keyword
        String[] indexing = {"1","2","3","4","5","6","7","8","9"};
        LinkedHashMap<String, String> keywordBinding = new LinkedHashMap<String, String>();

        for(String index: indexing){
            keywordBinding.put(index, "");
        }
        return keywordBinding;
    }

    public void changeBordKeywordFromNumber(String selectKey, String changeKeyword ){
        if(keywordBinding.replace(selectKey,changeKeyword) ==null){
            System.out.println("칸번호 혹은 키워드가 존재하지 않습니다.");
        }
    }

    public String selectColumn(int forIndex){
        boolean running = true;
        String input;
        String blockNumber = String.valueOf(forIndex);

//        Iterator<String> keyIterator = keywordBinding.keySet().iterator();
//        Iterator<String> valueIterator = keywordBinding.values().iterator();

        Set<String> keyset = keywordBinding.keySet();
        Collection<String> values = keywordBinding.values();

        while (running == true) {
            System.out.print("칸 번호 or 키워드 : ");
            input = sc.nextLine();

            if(values.contains(input)){
//                changeBordKeywordFromNumber(keywordBinding.);
            }else {
                blockNumber = input.replaceAll("[^0-9]", "");
                if(blockNumber.length()==1){
                    running = false;
                }else{
                    System.out.println("칸번호 혹은 키워드가 존재하지 않습니다.");
                }
            }
        }
        return blockNumber;    }

    public static void main(String[] args) {
        PuzzleLinked pz = new PuzzleLinked();
        pz.readyBingo();
    }


}
