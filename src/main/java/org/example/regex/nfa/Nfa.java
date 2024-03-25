package org.example.regex.nfa;

import java.util.Set;
import java.util.stream.Collectors;
import org.example.regex.nfa.NfaNode;
public class Nfa {
    public NfaNode startNode;
    public NfaNode endNode;
    public Nfa(){
        this.startNode = null;
        this.endNode = null;
    }
    public void concatenate(Nfa nextNfa){
        if(this.endNode != null){
            this.endNode.next1 = nextNfa.startNode;

        } else {
            this.startNode = nextNfa.startNode;
        }
        this.endNode = nextNfa.endNode;
    }
    public void logNfa(){
        if(this.startNode == null){
            System.out.println("StartNode is null");
        }
        if(this.endNode == null){
            System.out.println("EndNode is null");
        }
        if(this.endNode != null && this.startNode != null){
            System.out.println("both existed" + this.startNode + this.endNode);
        }
    }
    public void logSet(Set<Character> inputSet){
        // 使用Stream API将inputSet转换为字符串并打印
        String inputSetAsString = inputSet.stream()
                .map(String::valueOf) // 将每个字符转换为字符串
                .collect(Collectors.joining(", ")); // 用逗号和空格连接

        System.out.println("inputSet: [" + inputSetAsString + "]");
    }
}