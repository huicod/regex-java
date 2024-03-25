# Regex Engine in Java

This project is a Java implementation of a small regular expression engine. It
parses a regex pattern into tokens, builds an NFA, converts the NFA to a DFA,
optionally minimizes the DFA, and can simulate matching with either automaton.

Originally developed around March 2024 and imported later as a standalone Maven
project.

## Features

- Tokenizes regex patterns into typed tokens.
- Builds NFAs from regex syntax with grouping, concatenation, alternation, and
  quantifiers.
- Converts NFAs to DFAs with epsilon-closure and subset construction.
- Minimizes DFAs with a partition-refinement approach.
- Simulates matching through NFA and DFA runners.
- Exports DFA graphs to PNG through Graphviz Java.

## Supported syntax

- Literals, for example `a` or `abc`
- Escapes such as `\n`, `\b`, `\f`, `\s`, and `\t`
- Escaped metacharacters, for example `\.`
- Wildcard `.`
- Character classes such as `[abc]`
- Character ranges such as `[a-z]`
- Negated character classes such as `[^abc]`
- Grouping with parentheses, for example `(ab)`
- Alternation with `|`, for example `(a|b)`
- Quantifiers: `*`, `+`, `?`, `{n}`, `{n,m}`, and `{n,}`

## Project structure

```text
src/main/java/org/example/regex/
  token/           Token and token data definitions
  string2token/    Regex tokenizer
  nfa/             NFA node, graph, and printer classes
  token2nfa/       Regex token stream to NFA construction
  dfa/             DFA node, graph, and printer classes
  nfa2dfa/         NFA to DFA conversion and DFA minimization
  simulator/       NFA and DFA matching simulation
  visualization/   Graphviz-based DFA PNG rendering
```

## Requirements

- JDK 17
- Maven 3.x

## Build and test

```bash
mvn test
```

The current tests exercise tokenization, NFA construction, DFA conversion,
minimization, and simulation examples.

## Generate a DFA image

`GraphVisualizer` contains an example entry point that renders a DFA image:

```bash
mvn exec:java -Dexec.mainClass=org.example.regex.visualization.GraphVisualizer
```

In PowerShell, quote the `-D` argument:

```powershell
mvn exec:java "-Dexec.mainClass=org.example.regex.visualization.GraphVisualizer"
```

The generated image is written to `output/images/dfa.png`.

## Notes

This is an educational implementation focused on the automata pipeline behind
regular expressions. It is not intended to replace Java's built-in
`java.util.regex.Pattern` engine.

