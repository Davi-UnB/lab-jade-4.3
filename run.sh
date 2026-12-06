#!/bin/sh
# Uso:
#   ./run.sh ex1              roda a SUA versão (pasta src/)
#   ./run.sh ex1 solucao      roda a solução (pasta solucoes/src/)
#   ./run.sh ex4-desafio      exercício 4 com dois estudantes disputando a mesma vaga
# Para ver as mensagens no Sniffer, troque "-agents" por "-gui -agents" na última linha.
# Para encerrar a plataforma: Ctrl+C.
set -e
EX="$1"
DIR=src
if [ "$2" = "solucao" ]; then DIR=solucoes/src; fi

case "$EX" in
  ex1) AGENTES="receptor1:ex1.Receptor;receptor2:ex1.Receptor;remetente:ex1.Remetente" ;;
  ex2) AGENTES="servidor:ex2.Servidor;emissor:ex2.Emissor" ;;
  ex3) AGENTES="monitor:ex3.Monitor;aluno:ex3.Aluno" ;;
  ex4) AGENTES="monitor1:ex4.MonitorAula(EDA2,40);monitor2:ex4.MonitorAula(EDA2,35);monitor3:ex4.MonitorAula(Calculo,20);estudante:ex4.EstudanteAula(EDA2,50,monitor1,monitor2,monitor3)" ;;
  ex4-desafio)
       EX=ex4
       AGENTES="monitor1:ex4.MonitorAula(EDA2,40);monitor2:ex4.MonitorAula(EDA2,35);estudanteA:ex4.EstudanteAula(EDA2,50,monitor1,monitor2);estudanteB:ex4.EstudanteAula(EDA2,50,monitor1,monitor2)" ;;
  ex5) AGENTES="relogio:ex5.Relogio;provocador:ex5.Provocador" ;;
  *) echo "Uso: ./run.sh ex1|ex2|ex3|ex4|ex4-desafio|ex5 [solucao]"; exit 1 ;;
esac

rm -rf bin && mkdir bin
javac -encoding UTF-8 -cp lib/jade.jar -d bin "$DIR/$EX"/*.java
java -cp "lib/jade.jar:bin" jade.Boot -agents "$AGENTES"
