package org.example.regex;
import org.example.regex.string2token.String2Token;
import org.example.regex.token.TokenData;
import org.example.regex.token.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
public class String2TokenTest {
    @Test
    void testTokenizeSimplePattern() {
        String2Token tokenizer = new String2Token("\\n");
        List<TokenData> tokens = tokenizer.tokenize();
        assertAll(
                () -> assertEquals(2, tokens.size()),
                () -> assertEquals(Token.LITERAL, tokens.get(0).getToken()),
                () -> assertEquals("\n", tokens.get(0).getValue())
        );



    }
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