package org.example.regex;
import org.example.regex.nfa.Nfa;
import org.example.regex.nfa.NfaPrinter;
import org.example.regex.string2token.String2Token;
import org.example.regex.token.TokenData;
import org.example.regex.token.*;
import org.example.regex.token2nfa.Token2Nfa;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
public class Token2NfaTest {
    @Test
    void testTokens2Nfa() {
//        String2Token tokenizer = new String2Token("\\n");
//        String2Token tokenizer = new String2Token("((ab)*(ab)+[abc][^qwe][a-z]ab)");
//        string2token tokenizer = new string2token("([ab][^ac][a-z]abc)");
////        string2token tokenizer = new string2token("((ab)*(ab)+[abc][^qwe][a-z]ab)");
////        string2token tokenizer = new string2token("(a.b)");
////        string2token tokenizer = new string2token("([a-zA-Z])");
////        string2token tokenizer = new string2token("(a|b|c)");
////        string2token tokenizer = new string2token("(a|b)");
//        string2token tokenizer = new string2token("((a|b)*a)");
////        string2token tokenizer = new string2token("(abc[^abc])");
        String2Token tokenizer = new String2Token("(a{2,3})");
        List<TokenData> tokens = tokenizer.tokenize();
        Token2Nfa nfaContructor = new Token2Nfa(tokens);
        Nfa nfa = new Nfa();
        nfa = nfaContructor.nfaConstruction();
        NfaPrinter nfaPrinter = new NfaPrinter();
        nfaPrinter.printNfa(nfa.startNode);

    }
}
