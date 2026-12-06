package ex5;

import jade.core.Agent;
import jade.core.behaviours.Behaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;

/**
 * Exercício 5 (seção 4.3.6): blockingReceive() trava a thread do agente inteiro.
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

    /**
     * Versão com PROBLEMA: blockingReceive() trava a thread do agente até chegar uma mensagem.
     * TODO: rode, observe o tique-taque e depois reescreva este behaviour com receive() + block().
     */
    private class EsperarMensagem extends OneShotBehaviour {
        EsperarMensagem() { super(Relogio.this); }

        @Override
        public void action() {
            log("Esperando mensagem com blockingReceive()...");
            ACLMessage msg = myAgent.blockingReceive();
            log("Recebi: " + msg.getContent());
        }
    }

    private void log(String texto) {
        System.out.printf("%4.1fs  [Relogio] %s%n", (System.currentTimeMillis() - inicio) / 1000.0, texto);
    }
}
