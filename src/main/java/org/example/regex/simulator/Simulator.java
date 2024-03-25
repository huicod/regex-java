package org.example.regex.simulator;

import java.util.*;
import java.util.stream.Collectors;

import org.example.regex.dfa.*;
import org.example.regex.nfa.*;

import org.example.regex.nfa2dfa.*;


import static org.example.regex.nfa2dfa.Nfa2Dfa.*;

public class Simulator {
    private Dfa dfa;
    private Nfa nfa;
    public Simulator(Dfa dfa){
        this.dfa = dfa;
    }
    public Simulator(Nfa nfa){
        this.nfa = nfa;
    }
    public Simulator(){
        this.dfa = null;
        this.nfa = null;
    }
    public boolean match_Dfa(String input) {
        DfaNode currentNode = dfa.startNode;
        for (char c : input.toCharArray()) {
            DfaNode nextNode = null;
            for (Map.Entry<Set<Character>, DfaNode> transition : currentNode.transitions.entrySet()) {
                if (transition.getKey().contains(c)) {
                    nextNode = transition.getValue();
                    break;
                }
            }
            if (nextNode == null) {
                return false; // 如果没有找到对应的转换，表示这个字符串不被接受
            }
            currentNode = nextNode;
        }
        return currentNode.isAccepted; // 如果最终状态是接受状态，则字符串被接受
    }

    public boolean match_Nfa(String input) {
        Set<NfaNode> currentStates = s_closure(nfa.startNode);
        for (char c : input.toCharArray()) {
            currentStates = move(currentStates, c);
            currentStates = T_closure(currentStates);
        }
        for (NfaNode node : currentStates) {
            if (node == nfa.endNode) {
                return true; // 如果任一最终状态是接受状态，则字符串被接受
            }
        }
        return false; // 否则，字符串不被接受
    }

    public static String toDotFormat(Dfa dfa) {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph DFA {\n");
        sb.append("  rankdir=LR;\n");
        sb.append("  node [shape = doublecircle]; ");

        // 标记接受状态
        for (DfaNode node : getAllNodes(dfa.startNode)) {
            if (node.isAccepted) {
                sb.append(node.DfaNodeStatusNum + " ");
            }
        }
        sb.append(";\n");
        sb.append("  node [shape = circle];\n");

        // 转换
        Set<DfaNode> visited = new HashSet<>();
        Queue<DfaNode> queue = new LinkedList<>();
        queue.add(dfa.startNode);
        visited.add(dfa.startNode);

        while (!queue.isEmpty()) {
            DfaNode currentNode = queue.poll();
            for (Map.Entry<Set<Character>, DfaNode> entry : currentNode.transitions.entrySet()) {
                DfaNode targetNode = entry.getValue();
                String label = entry.getKey().stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                sb.append("  ").append(currentNode.DfaNodeStatusNum).append(" -> ").append(targetNode.DfaNodeStatusNum).append(" [label=\"").append(label).append("\"];\n");
                if (!visited.contains(targetNode)) {
                    visited.add(targetNode);
                    queue.add(targetNode);
                }
            }
        }

        sb.append("}\n");
        return sb.toString();
    }


}
