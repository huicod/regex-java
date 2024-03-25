package org.example.regex.token2nfa;

import java.util.*;

import org.example.regex.token.*;
import org.example.regex.nfa.*;
import org.example.regex.string2token.*;

import static org.example.regex.token.Token.*;

public class Token2Nfa {
    private List<TokenData> tokens;// 保存TokenData列表的属性
    private int currentIndex = 0;// 当前TokenData的索引
    public Token2Nfa(List<TokenData> tokens) {
        this.tokens = tokens;
    }
    // 根据当前索引返回当前TokenData，并将索引移动到下一个TokenData
    private TokenData nextTokenData() {
        if (currentIndex + 1 < tokens.size()) {
            return tokens.get(++currentIndex);
        }
        return null; // 或者返回一个表示结束的特殊TokenData
    }
    private TokenData currentTokenData() {
        if (currentIndex < tokens.size()){
            return tokens.get(currentIndex);
        }
        return null;
    }

    public Nfa nfaConstruction(){
        Nfa nfa = new Nfa();
        TokenData  tokenData;
        tokenData = currentTokenData();
        group(nfa);
        return nfa;
//        while (tokenData != null){
//            Nfa nfaTemp = new Nfa();
//            switch (tokenData.getToken()){
//                case LITERAL:
//                    nfaSingleChar(nfaTemp);
//                    break;
//                case DOT:
//                    nfaDotChar(nfaTemp);
//                    break;
//                case OPEN_BRACKET:
//                    nfaSetChar(nfaTemp);
//                    break;
//            }
//            nfa.concatenate(nfaTemp);
//            tokenData = nextTokenData();
//        };
    }
    private void term(Nfa nfa){
        System.out.println("into term");
        TokenData  tempTokenData = currentTokenData();
        System.out.println("inside the term" + currentTokenData());
//        Nfa nfaTemp = new Nfa();

        switch (tempTokenData.getToken()){
            case LITERAL:
                nfaSingleChar(nfa);
                break;
            case DOT:
                nfaDotChar(nfa);
                break;
            case OPEN_BRACKET:
                nfaSetChar(nfa);
                break;
        }
//        nfa.concatenate(nfaTemp);
        System.out.println("finish a term");
//        nfa.logNfa();

        // !!!
        tempTokenData = nextTokenData();
        System.out.println("in term end " + tempTokenData);
    }
    private boolean nfaSingleChar(Nfa nfa){
        System.out.println("into single char");
        TokenData tempTokenData = currentTokenData();
//        System.out.println(tempTokenData);
        NfaNode startNode = new NfaNode();
        NfaNode endNode = new NfaNode();
        startNode.next1 = endNode;
        startNode.edgeType = NfaNode.CHAR;
        startNode.transitionChar = tempTokenData.getValue().charAt(0);
//        startNode.setTransitionChar(tempTokenData.getValue().charAt(0));
        nfa.startNode = startNode;
        nfa.endNode = endNode;
        System.out.println("out single char");
        System.out.println("single char :"+tempTokenData);
        return true;
    }
    private boolean nfaDotChar(Nfa nfa){
        NfaNode startNode = new NfaNode();
        NfaNode endNode = new NfaNode();
        startNode.next1 = endNode;
//        startNode.edgeType = NfaNode.CCL; // 用字符集类型表示任意字符
//        for (int i = 0; i < NfaNode.CHAR_ASCII; i++) {
//            startNode.charSet.add((char) i); // 添加所有ASCII字符到字符集
//        }
        startNode.setDOTSet();
        nfa.startNode = startNode;
        nfa.endNode = endNode;
        return true;
    }
    private boolean nfaSetChar(Nfa nfa){

        boolean negative = false;
        TokenData tempTokenData = nextTokenData();
        Set<Character> inputSet = new HashSet<>();
        if(tempTokenData != null && tempTokenData.getToken() == Token.CARET){
            negative = true;
            tempTokenData = nextTokenData();
        }
        while (tempTokenData != null && tempTokenData.getToken() != Token.CLOSE_BRACKET) {
//            System.out.println(tempTokenData);
            char startChar = tempTokenData.getValue().charAt(0);
//            System.out.println(startChar);
            tempTokenData = nextTokenData();
            if (tempTokenData != null && tempTokenData.getToken() == Token.DASH) {
                // 处理范围，如a-z
//                System.out.println(tempTokenData);
                tempTokenData = nextTokenData(); // 获取范围的结束字符
                // []字符集内部的所有字符就将被视作为 LITERAL，如果出现了除^以外的特殊字符则为报错
                if (tempTokenData != null && tempTokenData.getToken() == Token.LITERAL) {
//                    System.out.println(tempTokenData);
                    char endChar = tempTokenData.getValue().charAt(0);
                    // startChar ascii smalled than endChar ascii
                    for (char c = startChar; c <= endChar; c++) {
                        inputSet.add(c);
                    }
                }
                tempTokenData = nextTokenData();
            } else {
                // 单独的字符
                inputSet.add(startChar);
            }
        }
        if(negative) {
            charSetInversion(inputSet);
        }
        nfa.logSet(inputSet);
        NfaNode startNode = new NfaNode();
        NfaNode endNode = new NfaNode();
        startNode.next1 = endNode;
//        startNode.edgeType = NfaNode.CCL;
        startNode.setCharSet(inputSet);
//        System.out.println("finish");
        nfa.startNode = startNode;
        nfa.endNode = endNode;
        return true;

    }

    private void charSetInversion(Set<Character> inputSet) {
        Set<Character> newSet = new HashSet<>();
        for (char c = 0; c < NfaNode.CHAR_ASCII; c++) { // ASCII_COUNT 需要定义
            if (!inputSet.contains(c)) {
                newSet.add(c);
            }
        }
        inputSet.clear();
        inputSet.addAll(newSet);
    }

    private void group (Nfa nfa){
        TokenData tempTokenData = currentTokenData();
        if(tempTokenData != null && tempTokenData.getToken() == Token.OPEN_PAREN){
            tempTokenData = nextTokenData();
            expr(nfa);
            tempTokenData = currentTokenData();
            if(tempTokenData != null && tempTokenData.getToken() == Token.CLOSE_PAREN){
                tempTokenData = nextTokenData();
            } else {
//                throw new Exception("Expected closing paren");
                System.out.println("Expected closing paren");
                return;
            }
        } else {
            // 如果当前不是开括号，则直接处理表达式（可能是NFA的开始或单个表达式）
            if (tempTokenData != null && tempTokenData.getToken() != Token.EOS) {
                System.out.println("group into expr first");
                expr(nfa);
            }
        }

//        while (true) {
//            Nfa tempNfa = new Nfa();
//            tempTokenData = currentTokenData();
//            if (tempTokenData != null && tempTokenData.getToken() == string2token.Token.OPEN_PAREN) {
//                nextTokenData();
//                expr(tempNfa);
//                nfa.concatenate(tempNfa); // 连接NFA
//                tempTokenData = currentTokenData();
//                if (tempTokenData != null && tempTokenData.getToken() == string2token.Token.CLOSE_PAREN) {
//                    nextTokenData();
//                } else {
////                    throw new Exception("Expected closing paren");
//                    System.out.println("Expected closing paren");
//                    return;
//                }
//            } else if (tempTokenData != null && tempTokenData.getToken() == string2token.Token.EOS) {
//                // 表达式结束
//                break;
//            } else {
//                System.out.println("group into expr in while");
//                expr(tempNfa);
//
//                nfa.concatenate(tempNfa); // 连接NFA
//            }
//            count ++;
////            tempTokenData = nextTokenData();
//        }
    }

    private void expr(Nfa nfa){

        Nfa firstNfa = new Nfa();
        factor_conn(firstNfa);
        System.out.println("expr continue after finish factor_conn");
        TokenData tempTokenData = currentTokenData();
        System.out.println("inside the expr" + currentTokenData());

        nfa.concatenate(firstNfa);
//        nfa.logNfa();
        while (tempTokenData != null && tempTokenData.getToken() == Token.OR){
            System.out.println("1");
            tempTokenData = nextTokenData();
            Nfa secondNfa = new Nfa();
//            factor_conn(secondNfa);
//            secondNfa.logNfa();
            factor_conn(secondNfa);
            NfaNode startNode = new NfaNode();
            NfaNode endNode = new NfaNode();

            startNode.next1 = firstNfa.startNode;
            startNode.next2 = secondNfa.startNode;

            firstNfa.endNode.next1 = endNode;
            secondNfa.endNode.next1 = endNode;

            nfa.startNode = startNode;
            nfa.endNode = endNode;

            firstNfa.startNode = startNode;
            firstNfa.endNode = endNode;

            tempTokenData = currentTokenData();
        }

    }
    private void factor_conn(Nfa nfa){
        TokenData tempTokenData = currentTokenData();
        System.out.println("inside factor_conn, before first factor" + tempTokenData);
        System.out.println("into factor_conn");
        if(isConn(tempTokenData.getToken())){
            System.out.println("into factor");
            factor(nfa);
//            nfa.logNfa();
        }
        tempTokenData = currentTokenData();
        System.out.println("inside factor_conn, after first factor"+tempTokenData);
        while(tempTokenData != null && isConn(tempTokenData.getToken())){
            //
            Nfa tempNfa = new Nfa();

            System.out.println("into factor in while in factor_conn");
            System.out.println(tempTokenData);
            factor(tempNfa);
//            tempNfa.logNfa();
            // 等价于 nfa.concatenate(tempNfa);
            nfa.concatenate(tempNfa);
//            nfa.logNfa();
//            if(nfa.endNode != null){
//                nfa.endNode.next1 = tempNfa.startNode;
//                System.out.println("connect nfa to tempNfa");
//            } else {
//                System.out.println("nfa = tempNfa");
//                nfa.startNode = tempNfa.startNode;
//            }
//            nfa.endNode = tempNfa.endNode;

            // !!!
            tempTokenData = currentTokenData();
        }
    }
    private boolean isConn(Token token){
        return !(
//                token == string2token.Token.OPEN_PAREN ||
                token == Token.CLOSE_PAREN ||
                        token == Token.DOLLAR ||
                        token == Token.EOS ||
                        token == Token.CLOSURE ||
                        token == Token.PLUS ||
                        token == Token.CLOSE_BRACKET ||
                        token == Token.CARET ||
                        token == Token.QUESTION ||
                        token == Token.OR);
    }

    private void factor(Nfa nfa) {

//        nfa.logNfa();


        System.out.println("into factor");
        TokenData tempTokenData = currentTokenData();
        System.out.println("finish after term" + tempTokenData);

        if (tempTokenData != null){
            switch (tempTokenData.getToken()){
                case OPEN_PAREN:
                    System.out.println("factor into group again");
                    group(nfa);
                    break;
                default:
                    term(nfa);
                    break;
            }
        }
        tempTokenData = currentTokenData();
        if (tempTokenData != null){
            switch (tempTokenData.getToken()){
                case CLOSURE:
                    nfaStarClosure(nfa);
                    break;
                case PLUS:
                    nfaPlusClosure(nfa);
                    break;
                case QUESTION:
                    nfaOptionClosure(nfa);
                    break;
                case OPEN_BRACE:
                    nfaQuantity(nfa);
                    break;
                default:
                    break;
            }
        }
    }

    private void nfaStarClosure(Nfa nfa){
        System.out.println("inside nfa Star ");
        NfaNode startNode = new NfaNode();
        NfaNode endNode = new NfaNode();

        startNode.next1 = nfa.startNode;
        startNode.next2 = endNode;

        nfa.endNode.next1 = nfa.startNode;
        nfa.endNode.next2 = endNode;

        nfa.startNode = startNode;
        nfa.endNode = endNode;
        nextTokenData();

    }

    private void nfaPlusClosure(Nfa nfa){
        System.out.println("inside nfa plus ");
        NfaNode startNode = new NfaNode();
        NfaNode endNode = new NfaNode();

        startNode.next1 = nfa.startNode;

        nfa.endNode.next1 = nfa.startNode;
        nfa.endNode.next2 = endNode;

        nfa.startNode = startNode;
        nfa.endNode = endNode;
        nextTokenData();

    }

    private void nfaOptionClosure(Nfa nfa){
        System.out.println("inside nfa optional ");
        NfaNode startNode = new NfaNode();
        NfaNode endNode = new NfaNode();

        startNode.next1 = nfa.startNode;
        startNode.next2 = endNode;

        nfa.endNode.next1 = endNode;

        nfa.startNode = startNode;
        nfa.endNode = endNode;
        nextTokenData();

    }

    private void nfaQuantity(Nfa nfa){
        TokenData tempTokenData = nextTokenData();
        StringBuilder numberBuilder = new StringBuilder();
        int n = 0;
        int m = Integer.MAX_VALUE;
        boolean isN = true;
        boolean ifMeetCOMMA = false;
        while(tempTokenData != null && tempTokenData.getToken() != Token.CLOSE_BRACE){

            if(tempTokenData.getToken() == Token.LITERAL) {
                numberBuilder.append(tempTokenData.getValue());
            } else if (tempTokenData.getToken() == Token.COMMA){
                if(isN && numberBuilder.length() > 0){
                    n = Integer.parseInt(numberBuilder.toString());
                    numberBuilder = new StringBuilder();
                    isN = false;
                }
                ifMeetCOMMA = true;
            }
            tempTokenData = nextTokenData();
        }
        //如果遇到了 COMMMA 那么 则解析出 n 和 m
        //如果遇到了 COMMA 但后续 没有字符
        if(numberBuilder.length() > 0 && !isN ){
            m = Integer.parseInt(numberBuilder.toString());
            // {n,m}
        } else if (numberBuilder.length() == 0 && ifMeetCOMMA){
            m = -2;
            // 也就是 {n,} 该形式可以匹配至少有n个
        } else if (!ifMeetCOMMA && numberBuilder.length() > 0){
            // 如果没有遇到 COMMA , 则直接匹配
            n = Integer.parseInt(numberBuilder.toString());
            m = -1;
            // {n} 有且只有匹配n次
        }


        if(n==0 && m==0){
            // 报错
            return;
        }
        // 根据n和m的值处理不同的量词情况
        // 根据n和m的值处理不同的量词情况
        if (n == 0 && m == -1) { // {0}
            addEpsilonTransition(nfa);
        } else if (n == 0 && m == -2) { // {0,}
            addZeroOrMoreClosure(nfa);
        } else if (n == 0 && m == 1) { // {0,1}
            addZeroOrOneClosure(nfa);
        } else if (n == 0) { // {0,m}
            addZeroToMClosure(nfa, m);
        } else if (m == -1) { // {n}
            for (int i = 0; i < n - 1; i++) {
                cloneAndAppendNfa(nfa);
            }
        } else if (m == -2) { // {n,}
            for (int i = 0; i < n - 1; i++) {
                cloneAndAppendNfa(nfa);
            }
            addLoopBack(nfa);
        } else { // {n,m}
            for (int i = 0; i < n - 1; i++) {
                cloneAndAppendNfa(nfa);
            }
            for (int i = n; i < m; i++) {
                addOptionalCloneAndAppendNfa(nfa, m - n);
            }
        }

        nextTokenData(); // 移动到量词处理完毕之后的下一个token



//        if(n==0 && m == Integer.MAX_VALUE && !ifMeetCOMMA){
////             报错
//        }
//        if(n>m){
//            报错
//        }
    }
    private void addEpsilonTransition(Nfa nfa) {
        // 这里没有释放原本的 nfa节点 !!!
        NfaNode startNode = new NfaNode(); // 新的开始节点
        NfaNode endNode = new NfaNode(); // 新的结束节点
        startNode.next1 = endNode; // 通过ε-transition连接
        nfa.startNode = startNode;
        nfa.endNode = endNode;
    }
    private void addZeroOrMoreClosure(Nfa nfa) {
        NfaNode startNode = new NfaNode();
        NfaNode endNode = new NfaNode();
        startNode.next1 = nfa.startNode;
        startNode.next2 = endNode; // ε-transition允许跳过
        nfa.endNode.next1 = startNode; // 形成循环
        nfa.startNode = startNode;
        nfa.endNode = endNode;
    }
    private void addZeroOrOneClosure(Nfa nfa) {
        NfaNode startNode = new NfaNode();
        NfaNode endNode = new NfaNode();
        startNode.next1 = nfa.startNode;
        startNode.next2 = endNode; // ε-transition允许跳过
        nfa.endNode.next1 = endNode; // 直接连接到结束节点
        nfa.startNode = startNode;
        nfa.endNode = endNode;
    }
    private void addZeroToMClosure(Nfa nfa, int m) {
        NfaNode originalStart = nfa.startNode;
        NfaNode startNode = new NfaNode();
        NfaNode endNode = new NfaNode();
        startNode.next1 = originalStart;
        startNode.next2 = endNode; // ε-transition允许跳过
        NfaNode lastEnd = originalStart;
        for (int i = 1; i < m; i++) {
            Nfa clonedNfa = new Nfa();
            cloneNfa(nfa, clonedNfa);
            lastEnd.next1 = clonedNfa.startNode;
            lastEnd = clonedNfa.endNode;
        }
        lastEnd.next1 = endNode; // 连接到结束节点
        nfa.startNode = startNode;
        nfa.endNode = endNode;
    }
    private void addLoopBack(Nfa nfa) {
        // 创建新的开始和结束节点，保持原有NFA不变
        NfaNode startNode = new NfaNode();
        NfaNode endNode = new NfaNode();

        // 设置新的开始节点指向原始的开始节点，并直接到结束节点
        startNode.next1 = nfa.startNode;
        startNode.next2 = endNode;

        // 原始结束节点指向新的结束节点和原始开始节点，形成循环
        nfa.endNode.next1 = endNode;
        nfa.endNode.next2 = nfa.startNode;

        // 更新NFA的开始和结束节点为新的节点
        nfa.startNode = startNode;
        nfa.endNode = endNode;
    }
    private void cloneAndAppendNfa(Nfa nfa) {
        // 创建一个新的NFA实例作为克隆的目标
        Nfa clonedNfa = new Nfa();
        // 使用cloneNfa方法克隆原始NFA
        cloneNfa(nfa, clonedNfa);
        // 连接原NFA的结束节点到克隆的NFA的开始节点
        nfa.endNode.next1 = clonedNfa.startNode;

        // 更新原NFA的结束节点为克隆的NFA的结束节点
        nfa.endNode = clonedNfa.endNode;
    }
    private void addOptionalCloneAndAppendNfa(Nfa nfa, int times) {
        NfaNode lastEnd = nfa.endNode;

        for (int i = 0; i < times; i++) {
            // 创建一个新的NFA实例作为克隆的目标
            Nfa clonedNfa = new Nfa();
            // 使用cloneNfa方法克隆原始NFA
            cloneNfa(nfa, clonedNfa);

            // 创建新的ε-transition节点作为可选路径的开始
            NfaNode optionalStartNode = new NfaNode();

            // 将上一个结束节点连接到optionalStartNode
            // 这允许跳过整个克隆的NFA，实现可选匹配
            lastEnd.next2 = optionalStartNode;

            // optionalStartNode连接到克隆NFA的开始节点
            // 这是匹配路径
            optionalStartNode.next1 = clonedNfa.startNode;

            // 为了处理下一次循环或结尾，更新lastEnd为克隆的NFA的结束节点
            // 同时，optionalStartNode的next2指向一个新的结束节点，以支持完全跳过这个克隆
            NfaNode newEndNode = new NfaNode();
            clonedNfa.endNode.next1 = newEndNode;
            optionalStartNode.next2 = newEndNode;

            lastEnd = newEndNode;
        }

        // 更新原始NFA的结束节点为最后一个克隆的NFA的结束节点
        nfa.endNode = lastEnd;
    }

    private void cloneNfa(Nfa source, Nfa target) {
        if (source.startNode == null) {
            return; // 如果源NFA为空，则不执行任何操作
        }

        Map<NfaNode, NfaNode> visited = new HashMap<>(); // 用于跟踪已复制的节点
        target.startNode = cloneNfaNode(source.startNode, visited); // 开始复制过程
        // 找到复制后的结束节点
        NfaNode clonedEndNode = target.startNode;
        while (clonedEndNode.next1 != null || clonedEndNode.next2 != null) {
            if (clonedEndNode.next1 != null && !visited.containsKey(clonedEndNode.next1)) {
                clonedEndNode = clonedEndNode.next1;
            } else if (clonedEndNode.next2 != null && !visited.containsKey(clonedEndNode.next2)) {
                clonedEndNode = clonedEndNode.next2;
            } else {
                break;
            }
        }
        target.endNode = clonedEndNode;
    }

    private NfaNode cloneNfaNode(NfaNode node, Map<NfaNode, NfaNode> visited) {
        if (node == null) {
            return null;
        }
        if (visited.containsKey(node)) {
            return visited.get(node); // 如果节点已经被复制，则直接返回复制后的节点
        }
        NfaNode clone = new NfaNode();
        clone.edgeType = node.edgeType;
        clone.transitionChar = node.transitionChar;
        if (node.charSet != null) {
            clone.setCharSet(new HashSet<>(node.charSet)); // 深度复制字符集
        }
        visited.put(node, clone); // 标记此节点已复制
        // 递归复制连接的节点
        clone.next1 = cloneNfaNode(node.next1, visited);
        clone.next2 = cloneNfaNode(node.next2, visited);
        return clone;
    }








//    public static void main(String[] args) {
////        string2token tokenizer = new string2token("([ab][^ac][a-z]abc)");
////        string2token tokenizer = new string2token("((ab)*(ab)+[abc][^qwe][a-z]ab)");
////        string2token tokenizer = new string2token("(a.b)");
////        string2token tokenizer = new string2token("([a-zA-Z])");
////        string2token tokenizer = new string2token("(a|b|c)");
////        string2token tokenizer = new string2token("(a|b)");
//        string2token tokenizer = new string2token("((a|b)*a)");
////        string2token tokenizer = new string2token("(abc[^abc])");
////        string2token tokenizer = new string2token("ab");
//        List<string2token.TokenData> tokens = tokenizer.tokenize();
////        for (string2token.TokenData td : tokens) {
////            System.out.println(td);
////        }
//        token2nfa nfaContructor = new token2nfa(tokens);
//        Nfa nfa = new Nfa();
//        nfa = nfaContructor.nfaConstruction();
//        NfaPrinter nfaPrinter = new NfaPrinter();
//        nfaPrinter.printNfa(nfa.startNode);
//
//    }
}