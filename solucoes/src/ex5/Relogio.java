package ex5;

import jade.core.Agent;
import jade.core.behaviours.Behaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;

/**
 * Exercício 5 (seção 4.3.6): blockingReceive() trava a thread do agente inteiro.
 * Solução: esperar a mensagem com receive() + block(), sem travar o tique-taque.
 */
public class Relogio extends Agent {

    private long inicio;

    @Override
    protected void setup() {
        inicio = System.currentTimeMillis();

        // Tique-taque a cada meio segundo, por 6 segundos
        addBehaviour(new TickerBehaviour(this, 500) {
            @Override
            protected void onTick() {
                log("tic " + getTickCount());
                if (getTickCount() == 12) {
                    myAgent.doDelete();
                }
            }
        });

        addBehaviour(new EsperarMensagem());
    }

    /** Versão corrigida: espera SEM travar a thread do agente. */
    private class EsperarMensagem extends Behaviour {
        private boolean recebeu = false;

        EsperarMensagem() { super(Relogio.this); }

        @Override
        public void action() {
            ACLMessage msg = myAgent.receive();
            if (msg == null) {
                block();
                return;
            }
            log("Recebi: " + msg.getContent());
            recebeu = true;
        }

        @Override
        public boolean done() {
            return recebeu;
        }
    }

    private void log(String texto) {
        System.out.printf("%4.1fs  [Relogio] %s%n", (System.currentTimeMillis() - inicio) / 1000.0, texto);
    }
}
