package com.future.allUtils.utils;

import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class JudgeUtil {

  /*  private static ArrayList<String> questionnaireType = new ArrayList<>();
    static {
        questionnaireType.add("单选题");
        questionnaireType.add("多选题");
        questionnaireType.add("判断题");
    }*/
    private static  int standardScore =60 ;

    public  String judgeSuggestion(int totalScore) {
        if(totalScore >= standardScore){
            return "您的心理很健康";
        }else{
            return "放松心态，积极调整";
        }
    }

}
