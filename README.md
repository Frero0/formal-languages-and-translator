# Formal Languages and Translator

A collection of deterministic finite automata and a small compiler developed for the **Formal Languages and Translators** course at the University of Turin during the 2023/2024 academic year.

The repository follows the progression of the laboratory work: it starts with handwritten DFAs, continues with lexical and syntax analysis, and ends with a translator that generates Jasmin assembly and executable JVM bytecode.

## Project overview

The project is divided into two parts:

1. **Finite-state automata** — Java implementations of recognizers for binary languages, identifiers, numeric literals, student records, comments, and other regular languages.
2. **Compiler pipeline** — a lexer, two recursive-descent parsers, an arithmetic evaluator, a symbol table, and a translator for a small imperative language.

The complete translation pipeline is:

```text
Source program (.lft)
        ↓
      Lexer
        ↓
Recursive-descent parser and translator
        ↓
Jasmin assembly (Output.j)
        ↓
Jasmin assembler
        ↓
JVM bytecode (Output.class)
```

## Automata exercises

| Source | Recognized language |
| --- | --- |
| `EndsWithA` | Words over `{a, b}` ending in `a`. |
| `ThreeConsecutiveZeros` | Binary words containing `000` as a substring. |
| `Es1_2` | Identifier-like strings made of letters, digits, and underscores, without an initial digit. |
| `Es1_3` | A student number immediately followed by a surname; the final digit and surname initial determine the laboratory group. |
| `Es1_4` | Signed or unsigned integer, decimal, and exponential numeric forms recognized by the exercise DFA. |
| `Es1_5` | Block comments delimited by `/*` and `*/` over the exercise alphabet. |
| `Es1_7` | A student number followed by a matching surname, with optional spacing and multiple surname parts. |
| `Es1_8` | The reverse of `Es1_7`: surname first, student number second. |
| `Es1_9` | Words over `{a, b}` ending in `a`, `ab`, or `abb`. |
| `Es1_10` | The DFA-defined variants `[^f]ede`, `f[^e]de`, `fed.`, and `fed[^e]e`. |

Each automaton exposes a `scan(String)` method. The method simulates the transition function one character at a time and returns whether the final state is accepting.

## Compiler components

- `Lexer` recognizes identifiers, non-negative integers, keywords, punctuation, arithmetic operators, relational operators, boolean operators, and comments.
- `ArithmeticParser` validates standard infix arithmetic expressions with parentheses and operator precedence.
- `Evaluator` evaluates the same arithmetic expression grammar.
- `LanguageParser` validates programs written in the project language.
- `Translator` parses the language and emits JVM instructions through `CodeGenerator`.
- `SymbolTable` maps source-level identifiers to JVM local-variable slots.
- `Instruction` and `OpCode` represent the intermediate JVM instruction sequence.
- `CodeGenerator` writes the final Jasmin source to `build/generated/Output.j`.

## The project language

The language is intentionally small and uses prefix notation for expressions.

### Statements

```text
read(a, b)
assign[10 to a, b]
print(a, +(b, 2, 3))

if (> a b) assign[- a b to a]
else assign[- b a to b]
end

for (counter := 3; > counter 0) do
    assign[- counter 1 to counter]

{ assign[7 to result]; print(result) }
```

Statements in a list are separated by semicolons. Braces create statement blocks.

### Arithmetic expressions

- `+(a, b, 10)` — n-ary addition
- `*(a, b, 10)` — n-ary multiplication
- `- a b` — binary subtraction
- `/ a b` — binary integer division
- identifiers and integer literals

### Boolean expressions

- relational operators: `==`, `<>`, `<`, `>`, `<=`, `>=`
- prefix conjunction: `&& condition condition`
- prefix disjunction: `|| condition condition`
- prefix negation: `! condition`

Variables are allocated when they first appear in a `read` or `assign` statement. Reading an unknown variable inside an expression is reported as an error.

## Requirements

- Java Development Kit 17 or newer
- Bash

The project is tested with OpenJDK 21. The scripts also detect the Homebrew installation at `/opt/homebrew/opt/openjdk@21` on Apple Silicon Macs.

Jasmin 2.4 is included in `lib/`, so no separate assembler installation is required.

## Quick start

Clone the repository and enter its directory, then run:

```bash
./scripts/test.sh
```

This command compiles every Java source with all compiler warnings treated as errors, runs the automata and lexer checks, translates several source programs, assembles the generated Jasmin files, and verifies their output.

To run the complete compiler demonstration:

```bash
./scripts/run-demo.sh
```

The default demo uses `48` and `18`. Different input values can be supplied as arguments:

```bash
./scripts/run-demo.sh 1071 462
```

The example program computes the greatest common divisor through repeated subtraction and then exercises printing, multi-target assignment, and n-ary addition.

## Running individual components

Compile the project first:

```bash
./scripts/build.sh
source ./scripts/java-env.sh
```

Then run any stage from the repository root:

```bash
"$JAVA_COMMAND" -cp build/classes Lexer examples/lexer-input.txt
"$JAVA_COMMAND" -cp build/classes ArithmeticParser examples/arithmetic-expression.txt
"$JAVA_COMMAND" -cp build/classes Evaluator examples/evaluator-input.txt
"$JAVA_COMMAND" -cp build/classes LanguageParser examples/program.lft
"$JAVA_COMMAND" -cp build/classes Translator examples/program.lft
```

After running the translator, assemble and execute its output:

```bash
cd build/generated
"$JAVA_COMMAND" -jar ../../lib/jasmin.jar Output.j
printf '48\n18\n' | "$JAVA_COMMAND" Output
```

Expected output:

```text
6
6
100
60
303
```

## Tests

`tests/ProjectTests.java` contains checks for accepted and rejected automata inputs, identifier edge cases, token sequences, adjacent division operators, and multiline-comment line tracking.

The fixtures in `tests/fixtures/` exercise:

- every arithmetic operation;
- `&&`, `||`, `!`, and relational operators;
- `if` and `if/else` statements;
- loops with and without initialization;
- blocks and multi-target assignments;
- the complete Jasmin-to-bytecode execution path.

Run the full suite with:

```bash
./scripts/test.sh
```

## Repository structure

```text
.
├── examples/               Example expressions and source programs
├── lib/                    Jasmin 2.4 and its license
├── scripts/                Build, test, and demonstration scripts
├── src/
│   ├── automata/
│   │   ├── lesson-1/       Introductory DFA exercises
│   │   └── lesson-3/       Additional DFA exercises
│   └── compiler/           Lexer, parsers, evaluator, and translator
└── tests/
    ├── fixtures/           End-to-end compiler programs
    └── ProjectTests.java   Automata and lexer checks
```

Generated `.class` files and Jasmin output are written under `build/` and are excluded from version control.

## Design scope

This is an educational compiler rather than a production language implementation. It supports integer values, implicit variable allocation, structured statements, prefix expressions, and direct JVM bytecode generation. It intentionally does not implement static typing, optimization, functions, or a standalone runtime.

## Academic context

This repository documents the exercises and final translator developed by Federico Santorsola for the University of Turin course *Formal Languages and Translators*. The organization follows the sequence of the laboratory sessions while presenting the work in a reproducible form suitable for independent execution.

## Third-party software

The bundled `jasmin.jar` is Jasmin 2.4 by Jon Meyer. Its original license is included in [`lib/LICENSE-JASMIN.txt`](lib/LICENSE-JASMIN.txt). See [the Jasmin project](https://jasmin.sourceforge.net/) for additional information.

No project-wide open-source license has been selected for the original source code.
