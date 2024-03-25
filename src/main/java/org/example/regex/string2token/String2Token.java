package org.example.regex.string2token;
import org.example.regex.token.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class String2Token {

    private static final Map<Character, Token> specialTokens = new HashMap<>();
    static {
        specialTokens.put('.',Token.DOT);
        specialTokens.put('-',Token.DASH);
        specialTokens.put('^',Token.CARET);
        specialTokens.put('$',Token.DOLLAR);
        specialTokens.put('[',Token.OPEN_BRACKET);
        specialTokens.put(']',Token.CLOSE_BRACKET);
        specialTokens.put('{',Token.OPEN_BRACE);
        specialTokens.put('}',Token.CLOSE_BRACE);
        specialTokens.put('(',Token.OPEN_PAREN);
        specialTokens.put(')',Token.CLOSE_PAREN);
        specialTokens.put('*',Token.CLOSURE);
        specialTokens.put('+',Token.PLUS);
        specialTokens.put('?',Token.QUESTION);
        specialTokens.put('|',Token.OR);
        specialTokens.put(',',Token.COMMA);
    }

    private String pattern;
    private int pos = 0;
    public String2Token(String pattern){
        this.pattern = pattern;
    }
    public TokenData nextToken(){
        if (pos >= pattern.length()){
            return new TokenData(Token.EOS, "");
        }
        char currentChar = pattern.charAt(pos);

        // deal with '\\'
        if (currentChar == '\\'){
            pos++;
            return escapeChar();
        }
        // deal with special tokens
        Token token = specialTokens.get(currentChar);
        if (token != null){
            pos++;
            return new TokenData(token, String.valueOf(currentChar));
        } else {
            pos++;
            return new TokenData(Token.LITERAL, String.valueOf(currentChar));
        }
    }
    // escape character
    public TokenData escapeChar() {
        if (pos >= pattern.length()) {
            return new TokenData(Token.ESCAPE, "\\");
        }
        char nextChar = pattern.charAt(pos);
        String value;
        // default tokentype
        Token tokenType = Token.LITERAL;
        //
        switch (nextChar) {
            case 'n':
                value = "\n";
                pos++; // Consume the character
                break;
            case 'b':
                value = "\b";
                pos++;
                break;
            case 'f':
                value = "\f";
                pos++;
                break;
            case 's':
                value = " ";
                pos++;
                break;
            case 't':
                value = "\t";
                pos++;
                break;
            default:
                // Check if the escaped character is one of the special tokens
                // consider the special tokens as a literal
                Token specialToken = specialTokens.get(nextChar);
                if (specialToken != null) {
                    tokenType = Token.LITERAL; // Use the special token type
                    value = String.valueOf(nextChar);
                    pos++; // Consume the character
                } else if (nextChar == '\\'){
                    // If it's not a known escape sequence or special token, treat it as a unknown type
                    tokenType = Token.LITERAL;
                    value = "\\";
                    pos++;
                } else {
                    // If it's not a known escape sequence or special token, treat it as an unknown type
                    tokenType = Token.UNKNOWN;
                    value = "\\" + nextChar; // Preserve the backslash in the output
                    pos++;
                }
                break;
        }
        return new TokenData(tokenType, value);
    }

    // string to token List
    public List<TokenData> tokenize() {
        List<TokenData> tokenDataList = new ArrayList<>();
        TokenData tokenData;
        while ((tokenData = nextToken()).getToken() != Token.EOS) {
            tokenDataList.add(tokenData);
        }
        tokenDataList.add(tokenData);
        return tokenDataList;
    }
//    public static void main(String[] args) {
////        string2token tokenizer = new string2token("\\n\\t\\x41\\052[a-z]*|(ab)+");
//        // 由于正则表达式中 '\-' 和 '-'表示相同的东西，为了简便识别，因此如果要识别字符 '-'或是其他特殊字符，统一需要在字符前加上'\'
//        // 同时由于java字符串的转义字符不允许 '\-'等不存在的字符
//        // 即如果识别 '.' 则需要使用 '\\.' ,不然会被识别成 特殊token DOT
//
//        // 匹配一个 一个 '\'和一个n连续的形式
////        string2token tokenizer = new string2token("\\\\n");
//        // 匹配unknown 后续进行报错
////        string2token tokenizer = new string2token("\\\n");
//        // 匹配 换行符
////        string2token tokenizer = new string2token("\\n");
//        string2token tokenizer = new string2token("\\\\\\-");
//
////        string2token tokenizer = new string2token("\\b[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,6}\\b");
//        List<TokenData> tokens = tokenizer.tokenize();
//        for (TokenData td : tokens) {
//            System.out.println(td);
//        }
//    }
}


