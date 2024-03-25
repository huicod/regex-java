package org.example.regex.nfa2dfa;

import org.example.regex.dfa.*;
import org.example.regex.nfa.*;


import java.util.*;
import java.util.stream.Collectors;

import static org.example.regex.nfa.NfaNode.CHAR_ASCII;

public class Nfa2Dfa {
    private Nfa nfa;
    // s表示NFA的单一状态
    public static Set<NfaNode> s_closure(NfaNode startNode){
        Set<NfaNode> closure = new HashSet<>();
        Stack<NfaNode> stack = new Stack<>();
        stack.push(startNode);
        // 使用stack 避免用递归
        while(!stack.isEmpty()){
            NfaNode current = stack.pop();
            closure.add(current);
            if(current.edgeType == NfaNode.EPSILON) {
                if(current.next1 != null && !closure.contains(current.next1)){
                    stack.push(current.next1);
                }
                if(current.next2 != null && !closure.contains(current.next2)){
                    stack.push(current.next2);
                }
            }
        }
        return closure;
    }
    // T表示NFA的状态集合
    public static Set<NfaNode> T_closure(Set<NfaNode> startNodes){

        Set<NfaNode> closure = new HashSet<>();
        for (NfaNode tempNode : startNodes){

            closure.addAll(s_closure(tempNode));
        }
        return closure;
    }
    // 表示从 T 经过 标号 a 到的状态集合 T'
    public static Set<NfaNode> move(Set<NfaNode> state, char symbol) {
        Set<NfaNode> moveSet = new HashSet<>();
        for (NfaNode node : state) {
            if (node.edgeType == NfaNode.CHAR && node.transitionChar == symbol) {
                // 对于单个字符的转移，直接比较transitionChar和symbol
                if (node.next1 != null) moveSet.add(node.next1);
            } else if (node.edgeType == NfaNode.CCL && node.charSet != null && node.charSet.contains(symbol)) {
                // 对于字符集的转移，检查charSet是否包含symbol
                if (node.next1 != null) moveSet.add(node.next1);
            }
        }
        return T_closure(moveSet);
    }

    public Dfa convert_to_Dfa(Nfa nfa){
        Set<Set<NfaNode>> visitedStates = new HashSet<>();
        Map<Set<NfaNode>, DfaNode> stateMapping = new HashMap<>();
        Queue<Set<NfaNode>> queue = new LinkedList<>();

        Set<NfaNode> startClosure = s_closure(nfa.startNode);
        DfaNode startDfaNode = new DfaNode(startClosure);
        Dfa dfa = new Dfa(startDfaNode);

        queue.add(startClosure);
        visitedStates.add(startClosure);
        stateMapping.put(startClosure, startDfaNode);

        while (!queue.isEmpty()) {
            Set<NfaNode> currentState = queue.poll();
            DfaNode currentDfaNode = stateMapping.get(currentState);
            for (char c = 0; c < CHAR_ASCII; c++) {
                Set<NfaNode> newState = move(currentState, c);
                if (!newState.isEmpty()) {
                    DfaNode targetDfaNode;
                    if (!visitedStates.contains(newState)) {
                        targetDfaNode = new DfaNode(newState);
                        queue.add(newState);
                        visitedStates.add(newState);
                        stateMapping.put(newState, targetDfaNode);
                    } else {
                        targetDfaNode = stateMapping.get(newState);
                    }
                    currentDfaNode.addTransition(c, targetDfaNode);
                }
            }


        }
        for (Map.Entry<Set<NfaNode>, DfaNode> entry : stateMapping.entrySet()) {
            if (entry.getKey().contains(nfa.endNode)) {
                entry.getValue().isAccepted = true;
            }
        }
        return dfa;
    }
    // Hopcroft
    public Dfa minimizeDfa(Dfa dfa) {
        // 初始化：分为接受状态和非接受状态两个分区
        Set<DfaNode> acceptedStates = new HashSet<>();
        Set<DfaNode> nonAcceptedStates = new HashSet<>();
        for (DfaNode node : getAllNodes(dfa.startNode)) {
            if (node.isAccepted) {
                acceptedStates.add(node);
            } else {
                nonAcceptedStates.add(node);
            }
        }

        Set<Set<DfaNode>> partitions = new HashSet<>();
        partitions.add(acceptedStates);
        partitions.add(nonAcceptedStates);

        Queue<Set<DfaNode>> workQueue = new LinkedList<>();
        workQueue.add(acceptedStates);
        workQueue.add(nonAcceptedStates);

        while (!workQueue.isEmpty()) {
            Set<DfaNode> currentPartition = workQueue.poll();
            // 对每个字符a，看看它是否能够分割其他的分区
            for (char a = 0; a < CHAR_ASCII; a++) {
                final char aFinal = a;
                // 找到在字符a下可以转移到currentPartition中任意状态的所有状态
                Set<DfaNode> movingToCurrentPartition = getAllNodes(dfa.startNode).stream()
                        .filter(node -> node.transitions.entrySet().stream()
                                .anyMatch(e -> e.getKey().contains(aFinal) && currentPartition.contains(e.getValue())))
                        .collect(Collectors.toSet());

                // 分割其他分区
                Set<Set<DfaNode>> newPartitions = new HashSet<>();
                Set<Set<DfaNode>> partitionsToRemove = new HashSet<>();
                for (Set<DfaNode> partition : partitions) {
                    Set<DfaNode> part1 = partition.stream()
                            .filter(movingToCurrentPartition::contains)
                            .collect(Collectors.toSet());
                    Set<DfaNode> part2 = partition.stream()
                            .filter(node -> !movingToCurrentPartition.contains(node))
                            .collect(Collectors.toSet());

                    if (!part1.isEmpty() && !part2.isEmpty()) {
                        newPartitions.add(part1);
                        newPartitions.add(part2);
                        partitionsToRemove.add(partition);
                        workQueue.remove(partition);
                        // 如果part1或part2是新的，加入工作队列
                        workQueue.add(part1);
                        workQueue.add(part2);
                    }
                }
                partitions.removeAll(partitionsToRemove);
                partitions.addAll(newPartitions);
            }
        }

        return buildMinimizedDfa(partitions, dfa.startNode);
    }
    public Nfa2Dfa(Nfa nfa){
        this.nfa = nfa;
    }
    // 从startNode 开始遍历能够到达的所有DfaNode节点
    public static Set<DfaNode> getAllNodes(DfaNode startNode){
        Set<DfaNode> nodes = new HashSet<>();
        Queue<DfaNode> queue = new LinkedList<>();
        queue.add(startNode);
        while(!queue.isEmpty()){
            DfaNode currentNode = queue.poll();
            if(nodes.add(currentNode)){
                for (DfaNode tempDfaNode : currentNode.transitions.values()){
                    queue.add(tempDfaNode);
                }
            }
        }
        return nodes;
    }
    public Dfa buildMinimizedDfa(Set<Set<DfaNode>> partitions, DfaNode originalStartNode) {
        Map<Set<DfaNode>, DfaNode> partitionToNewNode = new HashMap<>();
        DfaNode newStartNode = null;

        // 为每个分区创建一个新的DfaNode
        for (Set<DfaNode> partition : partitions) {
            DfaNode newNode = new DfaNode();
            newNode.isAccepted = partition.stream().anyMatch(n -> n.isAccepted);
            partitionToNewNode.put(partition, newNode);
            if (partition.contains(originalStartNode)) {
                newStartNode = newNode;
            }
        }

        // 设置转换
        for (Map.Entry<Set<DfaNode>, DfaNode> entry : partitionToNewNode.entrySet()) {
            Set<DfaNode> oldPartition = entry.getKey();
            DfaNode newNode = entry.getValue();
            Map<DfaNode, Set<Character>> mergedTransitions = new HashMap<>();
            for (DfaNode oldNode : oldPartition) {
                for (Map.Entry<Set<Character>, DfaNode> transition : oldNode.transitions.entrySet()) {
                    Set<Character> charSet = transition.getKey();
                    DfaNode targetNode = partitionToNewNode.get(partitions.stream().filter(p -> p.contains(transition.getValue())).findFirst().orElse(null));
                    if (targetNode != null) {
                        mergedTransitions.computeIfAbsent(targetNode, k -> new HashSet<>()).addAll(charSet);
                    }
                }
            }

            // 对于每个合并后的转换，添加到新节点
            mergedTransitions.forEach((target, chars) -> {
                // 此处需确保addTransition方法可以接受字符集和目标节点
                newNode.addTransition(chars, target);
            });
        }
        return new Dfa(newStartNode);
    }
//    public static void main(String[] args) {
////        string2token tokenizer = new string2token("((a|b)*)");
//        string2token tokenizer = new string2token("([abc](a|b)+)");
//
//        List<string2token.TokenData> tokens = tokenizer.tokenize();
//
//        token2nfa nfaConstructor = new token2nfa(tokens);
//        Nfa nfa = new Nfa();
//        nfa = nfaConstructor.nfaConstruction();
//        NfaPrinter nfaPrinter = new NfaPrinter();
//        nfaPrinter.printNfa(nfa.startNode);
//
//        nfa2dfa dfaConstrutor = new nfa2dfa(nfa);
//        Dfa dfa = dfaConstrutor.convert_to_Dfa(nfa);
//        DfaPrinter dfaPrinter = new DfaPrinter();
//        dfaPrinter.printDfa(dfa.startNode);
//
//        Dfa minimizedDfa = dfaConstrutor.minimizeDfa(dfa);
//        System.out.println("\nMinimized DFA:");
//        DfaPrinter.printDfa(minimizedDfa.startNode);
//    }
}