parser grammar SysYParser;

options { tokenVocab = SysYLexer; }

program : compUnit ;

compUnit
    : (decl | funcDef)+ EOF
    ;

decl : constDecl | varDecl ;

constDecl : CONST bType constDef (commaConstDef)*? SEMICOLON;

commaConstDef : COMMA constDef ;

bType : type=INT ;

constDef : IDENT (bracktExp)*? assignInitVal ;

// assignConstInitVal : ASSIGN constInitVal ;

bracktExp: L_BRACKT exp R_BRACKT ;

// constInitVal : initVal ;

varDecl : bType varDef (commaVarDef)*? SEMICOLON;

commaVarDef : COMMA varDef ;

varDef
    : IDENT (bracktExp)*? assignInitVal
    | IDENT (bracktExp)*?
    ;

assignInitVal : ASSIGN initVal ;

initVal 
    : exp
    | L_BRACE (initVal (commaInitVal)*?)? R_BRACE
    ;

commaInitVal : COMMA initVal ;

funcDef : funcType funcName parenFuncFParams block ;

parenFuncFParams : L_PAREN (funcFParams)? R_PAREN ;

funcName : IDENT ;

funcType : type=(VOID | INT) ;

funcFParams : funcFParam (commaFuncFParam)*? ;

commaFuncFParam : COMMA funcFParam ;

funcFParam : bType funcFParamIdent ;

funcFParamIdent : IDENT (L_BRACKT R_BRACKT (bracktExp)*?)? ;

block : L_BRACE (blockItem)*? R_BRACE ;

blockItem : decl | stmt ;

stmt : stmtConds ;

stmtConds
    : lVal assignExp SEMICOLON #stmtAssign
    | exp? SEMICOLON #stmtExp
    | block #stmtBlock
    | IF parenCond stmt (elseStmt)? #stmtIf
    | WHILE parenCond stmt #stmtWhile
    | BREAK SEMICOLON #stmtBreak
    | CONTINUE SEMICOLON #stmtContinue
    | RETURN exp? SEMICOLON #stmtReturn
    ;

parenCond : L_PAREN cond R_PAREN ;

assignExp : ASSIGN exp ;

elseStmt : ELSE stmt ;

lVal : IDENT (bracktExp)*? ;

cond 
    : exp
    | cond opCond
    ;

opCond
    : op=(LT | GT | LE | GE) cond
    | op=(EQ | NEQ) cond
    | op=AND cond
    | op=OR cond
    ;

number : INTEGER_CONST ;

unaryOp : op=(PLUS | MINUS | NOT) ;

funcRParams : exp (commaExp)*? ;

commaExp : COMMA exp ;

exp : L_PAREN exp R_PAREN # expParen
    | lVal #expLVal
    | number # expNumber
    | IDENT L_PAREN funcRParams? R_PAREN # expFuncR
    | unaryOp exp #expUnary
    | exp opExp #expOpExp
    ;

opExp
    : op=(MUL | DIV | MOD) exp
    | op=(PLUS | MINUS) exp
    ;