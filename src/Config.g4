grammar Config;

@header {package generated;}

program : declaration* value EOF ;
declaration : NAME ':' value ;
value : NUMBER | dictionary | reference ;
dictionary : '$[' (entry (',' entry)* ','?)? ']' ;
entry : NAME ':' value ;
reference : '@' '(' NAME ')' ;

NUMBER : [0-9]+ ;
NAME : [a-zA-Z] [_a-zA-Z0-9]* ;
WS : [ \t\r\n]+ -> skip ;
