package org.example.regex.dfa;

import java.util.*;
import java.util.stream.Collectors;

public class DfaPrinter{
    public static void printDfa(DfaNode startNode){
        if(startNode == null){
            return;
        }
        Queue<DfaNode> queue = new LinkedList<>();
        Set<DfaNode> visited = new HashSet<>();
        queue.add(startNode);
        visited.add(startNode);
        while(!queue.isEmpty()){
            DfaNode currentNode = queue.poll();
            System.out.println("DfaNode #"+currentNode.DfaNodeStatusNum+ " [" + (currentNode.isAccepted ? "Accepted" : "Not accepted") + "]");
            for(Map.Entry<Set<Character>, DfaNode> entry : currentNode.transitions.entrySet()) {
                DfaNode targetNode = entry.getValue();
                Set<Character> targetCharSet = entry.getKey();
                System.out.println("From DfaNode #"+currentNode.DfaNodeStatusNum+" to DfaNode #"+targetNode.DfaNodeStatusNum);
                String charSetAsString = targetCharSet.stream()
                        .map(String::valueOf) // 将每个字符转换为字符串
                        .collect(Collectors.joining(", "));
                System.out.println("edge charSet: [" + charSetAsString + "]");
                if(!visited.contains(targetNode)){
                    queue.add(targetNode);
                    visited.add(targetNode);
                }
            }
        }
    }

}