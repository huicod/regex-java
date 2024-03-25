package org.example.regex;
import org.example.regex.dfa.Dfa;
import org.example.regex.dfa.DfaPrinter;
import org.example.regex.nfa.Nfa;
import org.example.regex.nfa.NfaPrinter;
import org.example.regex.simulator.Simulator;
import org.example.regex.string2token.String2Token;
import org.example.regex.token.TokenData;
import org.example.regex.token.*;
import org.example.regex.token2nfa.Token2Nfa;
import org.example.regex.nfa2dfa.Nfa2Dfa;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

        import java.util.List;
public class SimulatorTest {
    @Test
    void testSimulator() {
//        String2Token tokenizer = new String2Token("\\n");
//        String2Token tokenizer = new String2Token("((ab)*(ab)+[abc][^qwe][a-z]ab)");
//        string2token tokenizer = new string2token("([ab][^ac][a-z]abc)");
////        string2token tokenizer = new string2token("((ab)*(ab)+[abc][^qwe][a-z]ab)");
////        string2token tokenizer = new string2token("(a.b)");
////        string2token tokenizer = new string2token("([a-zA-Z])");
////        string2token tokenizer = new string2token("(a|b|c)");
//        String2Token tokenizer = new String2Token("(a|b)");
//        String2Token tokenizer = new String2Token("((a|b)*a)");
////        string2token tokenizer = new string2token("(abc[^abc])");
        String2Token tokenizer = new String2Token("(a{2,3})");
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
    }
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