package org.example.regex.nfa;

import java.util.HashSet;
import java.util.Set;

public class NfaNode {
    public static final int EPSILON = -1;// both ε
    public static final int CCL = -2; // with input_set
    public static final int EMPTY = -3; // only one ε
    public static final int CHAR = -4; // single char
    public static final int CHAR_ASCII = 127;
    static int statusNumCounter = 0; // 用于生成状态编号
    public int edgeType; // 边的类型
    public char transitionChar;// 单个字符
    public Set<Character> charSet;// 字符集，用于CCL类型的边
    public NfaNode next1;// 下一个状态1
    public NfaNode next2;// 下一个状态2
    public boolean isVisited;
    int NfaNodeStatusNum;
    public NfaNode() {
        this.edgeType = EPSILON;
        this.charSet = null;
//        charSet = new HashSet<>();
        this.next1 = null;
        this.next2 = null;
        this.transitionChar = 0;
        setStatusNum();
        this.isVisited = false;
    }
    private void setStatusNum() {
        this.NfaNodeStatusNum = statusNumCounter++;
    }
    public void setTransitionChar(char c) {
        this.edgeType = CHAR;
        this.transitionChar = c;
    }
    public void setCharSet(Set<Character> set) {
        this.edgeType = CCL;
        this.charSet = new HashSet<>();
        this.charSet.addAll(set);
    }
    public void setDOTSet(){
        this.edgeType = CCL;
        this.charSet = new HashSet<>();
        for(int i=0; i < CHAR_ASCII ; i++){
            charSet.add((char) i);
        }
    }

    @Override
    public String toString(){
        return NfaNodeStatusNum + "('" + edgeType + "')";
    }

}