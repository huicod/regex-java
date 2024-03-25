package org.example.regex.visualization;

import guru.nidi.graphviz.attribute.Color;
import guru.nidi.graphviz.attribute.Label;
import guru.nidi.graphviz.attribute.Shape;
import guru.nidi.graphviz.engine.Format;
import guru.nidi.graphviz.engine.Graphviz;
import guru.nidi.graphviz.model.Link;
import guru.nidi.graphviz.model.MutableGraph;
import guru.nidi.graphviz.model.MutableNode;

import java.io.File;
import java.util.*;

import static guru.nidi.graphviz.model.Factory.mutGraph;
import static guru.nidi.graphviz.model.Factory.mutNode;

import org.example.regex.dfa.*;
import org.example.regex.nfa.*;
import org.example.regex.nfa2dfa.*;
import org.example.regex.simulator.Simulator;
import org.example.regex.string2token.String2Token;
import org.example.regex.token.TokenData;
import org.example.regex.token2nfa.Token2Nfa;
import org.example.regex.dfa.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Set;
import java.util.stream.Collectors;

public class GraphVisualizer {
    private static final String START_NODE_LABEL = "start";
    public static MutableGraph toGraphvizGraph(Dfa dfa) {
        MutableGraph graph = mutGraph("DFA").setDirected(true);
        Map<DfaNode, MutableNode> nodesMap = new HashMap<>();

        // Traverse and create all nodes first
        dfa.getNodes().forEach(dfaNode -> {
            String nodeName = "Node " + dfaNode.DfaNodeStatusNum;
            MutableNode graphNode = mutNode(nodeName).add(Shape.CIRCLE);
            if (dfaNode.isAccepted) {
                graphNode.add(Shape.DOUBLE_CIRCLE);
            }
            nodesMap.put(dfaNode, graphNode);
            graph.add(graphNode);
        });

        // Then create edges with labels
        nodesMap.forEach((dfaNode, graphNode) -> {
            dfaNode.transitions.forEach((charSet, targetDfaNode) -> {
                MutableNode targetNode = nodesMap.get(targetDfaNode);
                String label = charSetToString(charSet);
                graphNode.addLink(targetNode.linkTo().with(Label.of(label)));
            });
        });

        return graph;
    }

//    private static String charSetToString(Set<Character> charSet) {
//        return String.join(", ", charSet.stream().map(String::valueOf).collect(Collectors.toList()));
//    }
    private static String charSetToString(Set<Character> charSet) {
        // 如果包含所有ASCII字符（0-127），直接返回"any"
        if (charSet.size() == 128) {
            return "any";
        }

        List<Character> sortedChars = new ArrayList<>(charSet);
        Collections.sort(sortedChars);

        StringBuilder labelBuilder = new StringBuilder();
        for (int i = 0; i < sortedChars.size(); i++) {
            char startChar = sortedChars.get(i);
            char endChar = startChar;

            // 查找连续字符序列
            while (i + 1 < sortedChars.size() && sortedChars.get(i + 1) == endChar + 1) {
                endChar = sortedChars.get(++i);
            }

            // 如果找到连续序列，则使用'-'连接；否则，直接添加字符
            if (startChar != endChar) {
                labelBuilder.append(startChar).append('-').append(endChar);
            } else {
                labelBuilder.append(startChar);
            }

            if (i < sortedChars.size() - 1) {
                labelBuilder.append(", ");
            }
        }

        return labelBuilder.toString();
    }


    public static void renderGraph(MutableGraph graph, String filePath) {
        try {
            Graphviz.fromGraph(graph).render(Format.PNG).toFile(new File(filePath));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // 假设你已经创建了一个Dfa实例
//        String2Token tokenizer = new String2Token("((a|b)*a)");
//        string2token tokenizer = new string2token("(abc[^abc])");
//        String2Token tokenizer = new String2Token("([abc](a|b)+)");
//        String2Token tokenizer = new String2Token("(ab)");
        String2Token tokenizer = new String2Token("((ab){2,3})");
        List<TokenData> tokens = tokenizer.tokenize();
        Token2Nfa nfaContructor = new Token2Nfa(tokens);
        Nfa nfa = new Nfa();
        nfa = nfaContructor.nfaConstruction();
        NfaPrinter nfaPrinter = new NfaPrinter();
        nfaPrinter.printNfa(nfa.startNode);

        Nfa2Dfa dfaConstrutor = new Nfa2Dfa(nfa);
        Dfa dfa = dfaConstrutor.convert_to_Dfa(nfa);
        DfaPrinter dfaPrinter = new DfaPrinter();
        dfaPrinter.printDfa(dfa.startNode);

        Dfa minimizedDfa = dfaConstrutor.minimizeDfa(dfa);
        System.out.println("\nMinimized DFA:");
        DfaPrinter.printDfa(minimizedDfa.startNode);

        Simulator DfaSimulator = new Simulator(dfa);
        Simulator NfaSimulator = new Simulator(nfa);

        String inputString = "aaba";

        if (DfaSimulator.match_Dfa(inputString)) {
            System.out.println("dfa match succ");
        }
        if (NfaSimulator.match_Nfa(inputString)) {
            System.out.println("nfa match succ");
        }

        MutableGraph g = toGraphvizGraph(dfa);
        renderGraph(g, "output/images/dfa.png");
    }
}
