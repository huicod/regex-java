package org.example.regex.nfa;


public class NfaPrinter{
    public static void printSingleNfa(Nfa nfa){
        boolean ifNfaNull = (nfa.startNode == null);
        System.out.println("nfa startNode:"+ ifNfaNull);
    }
    // 暂时地打印 nfanode 的信息，后续调整成 .dot 文件以可视化nfa结构
    public static void printNfa(NfaNode startNode){
        if(startNode == null || startNode.isVisited){
            return;
        }
        startNode.isVisited = true;
        if(startNode.next1 != null){
            System.out.println("From: " + startNode.NfaNodeStatusNum + " To: " + startNode.next1.NfaNodeStatusNum + " Edge: " + startNode.edgeType);
            printNfa(startNode.next1);
        }
        if(startNode.next2 != null){
            System.out.println("From: " + startNode.NfaNodeStatusNum + " To: " + startNode.next2.NfaNodeStatusNum + " Edge: " + startNode.edgeType);
            printNfa(startNode.next2);
        }
        if(startNode.next1 == null & startNode.next2 == null){
            System.out.println("Reach to the EndNode : " + startNode.NfaNodeStatusNum);
        }
    }

}
