package org.example.regex.dfa;

import org.example.regex.nfa.NfaNode;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class DfaNode {
    static int DfaNodeNumCounter = 0;
    Set<NfaNode> nfaStates;
    //    Set<DfaNode> transitions;
    public Map<Set<Character> , DfaNode> transitions;
    public boolean isAccepted;
    public int DfaNodeStatusNum;


    public DfaNode(Set<NfaNode> nfaStates) {
        this.nfaStates = nfaStates;
        this.transitions = new HashMap<>();
        this.isAccepted = false;
        this.DfaNodeStatusNum = DfaNodeNumCounter++;
    }
    public DfaNode() {
        this.nfaStates = new HashSet<>();
        this.transitions = new HashMap<>();
        this.isAccepted = false;
        this.DfaNodeStatusNum = DfaNodeNumCounter++;
    }
    public void addTransition(Character c, DfaNode node) {
//        this.transitions.put(new HashSet<>(charSet), node);
        boolean found = false;
        for(Map.Entry<Set<Character>,DfaNode> entry : this.transitions.entrySet()){
            if(entry.getValue().equals(node)) {
                found = true;
                entry.getKey().add(c);
                break;
            }
        }
        if(!found){
            Set<Character> charSet = new HashSet<>();
            charSet.add(c);
            this.transitions.put(new HashSet<>(charSet), node);
        }
    }
    public void addTransition(Set<Character> chars, DfaNode node) {
//        this.transitions.put(new HashSet<>(charSet), node);
        boolean found = false;
        for(Map.Entry<Set<Character>,DfaNode> entry : this.transitions.entrySet()){
            if(entry.getValue().equals(node)) {
                found = true;
                entry.getKey().addAll(chars);
                break;
            }
        }
        if(!found){
            Set<Character> charSet = new HashSet<>();
            charSet.addAll(chars

            );
            this.transitions.put(new HashSet<>(charSet), node);
        }
    }

}
