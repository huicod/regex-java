package org.example.regex.dfa;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

public class Dfa {
    public DfaNode startNode;
    public Dfa() {
        startNode = null;
    }
    public Dfa(DfaNode startNode){
        this.startNode = startNode;
    }
    public Set<DfaNode> getNodes(){
        Set<DfaNode> nodes = new HashSet<>();
        Queue<DfaNode> queue = new LinkedList<>();
        queue.add(this.startNode);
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
}